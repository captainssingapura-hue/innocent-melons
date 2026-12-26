package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a tenancy closes its sides itself: along each side of its room, on each of its floors from behind its front
 * to its back, a light partition wherever the building leaves that side open, which is wherever no kept wall stands
 * against it. A tenancy at the end of a row, or between whole walls, builds none.
 *
 * @param room   the room it is let
 * @param kept   what of the building it may not touch
 * @param levels the heights of its floors
 * @param behind how far behind the room's face its front reaches, where its partitions begin
 */
record Sides(Room room, Kept kept, Levels levels, double behind) {

    /** How thick a partition is. */
    static final double THICK = 10;
    /** How near a kept box must come to a side to stand against it. */
    private static final double NEAR = 1;
    /** How far a partition keeps behind what its front builds. */
    private static final double CLEAR = 2;

    List<Work> works() {
        final Bounds box = room.box();
        final List<Work> all = new ArrayList<>();
        side(all, "left", box.least().across(), box.least().across() + THICK);
        side(all, "right", box.most().across() - THICK, box.most().across());
        return all;
    }

    private void side(final List<Work> all, final String which, final double from, final double to) {
        final Bounds box = room.box();
        final double side = which.equals("left") ? box.least().across() : box.most().across();
        final List<Bounds> against = kept.all().stream().filter(one -> one.least().across() <= side + NEAR
                && one.most().across() >= side - NEAR).map(one -> new Bounds(new Spot(from - NEAR, one.least().up(),
                one.least().along()), new Spot(to + NEAR, one.most().up(), one.most().along()))).toList();
        for (int level = 0; level < levels.tops().size(); level++) {
            final double low = levels.tops().get(level);
            final double high = level + 1 < levels.tops().size() ? levels.tops().get(level + 1) - Renovation.SLAB
                    : box.most().up();
            final List<Bounds> pieces = new Cut().without(new Bounds(new Spot(from, low, box.least().along()
                    + behind + CLEAR), new Spot(to, high, box.most().along())), against);
            for (int piece = 0; piece < pieces.size(); piece++) {
                all.add(new Work("the " + which + " partition of floor " + (level + 1) + " piece " + (piece + 1),
                        new Panel(pieces.get(piece), new Cover(new Materials.Render(), 0.95, 0.94, 0.9, false))));
            }
        }
    }
}
