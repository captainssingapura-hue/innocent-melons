package melons.innocent.singapore.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Parting;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * Where one road leaves another or joins it, ready to be drawn: where the one runs as the other's lanes, and the ground
 * painted between the two from where their edges part to their nose. In metres.
 *
 * @param gate  where the one starts or ends
 * @param nose  where the ground between them begins; nothing, where they never part so far
 * @param edges the painted ground's edges: the one road's out, and the other's back
 */
record Gore(double[] gate, double[] nose, List<double[]> edges) implements Scalar {

    private static final double METRE = 100;
    /** How far apart the two roads' edges are where it is called their nose, in centimetres. */
    private static final double NOSE = 150;

    /** {@code forked}, its branch's line being {@code branch}. */
    Gore(final Forked forked, final Alignment branch) {
        this(new Painted(forked, branch, new Parting(forked, branch).until(NOSE)));
    }

    private Gore(final Painted painted) {
        this(painted.gate(), painted.nose(), painted.edges());
    }

    /** Two roads beside each other until they part. */
    private record Painted(Forked forked, Alignment branch, List<Parting.Beside> beside) {

        double[] gate() {
            final Pose gate = forked.gate();
            return new double[] {gate.x() / METRE, gate.z() / METRE};
        }

        double[] nose() {
            return beside.getLast().apart() < NOSE ? new double[0] : inner(beside.getLast());
        }

        List<double[]> edges() {
            final List<double[]> edges = new ArrayList<>();
            if (nose().length > 0) {
                final List<Parting.Beside> apart = beside.stream().filter(at -> at.apart() >= 0).toList();
                apart.forEach(at -> edges.add(inner(at)));
                apart.reversed().forEach(at -> edges.add(outer(at)));
            }
            return edges;
        }

        private double[] inner(final Parting.Beside at) {
            final double length = branch.road().length();
            final double[] inner = new Parting(forked, branch).inner(forked.leaving() ? at.out() : length - at.out());
            return new double[] {inner[0] / METRE, inner[1] / METRE};
        }

        /** The other road's edge beside there. */
        private double[] outer(final Parting.Beside at) {
            final Pose line = forked.through().at(at.along());
            final double heading = Math.toRadians(line.heading());
            final double across = forked.fork().side().sign() * forked.through().road().edge(forked.fork().side(),
                    at.along());
            return new double[] {(line.x() + across * Math.cos(heading)) / METRE,
                (line.z() - across * Math.sin(heading)) / METRE};
        }
    }
}
