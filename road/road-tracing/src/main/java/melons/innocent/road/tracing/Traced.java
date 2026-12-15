package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Pose;

import java.util.List;

/**
 * What a trace was made into: where a road's line starts, and the straights and curves it goes on by.
 *
 * @param start  where it starts and which way it heads
 * @param pieces them, in order
 */
public record Traced(Pose start, List<Piece> pieces) implements Scalar {

    /**
     * A straight or a curve.
     *
     * @param length how long, in centimetres
     * @param bend   how it bends
     */
    public record Piece(double length, Bend bend) implements Scalar {
    }

    public Traced {
        pieces = List.copyOf(pieces);
    }
}
