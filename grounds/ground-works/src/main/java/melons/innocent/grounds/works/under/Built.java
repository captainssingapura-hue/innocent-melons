package melons.innocent.grounds.works.under;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Strip;
import melons.innocent.towers.core.Glue;

import java.util.ArrayList;
import java.util.List;

/**
 * A bridge as it stands, from its surface and what is stated of it: its slab, its girder, and its piers, which are set
 * into the girder as deep as anything built is into what is under it.
 *
 * @param bridge it
 * @param bed    its surface
 */
record Built(Bridge bridge, Strip bed) {

    private static final double METRE = 100;

    private Slab slab() {
        return new Slab(bed, bridge.slab() * METRE);
    }

    private Slab girder() {
        final Strip under = bed.raised(-bridge.slab() * METRE);
        final Spot across = bed.right().getFirst().minus(bed.left().getFirst());
        final double inward = (Math.hypot(across.across(), across.along()) - bridge.girder().wide() * METRE) / 2;
        return new Slab(under.sideways(-inward), bridge.girder().deep() * METRE);
    }

    /** A pier: upright, its sides along the bridge and across it as that goes there. */
    Cast pier(final Bridge.Pier pier) {
        final double s = pier.along() * METRE;
        final Spot left = bed.leftAt(s);
        final Spot right = bed.rightAt(s);
        final Spot middle = left.plus(right).times(0.5);
        final Spot way = right.minus(left);
        final Spot across = new Spot(way.across(), 0, way.along()).unit().times(pier.wide() * METRE / 2);
        final Spot along = new Spot(-way.along(), 0, way.across()).unit().times(pier.thick() * METRE / 2);
        final double lower = bridge.deep() * METRE - new Glue().thick();
        final Spot head = middle.minus(new Spot(0, lower, 0));
        return new Cast(new Flat(List.of(head.minus(across).minus(along), head.plus(across).minus(along), head.plus(
                across).plus(along), head.minus(across).plus(along))), pier.down() * METRE - lower);
    }

    Mass solid() {
        final List<List<Cast>> casts = new ArrayList<>();
        final List<List<Cast>> girder = girder().casts();
        slab().casts().forEach(some -> casts.add(new ArrayList<>(some)));
        for (int k = 0; k < casts.size(); k++) {
            casts.get(k).addAll(girder.get(k));
        }
        final List<Double> along = bed.along();
        for (final Bridge.Pier pier : bridge.piers()) {
            int piece = 0;
            while (piece + 1 < casts.size() && along.get(piece + 1) < pier.along() * METRE) {
                piece++;
            }
            casts.get(piece).add(pier(pier));
        }
        return new Mass(bed, casts);
    }

    Faces faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Patch> piers = new ArrayList<>();
        bridge.piers().forEach(pier -> piers.addAll(new Sheets().round(pier(pier))));
        return new Faces(List.of(), List.of(slab().over(concrete), slab().sides(concrete), slab().under(concrete),
                girder().sides(concrete), girder().under(concrete), new Sheet(piers, concrete)));
    }

    /** What is dug away for its deck: all that would be in it, and beside and behind it as steep as is said. */
    Formed cleared() {
        return new Formed(bed.raised(-bridge.deep() * METRE), bridge.cleared());
    }

    Digs dug() {
        return new Digs(cleared());
    }
}
