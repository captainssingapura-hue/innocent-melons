package melons.innocent.road.objects;

import melons.innocent.core.rest.State;
import melons.innocent.road.bridge.ElevatedRoadSpec;
import melons.innocent.road.bridge.GenericElevatedRoad;

import java.util.ArrayList;
import java.util.List;

/**
 * The road works' elevated road as objects of the core's world: a ramp climbing to a viaduct, the viaduct, and a
 * spiral ramp back down from its end, each as the road works build it and all standing where the road works
 * stand them. It is the three kinds of piece a road's structure is made of, in one place.
 *
 * @param road the road works' elevated road, on its ground
 * @param spec which elevated road
 */
public record Elevated(GenericElevatedRoad road, ElevatedRoadSpec<?, ?> spec) {

    /** Every piece of it. */
    public List<Piece> pieces() {
        final List<Piece> pieces = new ArrayList<>(new Bridged("the ramp", road.ramp(spec), false).pieces());
        pieces.addAll(new Bridged("the viaduct", road.viaduct(spec), false).pieces());
        pieces.addAll(new Spiralled("the spiral", road.spiral(spec)).pieces());
        return pieces;
    }

    /** {@code things} with every piece of it stood in it. */
    public State stood(final State things) {
        State stood = things;
        for (final Piece piece : pieces()) {
            stood = stood.stood(piece.rigid(), piece.placed());
        }
        return stood;
    }
}
