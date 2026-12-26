package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;
import melons.innocent.physics.existences.SubWorlds;
import melons.innocent.road.surface.Placed;
import melons.innocent.road.surface.Section;
import melons.innocent.road.surface.Straight;
import melons.innocent.road.surface.Stretch;
import melons.innocent.road.surface.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * City streets as the buildings bench lays them round a tower, in one even grid: blocks all of a size with a street
 * on every side, kerbs round each block, a broken line down the middle of each street and none where two cross. In
 * the middle of the town four blocks and the streets between them are one park, and the spiral ramps stand in it.
 * Every stretch of street is the same one, laid again and again.
 *
 * @param many how many blocks there are each way, an even number
 */
record Grid(int many) implements Network {

    /** How far across a block is, between its streets' kerbs, in centimetres. */
    static final double BLOCK = 10_000;
    /** How high a block's pavement is: as high as its kerbs. */
    static final double PAVEMENT = Section.LOWEST + 15;
    /** A street: a kerb, room to stand a car, and a lane, each way. */
    private static final double KERB = 15;
    private static final double BESIDE = 250;
    private static final double LANE = 350;
    /** How many blocks across the park is, and how far from its middle each ramp's is. */
    private static final int PARK = 2;

    Grid {
        if (many < PARK + 2 || many % 2 != 0) {
            throw new IllegalArgumentException("an even number of blocks each way, some round the park: " + many);
        }
    }

    /** One of its blocks: which it is across and along, from none. */
    record Spot(int across, int along) {
    }

    private Section section() {
        return new Section(List.of(new Strip(Strip.Kind.KERB, KERB), new Strip(Strip.Kind.SHOULDER, BESIDE),
                new Strip(Strip.Kind.LANE, LANE), new Strip(Strip.Kind.LANE, LANE, true),
                new Strip(Strip.Kind.SHOULDER, BESIDE), new Strip(Strip.Kind.KERB, KERB)), 0, true);
    }

    /** How wide a street is, over its kerbs. */
    double street() {
        return section().wide();
    }

    /** How far it is from one block to the next. */
    double apart() {
        return BLOCK + street();
    }

    @Override
    public double cell() {
        return many * apart() + street();
    }

    /** Where the middle of the {@code at}th block is, from the town's. */
    double middle(final int at) {
        return (at + 0.5 - many / 2.0) * apart();
    }

    /** Where the {@code at}th street runs, the first before the first block. */
    double line(final int at) {
        return (at - many / 2.0) * apart();
    }

    /** Whether the park has that block. */
    boolean park(final Spot spot) {
        return park(spot.across()) && park(spot.along());
    }

    private boolean park(final int at) {
        return at >= (many - PARK) / 2 && at < (many + PARK) / 2;
    }

    /** Whether the park is on both sides of the street that runs so and so, beside the block so and so along it. */
    private boolean within(final int line, final int block) {
        return line > (many - PARK) / 2 && line < (many + PARK) / 2 && park(block);
    }

    /** How far across the park is, between the kerbs round it. */
    double parkland() {
        return PARK * BLOCK + (PARK - 1) * street();
    }

    @Override
    public List<Roads.Way> ways() {
        final List<Roads.Way> ways = new ArrayList<>(streets());
        ways.addAll(spirals());
        return ways;
    }

    @Override
    public List<Roads.Way> streets() {
        final List<Roads.Way> streets = new ArrayList<>();
        final Structure stretch = new Stretch(section(), BLOCK).structure();
        final Section open = new Section(List.of(new Strip(Strip.Kind.SHOULDER, street())), 0, false);
        final Structure crossing = new Stretch(open, street()).structure();
        for (int line = 0; line <= many; line++) {
            for (int block = 0; block < many; block++) {
                if (!within(line, block)) {
                    streets.add(way("street " + (streets.size() + 1), section(), BLOCK, stretch, line(line),
                            middle(block), 0));
                    streets.add(way("street " + (streets.size() + 1), section(), BLOCK, stretch, middle(block),
                            line(line), 90));
                }
            }
            for (int other = 0; other <= many; other++) {
                if (line != many / 2 || other != many / 2) {
                    streets.add(way("street " + (streets.size() + 1), open, street(), crossing, line(line),
                            line(other), 0));
                }
            }
        }
        return streets;
    }

    private Roads.Way way(final String name, final Section section, final double length, final Structure built,
                          final double across, final double along, final double turned) {
        return new Roads.Way(name, new SubWorlds.GenericRoad(), section, new Placed<>(new Straight(length, 0),
                Math.toRadians(turned), across, along), new Built(built, new Vec3(across, 0, along), turned));
    }

    /** The ramps, each in a quarter of the park. */
    @Override
    public List<Roads.Way> spirals() {
        final Ramps ramps = new Ramps(PAVEMENT);
        final double from = quarter();
        return List.of(ramps.way(1, -from, -from), ramps.way(2, from, -from), ramps.way(3, -from, from));
    }

    /** How far from the park's middle the middle of each of its quarters is. */
    double quarter() {
        return apart() / 2;
    }
}
