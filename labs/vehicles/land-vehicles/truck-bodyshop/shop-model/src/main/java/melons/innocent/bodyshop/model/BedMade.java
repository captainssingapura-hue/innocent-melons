package melons.innocent.bodyshop.model;

import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's open cargo bed, made from its figures: its deck, what is round that, its headboard, its feet, and its
 * panels if it has them; all of steel but the strips it lies on; put together from the crossmember in its middle.
 *
 * @param bed its figures
 */
public record BedMade(CargoBed bed) {

    /** It as its parts and how they are joined. */
    public Platform platform() {
        return pieced().platform();
    }

    /** It put together: the tops of the truck's rails at nought up, and its deck's front at nought along. */
    public Assembled assembled() {
        return pieced().assembled();
    }

    private Pieced pieced() {
        final BedDeck deck = new BedDeck(bed);
        final BedAround around = new BedAround(bed);
        final BedFront front = new BedFront(bed);
        final BedFeet feet = new BedFeet(bed);
        final List<Piece> pieces = new ArrayList<>(deck.pieces());
        final List<Joint> joints = new ArrayList<>(deck.joints());
        pieces.addAll(around.pieces());
        joints.addAll(around.joints());
        pieces.addAll(front.pieces());
        joints.addAll(front.joints());
        pieces.addAll(feet.pieces());
        joints.addAll(feet.joints());
        bed.panels().map(p -> new BedSides(bed, p)).ifPresent(sides -> {
            pieces.addAll(sides.pieces());
            joints.addAll(sides.joints());
        });
        return new Pieced("The truck's open cargo bed", deck.root(), pieces, joints, feet.held());
    }
}
