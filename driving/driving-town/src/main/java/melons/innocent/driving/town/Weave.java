package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * A lane more along a stretch of a carriageway, outermost, where traffic coming on weaves with traffic going off: from
 * where a road joins it, which hands its lane over, to where another leaves it, which takes that lane away. Along the
 * rest of the carriageway the lane is there, but nothing wide. It begins and ends where those forks are.
 *
 * @param road the carriageway, by name
 * @param from the fork where the road that hands the lane over joins it
 * @param to   the fork where the road that takes it away leaves it, further along
 */
record Weave(String road, String from, String to) implements Scalar {

    /** The lane's name. */
    static final String LANE = "weaving lane";

    /** Whether both its forks are among {@code forks}. */
    boolean placed(final List<Fork> forks) {
        return at(forks, from).isPresent() && at(forks, to).isPresent();
    }

    /** {@code road} with the lane, wide between its forks among {@code forks}. */
    Road widened(final Road road, final List<Fork> forks) {
        final double begins = at(forks, from).orElseThrow();
        final double ends = at(forks, to).orElseThrow();
        if (!(begins < ends)) {
            throw new IllegalArgumentException(road.name() + " weaves from " + begins + " along it to " + ends);
        }
        final List<Strip> strips = new ArrayList<>(road.strips().listed());
        final int at = strips.size() - 1;
        strips.add(at, new Strip.Lane(LANE, Strip.Way.WITH));
        final List<Section> sections = new ArrayList<>();
        double s = 0;
        for (final Section section : road.sections()) {
            final double end = s + section.length().or(0.0);
            double cut = s;
            for (final double next : new double[] {begins, ends, end}) {
                if (next > cut && next <= end) {
                    sections.add(laid(piece(section, cut - s, next - s), at, (cut + next) / 2 > begins
                            && (cut + next) / 2 < ends));
                    cut = next;
                }
            }
            s = end;
        }
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), new Strips(strips, road.strips()
                .line()), road.start(), road.finish(), sections, road.crossings(), road.carried());
    }

    private OptionalDouble at(final List<Fork> forks, final String name) {
        return forks.stream().filter(fork -> fork.name().equals(name) && fork.road().equals(road)).mapToDouble(
                Fork::at).findFirst();
    }

    /** The part of {@code section} from {@code one} to {@code other} along it: how high it is kept at its own ends. */
    private Section piece(final Section section, final double one, final double other) {
        final double length = section.length().or(0.0);
        if (one == 0 && other == length) {
            return section;
        }
        Section piece = section.then(other - one);
        if (one == 0 && section.start() instanceof Given.Stated<Elevation>(final Elevation up)) {
            piece = piece.from(up);
        }
        if (other == length && section.end() instanceof Given.Stated<Elevation>(final Elevation up)) {
            piece = piece.to(up);
        }
        return piece;
    }

    /** {@code section} with the lane at {@code at}: as wide as the lane inside it, if {@code wide}; else nothing. */
    private Section laid(final Section section, final int at, final boolean wide) {
        final List<Laid> laid = new ArrayList<>(section.laid());
        laid.add(at, new Laid(wide ? laid.get(at - 1).wide() : 0));
        return section.across(laid);
    }
}
