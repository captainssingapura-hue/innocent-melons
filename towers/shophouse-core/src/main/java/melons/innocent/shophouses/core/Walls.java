package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * How a row's shear walls run on the lines between two of its bays, the same through every storey: from just behind
 * its shopfronts to its back; from so far behind them to its back, leaving the front of every storey open across; or
 * so, with an opening through them so wide whose middle is so far behind the front. Its two end walls and its back wall
 * are whole whatever is said. Each is said from the line its shopfronts stand on, centimetres.
 */
public sealed interface Walls extends Scalar {

    /** How far along a wall on a bay line runs: from and to, in the row's own frame. */
    record Span(double from, double to) {
    }

    /** Where a wall on a bay line runs, its row's shops fronting at {@code front} and its back wall at {@code back}. */
    List<Span> spans(double front, double back);

    /** From the shopfronts' line to the back wall: the whole depth. */
    record Through() implements Walls {

        @Override
        public List<Span> spans(final double front, final double back) {
            return List.of(new Span(front, back));
        }
    }

    /** From so far behind the shopfronts' line to the back wall, the front of each storey open across all its bays. */
    record Back(double from) implements Walls {

        @Override
        public List<Span> spans(final double front, final double back) {
            return List.of(new Span(front + from, back));
        }
    }

    /**
     * From so far behind the shopfronts' line to the back wall, with an opening through it so wide, its middle so far
     * behind the shopfronts' line, so the rooms of two bays may be had as one.
     */
    record Opened(double from, double at, double wide) implements Walls {

        @Override
        public List<Span> spans(final double front, final double back) {
            return List.of(new Span(front + from, front + at - wide / 2), new Span(front + at + wide / 2, back));
        }
    }
}
