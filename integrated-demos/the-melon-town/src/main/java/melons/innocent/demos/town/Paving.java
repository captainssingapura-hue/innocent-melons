package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Material;
import com.example.fxsuite.avatar.build.StandIns;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.Timbers;
import com.example.fxsuite.avatar.build.Role;
import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.existence.Elements;
import melons.innocent.demos.village.Built;
import melons.innocent.lifts.spec.Well;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What a grid's blocks are laid with: a pavement of concrete to each, as high as the kerbs round it, left open under
 * every lift, whose pit goes down into it; and the park, which is lawns with ways between them and a court under each
 * ramp.
 *
 * @param grid    the streets
 * @param designs each design of the town's buildings
 */
record Paving(Grid grid, List<Design> designs) {

    /** How wide the ways about the park are, and how far a court reaches beyond its ramp's line. */
    private static final double WAY = 400;
    private static final double COURT = 900;
    /** How much higher a lawn is than the pavement, and a court than a lawn. */
    private static final double LAWN = 3;
    /** How far a pavement is kept from a lift's shaft. */
    private static final double CLEAR = 2;

    /** Something laid on the ground: what it is called, and what is laid where. */
    record Laid(String name, Built built) {
    }

    /** All of it, with {@code housing} standing on it. */
    List<Laid> laid(final List<Housing.Block> housing) {
        final List<Laid> laid = new ArrayList<>();
        for (int across = 0; across < grid.many(); across++) {
            for (int along = 0; along < grid.many(); along++) {
                if (!grid.park(new Grid.Spot(across, along))) {
                    laid.add(pavement("pavement " + (laid.size() + 1), grid.middle(across), grid.middle(along),
                            housing));
                }
            }
        }
        laid.add(new Laid("the park", new Built(park(), new Vec3(0, 0, 0), 0)));
        return laid;
    }

    private Laid pavement(final String name, final double across, final double along,
                          final List<Housing.Block> housing) {
        final double half = Grid.BLOCK / 2;
        List<Footprint> left = List.of(new Footprint(-half, half, -half, half));
        final Footprint all = left.getFirst().moved(across, along);
        for (final Housing.Block block : housing.stream().filter(one -> one.footprint().meets(all, 0)).toList()) {
            for (final Footprint shaft : shafts(block)) {
                left = left.stream().flatMap(one -> without(one, shaft.moved(-across, -along))).toList();
            }
        }
        return new Laid(name, new Built(structure(left.stream().map(one -> slab("pavement", Material.CONCRETE, one, 0,
                Grid.PAVEMENT)).toList()), new Vec3(across, 0, along), 0));
    }

    /** Where the shafts of {@code block}'s lifts are, seen from above. */
    private List<Footprint> shafts(final Housing.Block block) {
        final List<Footprint> shafts = new ArrayList<>();
        for (final Well well : designs.get(block.design()).structure().wells()) {
            final double wide = well.bank().shaft().wide() / 2 + CLEAR;
            final double deep = well.bank().shaft().deep() / 2 + CLEAR;
            final Built stood = new Built(block.built().structure(), new Vec3(well.across(), 0, well.along()),
                    well.turned());
            shafts.add(new Footprint(-wide, wide, -deep, deep).placed(stood.placed()).placed(block.built().placed()));
        }
        return shafts;
    }

    /** What is left of {@code one} with {@code hole} out of it: a strip before it, one behind, and one to each side. */
    private Stream<Footprint> without(final Footprint one, final Footprint hole) {
        if (!one.meets(hole, 0)) {
            return Stream.of(one);
        }
        final double z0 = Math.max(one.along0(), hole.along0());
        final double z1 = Math.min(one.along1(), hole.along1());
        return Stream.of(new Footprint(one.across0(), one.across1(), one.along0(), z0),
                new Footprint(one.across0(), one.across1(), z1, one.along1()),
                new Footprint(one.across0(), Math.max(one.across0(), hole.across0()), z0, z1),
                new Footprint(Math.min(one.across1(), hole.across1()), one.across1(), z0, z1))
                .filter(left -> left.wide() > 1 && left.deep() > 1);
    }

    private Structure park() {
        final double half = grid.parkland() / 2;
        final double from = grid.quarter();
        final double lawn = half - WAY;
        final List<Solid> all = new ArrayList<>();
        all.add(slab("pavement", Material.CONCRETE, new Footprint(-half, half, -half, half), 0, Grid.PAVEMENT));
        for (final int across : new int[] {-1, 1}) {
            for (final int along : new int[] {-1, 1}) {
                all.add(slab("lawn", Material.TURF, new Footprint(across < 0 ? -lawn : WAY / 2, across < 0 ? -WAY / 2
                        : lawn, along < 0 ? -lawn : WAY / 2, along < 0 ? -WAY / 2 : lawn), Grid.PAVEMENT,
                        Grid.PAVEMENT + LAWN));
            }
        }
        final Ramps ramps = new Ramps(Grid.PAVEMENT);
        final List<Footprint> middles = List.of(new Footprint(-from, -from, -from, -from),
                new Footprint(from, from, -from, -from), new Footprint(-from, -from, from, from));
        for (int ramp = 1; ramp <= Ramps.MANY; ramp++) {
            final Footprint at = middles.get(ramp - 1);
            final double round = ramps.radius(ramp) + COURT;
            all.add(slab("court", Material.CONCRETE, new Footprint(at.across0() - round, at.across1() + round,
                    at.along0() - round, at.along1() + round), Grid.PAVEMENT, Grid.PAVEMENT + 2 * LAWN));
        }
        return structure(all);
    }

    private Solid slab(final String name, final Material material, final Footprint at, final double low,
                       final double high) {
        return Timbers.INSTANCE.block(name, Role.BASE, material, at.across0(), at.across1(), at.along0(), at.along1(),
                low, high);
    }

    private Structure structure(final List<Solid> solids) {
        return new Structure(solids.stream().map(solid -> new Structure.Part(new Elements.Platform(), solid)).toList(),
                StandIns.prisms(solids), List.of(), List.of());
    }
}
