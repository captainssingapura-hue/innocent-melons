package melons.innocent.grounds.roads.finding;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Section;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * Sections that go on from one into another, gone along as one: what is under them need not end where they do. Told in
 * metres from where the first begins.
 *
 * @param sections them, the way their traffic goes
 */
public record Chain(List<Section> sections) implements Scalar {

    private static final double METRE = 100;
    /** A section is taken to the millimetre, which is how a part of it is written down. */
    private static final double FINE = 1_000;
    /** What is shorter than this is no part of anything. */
    private static final double NONE = 0.0005;

    public Chain {
        sections = List.copyOf(sections);
        if (sections.isEmpty() || sections.stream().anyMatch(one -> !(one.works() instanceof Lengthwise))) {
            throw new IllegalArgumentException("sections that go along one way: " + sections);
        }
    }

    /** It worked out, to be gone along. */
    public Gone gone() {
        return new Gone(sections.stream().map(one -> (Lengthwise) one.works()).toList());
    }

    /** A chain worked out. */
    public static final class Gone {

        private final List<Lengthwise> works;
        private final double[] begins;

        private Gone(final List<Lengthwise> works) {
            this.works = works;
            this.begins = new double[works.size() + 1];
            for (int k = 0; k < works.size(); k++) {
                begins[k + 1] = begins[k] + works.get(k).length() / METRE;
            }
        }

        public double length() {
            return begins[works.size()];
        }

        private int at(final double metres) {
            int k = 0;
            while (k + 1 < works.size() && begins[k + 1] <= metres) {
                k++;
            }
            return k;
        }

        /** Its left edge and its right, so far along it. */
        public Pose[] across(final double metres) {
            final int k = at(metres);
            final Lengthwise one = works.get(k);
            final double from = Math.clamp((metres - begins[k]) * METRE, 0, Math.max(0, one.length() - 1));
            final List<List<Pose>> lines = one.lines(METRE, from, Math.min(one.length(), from + 1));
            return new Pose[] {lines.getFirst().getFirst(), lines.getLast().getFirst()};
        }

        /** As much of each of its sections as is from so far along it to so far. */
        public List<Part> parts(final double from, final double to) {
            final List<Part> parts = new ArrayList<>();
            for (int k = 0; k < works.size(); k++) {
                final double whole = Math.ceil(works.get(k).length() / METRE * FINE) / FINE;
                final double first = fine(Math.max(0, from - begins[k]));
                final double last = to >= begins[k + 1] - NONE ? whole : fine(to - begins[k]);
                if (last - first > NONE) {
                    parts.add(new Part(works.get(k).spec().name(), first, last));
                }
            }
            return parts;
        }

        private double fine(final double metres) {
            return Math.rint(metres * FINE) / FINE;
        }
    }
}
