package melons.innocent.grounds.tenancies;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.SubWorlds;
import melons.innocent.towers.walk.Stand;

import java.util.Map;
import java.util.Optional;

/**
 * A tenancy as a thing of the scene, as a map's set-up lets it: the room it is let a space to be in, so whoever is in
 * that room is known to be in the tenancy, and its fit-out the part of it that is solid, each piece by its own shape.
 *
 * @param room  the room it is let, in its own frame
 * @param stand the tenancy as whoever stands things has it, the only one of its matrix
 */
record Let(Bounds room, Stand stand) {

    /** What its fit-out is called among its parts. */
    static final String FITOUT = "fit-out";

    Umbrella umbrella() {
        return new Made(Optional.of(room), Optional.of(new SubWorlds.GenericBuilding()), Map.of(FITOUT,
                new Umbrella.Fitted(new Frame(), stand.umbrella(stand.matrix().stood().getFirst()))));
    }
}
