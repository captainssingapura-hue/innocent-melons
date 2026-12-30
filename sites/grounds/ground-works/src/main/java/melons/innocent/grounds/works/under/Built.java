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
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Part;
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
record Built(Bridge bridge, Strip bed) implements Standing {

    private static final double METRE = 100;

    Built {
        // told wherever its girder's depth is stated as well, so that it is as deep there as is said
        bed = bed.told(bridge.girder().deeps().stream().map(deep -> deep.along() * METRE).toList());
    }

    private Slab slab() {
        return new Slab(bed, bridge.slab() * METRE);
    }

    private Slab girder() {
        final Strip under = bed.raised(-bridge.slab() * METRE);
        final Spot across = bed.right().getFirst().minus(bed.left().getFirst());
        final double inward = (Math.hypot(across.across(), across.along()) - bridge.girder().wide() * METRE) / 2;
        final Strip top = under.sideways(-inward);
        return new Slab(top, top.lowered(bed.along().stream().map(s -> bridge.girder().deepAt(s / METRE) * METRE)
                .toList()));
    }

    /** A pier: its sides along the bridge and across it as that goes there, upright or going out to its foot. */
    Cast pier(final Bridge.Pier pier) {
        final double s = pier.along() * METRE;
        final Spot left = bed.leftAt(s);
        final Spot right = bed.rightAt(s);
        final Spot middle = left.plus(right).times(0.5);
        final Spot way = right.minus(left);
        final Spot across = new Spot(way.across(), 0, way.along()).unit();
        final Spot along = new Spot(-way.along(), 0, way.across()).unit();
        final double lower = bridge.deepAt(pier.along()) * METRE - new Glue().thick();
        final double out = pier.spread() * (pier.down() * METRE - lower);
        return new Cast(level(middle.minus(new Spot(0, lower, 0)), across.times(pier.wide() * METRE / 2), along.times(
                pier.thick() * METRE / 2)), level(middle.minus(new Spot(0, pier.down() * METRE, 0)), across.times(pier
                        .wide() * METRE / 2 + out), along.times(pier.thick() * METRE / 2 + out)));
    }

    private Flat level(final Spot middle, final Spot across, final Spot along) {
        return new Flat(List.of(middle.minus(across).minus(along), middle.plus(across).minus(along), middle.plus(across)
                .plus(along), middle.minus(across).plus(along)));
    }

    @Override
    public Mass solid() {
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

    @Override
    public Faces faces() {
        final Cover concrete = new Cover(new Materials.Concrete());
        final List<Patch> piers = new ArrayList<>();
        bridge.piers().forEach(pier -> piers.addAll(new Sheets().round(pier(pier))));
        return new Faces(List.of(), List.of(slab().over(concrete), slab().sides(concrete), slab().under(concrete),
                girder().sides(concrete), girder().under(concrete), new Sheet(piers, concrete)));
    }

    /** What is dug away for its deck: all that would be in it, and beside and behind it as steep as is said. */
    Formed cleared() {
        return new Formed(bed.lowered(bed.along().stream().map(s -> bridge.deepAt(s / METRE) * METRE).toList()), bridge
                .cleared());
    }

    @Override
    public Digs dug() {
        return new Digs(cleared());
    }

    /**
     * Where its piers stand; where the land is dug away for its deck; and all else that its deck is over, where the
     * land lies as it did and what stays under the deck may grow.
     */
    @Override
    public Claim takes() {
        final Formed cleared = cleared();
        return new Claim().and(Part.Is.RAISED, bridge.piers().stream().map(pier -> standing(pier(pier))).toList()).and(
                Part.Is.DUG, cleared.flats()).and(Part.Is.SPANNED, cleared.bed().flats());
    }

    /** All the ground a pier has, its foot being the widest of it, as high as its top. */
    private Flat standing(final Cast pier) {
        final double up = pier.top().round().most().up();
        return new Flat(pier.foot().corners().stream().map(one -> new Spot(one.across(), up, one.along())).toList());
    }
}
