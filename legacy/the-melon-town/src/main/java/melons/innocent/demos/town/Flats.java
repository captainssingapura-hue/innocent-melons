package melons.innocent.demos.town;

import com.example.fxsuite.building.spec.Finish;
import com.example.fxsuite.building.spec.PointBlockSpec;
import com.example.fxsuite.building.spec.SlabBlockSpec;
import com.example.fxsuite.building.spec.Walling;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.building.generic.GenericPointBlock;
import melons.innocent.building.generic.GenericSlabBlock;
import melons.innocent.forms.Tint;

import java.util.List;
import java.util.Optional;

/**
 * A town of public housing and nothing else: a few designs of slab block and of point block, each built once and stood
 * many times. A slab is long and low across, a corridor along one side; a point block is a tower round its lift lobby.
 * The sizes, storeys and paints are Claude's, within what the generic blocks allow.
 */
record Flats(List<Design> designs, long seed) implements Estate {

    private static final long SEED = 1_964;
    /** How far across its town is, a kilometre. */
    private static final double CELL = 100_000;

    /** How deep a slab is and its corridor, how high its first storey and the rest, how wide a point block's lobby. */
    private static final double WIDE = 1_205;
    private static final double CORRIDOR = 180;
    private static final double GROUND = 360;
    private static final double STOREY = 280;
    private static final double LOBBY = 900;
    /** How many of the designs are slabs, which come first. */
    private static final int SLABS = 4;

    /** Each design, built: the slabs first, then the point blocks. */
    Flats() {
        this(new Built().designs(), SEED);
    }

    @Override
    public Town town() {
        final Roads roads = new Roads(CELL);
        return new Town(roads, designs, new Housing(CELL, roads, designs, SLABS, seed).blocks(), List.of());
    }

    /** The designs as they are built. */
    private record Built() {

        List<Design> designs() {
            return List.of(slab(6_000, 12, "#e8dcc0"), slab(8_000, 16, "#cfdde6"), slab(10_000, 20, "#f0dfc4"),
                    slab(6_000, 25, "#d6e2d0"), point(16), point(24), point(30), point(36));
        }

        private Design slab(final double length, final int storeys, final String paint) {
            return new Design("block of flats", new Buildings.SlabBlock(), new GenericSlabBlock().build(
                    new SlabBlockSpec<>(length, WIDE, CORRIDOR, storeys, GROUND, STOREY, new Finish(Walling.BRICK,
                            Optional.of(new Tint(paint)), new Tint("#3c3f44"), new Tint("#6f8fa3")))));
        }

        private Design point(final int storeys) {
            return new Design("block of flats", new Buildings.PointBlock(), new GenericPointBlock().build(
                    new PointBlockSpec<>(storeys, LOBBY)));
        }
    }
}
