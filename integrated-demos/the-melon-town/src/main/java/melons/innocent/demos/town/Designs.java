package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.spec.Finish;
import com.example.fxsuite.building.spec.PointBlockSpec;
import com.example.fxsuite.building.spec.SlabBlockSpec;
import com.example.fxsuite.building.spec.Walling;
import melons.innocent.building.generic.GenericPointBlock;
import melons.innocent.building.generic.GenericSlabBlock;
import melons.innocent.forms.Tint;

import java.util.List;
import java.util.Optional;

/**
 * The town's public housing: a few designs of slab block and of point block, each built once and stood many times.
 * A slab is long and low across, a corridor along one side; a point block is a tower round its lift lobby. They stand
 * in for every high-rise building until other kinds of building are brought over. The sizes, storeys and paints are
 * Claude's, within what the generic blocks allow.
 */
record Designs() {

    /** How deep a slab is and its corridor, how high its first storey and the rest, how wide a point block's lobby. */
    private static final double WIDE = 1_205;
    private static final double CORRIDOR = 180;
    private static final double GROUND = 360;
    private static final double STOREY = 280;
    private static final double LOBBY = 900;

    /** Each design, built: the slabs first, then the point blocks. */
    List<Structure> built() {
        final GenericSlabBlock slab = new GenericSlabBlock();
        final GenericPointBlock point = new GenericPointBlock();
        return List.of(
                slab.build(new SlabBlockSpec<>(6_000, WIDE, CORRIDOR, 12, GROUND, STOREY, finish("#e8dcc0"))),
                slab.build(new SlabBlockSpec<>(8_000, WIDE, CORRIDOR, 16, GROUND, STOREY, finish("#cfdde6"))),
                slab.build(new SlabBlockSpec<>(10_000, WIDE, CORRIDOR, 20, GROUND, STOREY, finish("#f0dfc4"))),
                slab.build(new SlabBlockSpec<>(6_000, WIDE, CORRIDOR, 25, GROUND, STOREY, finish("#d6e2d0"))),
                point.build(new PointBlockSpec<>(16, LOBBY)),
                point.build(new PointBlockSpec<>(24, LOBBY)),
                point.build(new PointBlockSpec<>(30, LOBBY)),
                point.build(new PointBlockSpec<>(36, LOBBY)));
    }

    /** How many of the designs are slabs, which come first. */
    int slabs() {
        return 4;
    }

    private Finish finish(final String paint) {
        return new Finish(Walling.BRICK, Optional.of(new Tint(paint)), new Tint("#3c3f44"), new Tint("#6f8fa3"));
    }
}
