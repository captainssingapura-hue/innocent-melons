package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Mouth;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * A junction made where streets that are laid out already meet: each is left as it lies and only cut, as near the
 * middle as the corners have room. Those that lie all within are gone.
 */
final class Mouthed {

    /** What an arm is called whose street has no name. */
    private static final String UNNAMED = "unnamed";
    /** How little of a street is left of it to be no road, in centimetres. */
    private static final double SHORT = 1_500;
    /** How much further out a street is cut each time, how far at most, and at least past where they meet. */
    private static final double ON = 50;
    private static final double MOST = 8_000;
    private static final double LEAST = 300;
    /** Two whose ways out turn from each other by less, side by side, are the two ways of one street. */
    private static final double ONE = 25;
    private static final double BESIDE = 6_000;
    /** Two that turn from each other by less have no corner between them: the sine of it. */
    private static final double TURNS = StrictMath.sin(Math.toRadians(4));

    private final String name;
    private final Meets.Place place;
    private final Layout layout;
    private final List<List<Cuts.Cut>> arms = new ArrayList<>();
    private Cuts at;
    private double[] far;
    private double[] round;

    /** Where {@code place} is on {@code layout}. */
    Mouthed(final String name, final Meets.Place place, final Layout layout) {
        this.name = name;
        this.place = place;
        this.layout = layout;
        final List<Cuts.Cut> cuts = new ArrayList<>();
        place.spots().forEach((road, along) -> {
            final Alignment line = layout.lines().get(road);
            if (along[0] > SHORT) {
                cuts.add(new Cuts.Cut(road, true, along[0], line.at(along[0] - SHORT).heading() + 180));
            }
            if (line.road().length() - along[1] > SHORT) {
                cuts.add(new Cuts.Cut(road, false, along[1], line.at(along[1] + SHORT).heading()));
            }
        });
        arranged(cuts);
        // a street that the corners leave next to nothing of does not come there, and the others make room without it
        for (List<Cuts.Cut> gone = used(); !gone.isEmpty(); gone = used()) {
            cuts.removeAll(gone);
            arranged(cuts);
        }
    }

    /** The streets there is next to nothing left of, once they are cut. */
    private List<Cuts.Cut> used() {
        final List<Cuts.Cut> used = new ArrayList<>();
        for (int k = 0; k < arms.size(); k++) {
            for (final Cuts.Cut cut : arms.get(k)) {
                final double along = at.along(k, cut);
                if ((cut.in() ? along : layout.lines().get(cut.road()).road().length() - along) < SHORT) {
                    used.add(cut);
                }
            }
        }
        return used;
    }

    /** {@code cuts} put to arms, and those as far out as their corners ask. */
    private void arranged(final List<Cuts.Cut> cuts) {
        arms.clear();
        armed(cuts);
        this.far = new double[arms.size()];
        this.at = new Cuts(layout, place, arms, far);
        this.round = new double[arms.size()];
        for (int k = 0; k < arms.size(); k++) {
            round[k] = Math.min(corner(arms.get(k)), corner(arms.get((k + 1) % arms.size())));
            for (final Cuts.Cut cut : arms.get(k)) {
                far[k] = Math.max(far[k], at.out(k, layout.lines().get(cut.road()).at(cut.from())) + LEAST);
            }
        }
        spread();
    }

    /** {@code cuts} put to arms, going round with the clock. */
    private void armed(final List<Cuts.Cut> cuts) {
        cuts.sort(Comparator.comparingDouble(this::bearing));
        for (final Cuts.Cut cut : cuts) {
            if (!arms.isEmpty() && one(arms.getLast().getLast(), cut)) {
                arms.getLast().add(cut);
            } else {
                arms.add(new ArrayList<>(List.of(cut)));
            }
        }
        if (arms.size() > 1 && one(arms.getLast().getLast(), arms.getFirst().getFirst())) {
            final List<Cuts.Cut> last = arms.removeLast();
            last.addAll(arms.removeFirst());
            arms.addFirst(last);
        }
        // side by side, they go round as they lie across their street, however near each other
        arms.forEach(arm -> arm.sort(Comparator.comparingDouble(cut -> across(arm.getFirst(), cut))));
    }

    /** How far to the right of the way {@code first} goes out the middle of another is, where it is cut. */
    private double across(final Cuts.Cut first, final Cuts.Cut cut) {
        final Alignment line = layout.lines().get(cut.road());
        final double middle = (line.road().edge(Side.RIGHT, cut.from()) - line.road().edge(Side.LEFT, cut.from())) / 2;
        final Sweep.Spot there = new Cuts(layout, place, arms, new double[0]).beside(line.at(cut.from()), middle);
        final Sweep.Way way = new Sweep.Way(new Pose(0, 0, 0, first.out()));
        return (there.x() - place.x()) * way.z() - (there.z() - place.z()) * way.x();
    }

