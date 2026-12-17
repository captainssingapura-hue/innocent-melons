package melons.innocent.demos.town;

import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import melons.innocent.demos.village.Built;
import melons.innocent.physics.existences.SubWorlds;
import melons.innocent.road.bridge.Carried;
import melons.innocent.road.bridge.Flat;
import melons.innocent.road.bridge.GenericSpiralRamp;
import melons.innocent.road.bridge.Spiral;
import melons.innocent.road.bridge.SpiralRampSpec;
import melons.innocent.road.bridge.Helix;
import melons.innocent.road.surface.Placed;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Three spiral ramps, each by itself and ending in the air: a tight one of two turns round a core; a wide one of a
 * single turn on columns; and a tall one of four turns on columns.
 *
 * @param level how high the ground is that they stand on, in centimetres
 */
record Ramps(double level) {

    /** How many there are. */
    static final int MANY = 3;

    private SpiralRampSpec<Civilization, CommonEras.Contemporary> spec(final int number) {
        return switch (number) {
            case 1 -> new SpiralRampSpec<>(1, 350, 50, 1_400, 700, 2, Carried.CORE);
            case 2 -> new SpiralRampSpec<>(2, 350, 100, 3_000, 800, 1, Carried.COLUMNS);
            case MANY -> new SpiralRampSpec<>(1, 350, 50, 1_800, 800, 4, Carried.COLUMNS);
            default -> throw new IllegalArgumentException("there are " + MANY + " ramps, and no " + number);
        };
    }

    /** How far the line of the one so numbered, from one, is from its middle. */
    double radius(final int number) {
        return spec(number).radius();
    }

    /** The one so numbered, its middle there. */
    Roads.Way way(final int number, final double across, final double along) {
        final Spiral own = new GenericSpiralRamp().spiral(spec(number));
        final Helix round = own.helix();
        final Placed<Helix> line = new Placed<>(new Helix(round.radius(), round.rise(), round.turns(),
                round.level() + level), 0, across, along);
        final Spiral placed = new Spiral(own.section(), line, own.depth(), own.carried(), new Flat(level));
        return new Roads.Way("spiral ramp " + number, new SubWorlds.GenericElevatedRoad(), placed.section(), line,
                new Built(placed.structure(), new Vec3(0, 0, 0), 0));
    }
}
