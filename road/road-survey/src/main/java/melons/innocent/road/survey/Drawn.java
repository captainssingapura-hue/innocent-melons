package melons.innocent.road.survey;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.Rules;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A road being drawn again: its sections cut where it goes over from one line to another, each piece bent and as long
 * as it has come to be, and where along it whatever was so far along it is.
 */
final class Drawn {

    /** How long a piece is at least, for it to be one. */
    private static final double LEAST = 300;

    private final Road road;
    private final Rules rules;
    private final List<Double> forks;
    private final List<Section> pieces = new ArrayList<>();
    private final double[] ends;
    private final double[] bends;
    private final double[] lengths;
    private final Pose start;
    private boolean moved;

    /**
     * {@code road}, cut at {@code cuts} as well as where its sections are, others leaving or joining it at {@code
     * forks}.
     */
    Drawn(final Road road, final Rules rules, final Pose start, final List<Double> cuts, final List<Double> forks) {
        this.road = road;
        this.rules = rules;
        this.start = start;
        this.moved = road.start() instanceof End.Placed(final Pose at) && !at.equals(start);
        this.forks = List.copyOf(forks);
        final TreeSet<Double> all = new TreeSet<>(cuts);
        double end = 0;
        double from = 0;
        final List<Double> at = new ArrayList<>();
        for (final Section section : road.sections()) {
            end += section.length().or(0.0);
            for (final double cut : all) {
                if (cut - from > LEAST && cut < end - LEAST) {
                    pieces.add(section);
                    at.add(cut);
                    from = cut;
                }
            }
            pieces.add(section);
            at.add(end);
            from = end;
        }
        this.ends = at.stream().mapToDouble(e -> e).toArray();
        this.bends = pieces.stream().mapToDouble(piece -> piece.bend().curvature()).toArray();
        this.lengths = new double[ends.length];
        for (int k = 0; k < ends.length; k++) {
            lengths[k] = ends[k] - (k == 0 ? 0 : ends[k - 1]);
        }
    }

    Pose start() {
        return start;
    }

    int pieces() {
        return ends.length;
    }

    /** From where to where along it, as it was, piece {@code k} is. */
    double begins(final int k) {
        return k == 0 ? 0 : ends[k - 1];
    }

    double ends(final int k) {
        return ends[k];
    }

    /** Piece {@code k} bent so much more to the right, and so many times as long. */
    void bent(final int k, final double more, final double longer) {
        moved = true;
        bends[k] += more;
        lengths[k] *= longer;
    }

    /** It kept as it is, to be brought {@linkplain #back back} to. */
    double[][] kept() {
        return new double[][] {bends.clone(), lengths.clone()};
    }

    /** It brought back to how it was {@code kept}. */
    void back(final double[][] kept) {
        System.arraycopy(kept[0], 0, bends, 0, bends.length);
        System.arraycopy(kept[1], 0, lengths, 0, lengths.length);
    }

    /** How far along it now is what was {@code s} along it. */
    double of(final double s) {
        if (!moved) {
            return s;
        }
        double now = 0;
        for (int k = 0; k < ends.length; k++) {
            if (s <= ends[k] || k == ends.length - 1) {
                return now + lengths[k] * Math.clamp((s - begins(k)) / (ends[k] - begins(k)), 0, 1);
            }
            now += lengths[k];
        }
        return now;
    }

    /** How far along it was what is now {@code s} along it: {@link #of} turned round. */
    double was(final double s) {
        if (!moved) {
            return s;
        }
        double now = 0;
        for (int k = 0; k < ends.length; k++) {
            if (s <= now + lengths[k] || k == ends.length - 1) {
                return begins(k) + (ends[k] - begins(k)) * Math.clamp((s - now) / lengths[k], 0, 1);
            }
            now += lengths[k];
        }
        return s;
    }

    /** Its line, as it is now. */
    Alignment line() {
        return new Alignment(worked(), start);
    }

    /** It worked out, as it is now. */
    Worked worked() {
        return new Worked(road(), rules, forks.stream().map(this::of).toList());
    }

    /** The road, as it is now. */
    Road road() {
        if (!moved) {
            return road;
        }
        final List<Section> sections = sections();
        // added up one by one, as whoever reads it does
        double length = 0;
        for (final Section section : sections) {
            length += section.length().or(0.0);
        }
        final double all = length;
        return new Road(road.name(), road.asked(), road.governed(), road.headroom(), road.strips(),
                road.start() instanceof End.Placed ? new End.Placed(start) : road.start(), road.finish(), sections,
                road.crossings(), road.carried().stream().map(stretch -> new Stretch(of(stretch.from()),
                        Math.min(all, of(stretch.to())), stretch.carrier())).toList());
    }

    /** Its pieces, those alike one after another made one again. */
    private List<Section> sections() {
        final List<Section> sections = new ArrayList<>();
        for (int k = 0; k < ends.length; k++) {
            final double bend = bends[k];
            final Section section = pieces.get(k).then(lengths[k]).bending(bend == pieces.get(k).bend().curvature()
                    ? pieces.get(k).bend() : new Bend.Curve(1 / Math.abs(bend), bend > 0 ? Side.RIGHT : Side.LEFT));
            if (!sections.isEmpty() && sections.getLast().carriesOn(section)) {
                sections.add(section.then(sections.removeLast().length().or(0.0) + lengths[k]));
            } else {
                sections.add(section);
            }
        }
        return sections;
    }
}