    /** Which way from the middle it is cut, going round from along the map. */
    private double bearing(final Cuts.Cut cut) {
        final Pose at = layout.lines().get(cut.road()).at(cut.in() ? cut.from() - SHORT : cut.from() + SHORT);
        return (Math.toDegrees(StrictMath.atan2(at.x() - place.x(), at.z() - place.z())) + 360) % 360;
    }

    private boolean one(final Cuts.Cut cut, final Cuts.Cut next) {
        final Pose a = layout.lines().get(cut.road()).at(cut.from());
        final Pose b = layout.lines().get(next.road()).at(next.from());
        return cut.in() != next.in() && Math.abs(Math.IEEEremainder(cut.out() - next.out(), 360)) < ONE
                && StrictMath.hypot(a.x() - b.x(), a.z() - b.z()) < BESIDE;
    }

    private double corner(final List<Cuts.Cut> arm) {
        return arm.stream().map(cut -> layout.network().road(cut.road()).orElseThrow()).mapToDouble(road -> layout
                .standards().rules(road.asked(), layout.network().over(road)).orElseThrow().room().corner()).min()
                .orElseThrow();
    }

    /** Every arm cut further out, till each corner has its room; one that has none at last, is as it can be. */
    private void spread() {
        boolean moved = true;
        while (moved) {
            moved = false;
            for (int k = 0; k < arms.size(); k++) {
                final int next = (k + 1) % arms.size();
                if (tight(k) && far[k] < MOST && far[next] < MOST) {
                    far[k] += ON;
                    far[next] += ON;
                    moved = true;
                }
            }
        }
        for (int k = 0; k < arms.size(); k++) {
            final double room = edge(k).radius();
            round[k] = tight(k) && room < round[k] ? Math.max(1, Math.floor(room)) : round[k];
        }
    }

    private boolean tight(final int k) {
        final Pose out = at.at(k, arms.get(k).getLast());
        final Pose next = at.at((k + 1) % arms.size(), arms.get((k + 1) % arms.size()).getFirst());
        final double turned = StrictMath.sin(Math.toRadians(next.heading() - out.heading() - 180));
        final Sweep edge = edge(k);
        // no corner, where they go on from each other or turn the other way; nor one yet, where they do not meet ahead
        return turned < -TURNS && !(edge.radius() >= round[k] && edge.radius() < Double.POSITIVE_INFINITY);
    }

    /** The edge from arm {@code k} to the next. */
    private Sweep edge(final int k) {
        final int next = (k + 1) % arms.size();
        final Cuts.Cut one = arms.get(k).getLast();
        final Cuts.Cut other = arms.get(next).getFirst();
        final Pose from = at.at(k, one);
        final Pose to = at.at(next, other);
        return new Sweep(at.beside(from, at.edge(one, k, Side.RIGHT)), at.way(from.heading() + 180), at.beside(to,
                -at.edge(other, next, Side.LEFT)), at.way(to.heading()), round[k]);
    }

    /** It, its arms called as {@code called} has the streets. */
    Junction junction(final Crossroads.Called called) {
        final List<Arm> made = new ArrayList<>();
        for (int k = 0; k < arms.size(); k++) {
            final int arm = k;
            final Cuts.Cut first = arms.get(k).getFirst();
            final String street = called.at(first.road(), first.in() ? first.from() - SHORT : first.from() + SHORT);
            final String known = street.isEmpty() ? UNNAMED : street;
            final long again = made.stream().filter(one -> one.name().equals(known) || one.name().startsWith(known
                    + " on")).count();
            final String name = again == 0 ? known : known + " on" + (again == 1 ? "" : " " + again);
            made.add(new Arm(name, arms.get(k).stream().map(cut -> {
                final Pose mouth = at.at(arm, cut);
                return new Mouth(cut.mouth(), mouth.x() - place.x(), mouth.z() - place.z(), mouth.heading());
            }).toList(), new Given.Stated<>(round[k])));
        }
        return new Junction(name, place.x(), place.z(), 0, made);
    }

    /** From where to where along each of its streets is gone: to nothing, where that begins within it or ends so. */
    void gone(final Map<String, List<double[]>> gone) {
        place.spots().forEach((road, along) -> {
            final double[] cut = {0, layout.lines().get(road).road().length()};
            for (int k = 0; k < arms.size(); k++) {
                for (final Cuts.Cut one : arms.get(k)) {
                    if (one.road().equals(road)) {
                        cut[one.in() ? 0 : 1] = at.along(k, one);
                    }
                }
            }
            gone.computeIfAbsent(road, name -> new ArrayList<>()).add(cut);
        });
    }

    int arms() {
        return arms.size();
    }
}
