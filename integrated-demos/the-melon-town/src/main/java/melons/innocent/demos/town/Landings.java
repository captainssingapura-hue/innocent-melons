package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.building.Structure;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.linings.Clad;
import melons.innocent.lifts.linings.Lined;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Well;
import melons.innocent.testkit.umbrella.Stands;

import java.util.ArrayList;
import java.util.List;

/**
 * What is seen of a building's lifts while they stand still: round each doorway, which never moves and is drawn with
 * the building; and the doors on its landings, shut.
 */
final class Landings {

    /** One piece of it, where it stands in the building. */
    record At(Clad.Piece piece, Mat4 placed) {
    }

    private final List<At> round = new ArrayList<>();
    private final List<At> doors = new ArrayList<>();

    /** Those of {@code building}. */
    Landings(final Structure building) {
        for (final Well well : building.wells()) {
            final Frame stands = new Frame(new Spot(well.across(), 0, well.along()), well.turned());
            for (final Deriving.Placed placed : new Deriving(well.bank()).lifts()) {
                said(stands.with(new Frame(new Spot(placed.across(), 0, 0))), well, placed);
            }
        }
    }

    private void said(final Frame shaft, final Well well, final Deriving.Placed placed) {
        final Umbrella lift = new PassengerLift(placed.lift()).made();
        for (final Clad.Piece piece : new Clad(new Lined(placed.lift(), well.wall()).facings()).pieces()) {
            if (piece.with().isEmpty()) {
                round.add(new At(piece, new Stands(shaft).matrix()));
            } else if (!piece.with().contains(PassengerLift.CAR)) {
                doors.add(new At(piece, new Stands(shaft.with(lift.part(piece.with().getFirst()).stands())).matrix()));
            }
        }
    }

    /** What is round their doorways. */
    List<At> round() {
        return List.copyOf(round);
    }

    /** Their doors, shut. */
    List<At> doors() {
        return List.copyOf(doors);
    }
}
