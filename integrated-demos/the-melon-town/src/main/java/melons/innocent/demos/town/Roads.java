package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;
import melons.innocent.physics.existences.SubWorlds;
import melons.innocent.road.bridge.Bridge;
import melons.innocent.road.bridge.Carried;
import melons.innocent.road.bridge.Flat;
import melons.innocent.road.bridge.GenericSpiralRamp;
import melons.innocent.road.bridge.Helix;
import melons.innocent.road.bridge.Piers;
import melons.innocent.road.bridge.Spiral;
import melons.innocent.road.bridge.SpiralRampSpec;
import melons.innocent.road.surface.Course;
import melons.innocent.road.surface.Placed;
import melons.innocent.road.surface.Section;
import melons.innocent.road.surface.StreetSpec;
import melons.innocent.road.surface.StreetSurface;
import melons.innocent.road.surface.Straight;
import melons.innocent.road.surface.Stretch;
import melons.innocent.road.surface.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * The town's roads: one network of streets in a grid, an elevated road across the town's middle, and three spiral
 * ramps standing by themselves. Streets run both ways on four lines each, the ones along the town's width whole
 * from edge to edge and the ones along its length cut where they cross them. The elevated road runs along the
 * town's length over its middle, between the streets, eight metres up: a ramp up from the ground at each end, and
 * between them a viaduct on single piers set clear of the streets it crosses. The spirals stand on plots among the
 * housing, each ending in the air at its top. Every figure is Claude's.
 *
 * <p>Every road is one description, its section across and its course where it lies in the town, and what is
 * drawn, what is in the way and the surface that is walked all come of that.
 *
 * @param cell how far across the town is, in centimetres
 */
record Roads(double cell) {

    /** How many lanes each way a street has and how wide each is. */
    private static final int LANES = 2;
    private static final double LANE = 325;
    /** The elevated road: how high, how long its viaduct, how long and steep each ramp, how deep its deck. */
    static final double HIGH = 800;
    static final double VIADUCT = 60_000;
    static final double RAMP = 10_000;
    private static final double DEPTH = 150;
    private static final double SPAN = 3_000;
    /** Its road: a shoulder, two lanes each way and a shoulder, and its parapets. */
    private static final double SHOULDER = 100;
    private static final double ELEVATED_LANE = 350;
    static final double PARAPET = 50;
    static final double FALL = 0.025;
    /** How far round a spiral's line a plot is kept clear for it, beyond the line, in centimetres. */
    private static final double ROUND = 1_000;

    /**
     * A road: its section across, swept along its course where it lies in the town, and the thing built of it.
     *
     * @param name    what it is called
     * @param kind    what kind of sub-world it is
     * @param section the road across
     * @param course  its line, where it is in the town
     * @param built   what is built of it, drawn and in the way
     */
    record Way(String name, Leaf<?> kind, Section section, Course course, Built built) {
    }

    /**
     * Ground kept clear of housing: a square so far each way from its middle.
     *
     * @param across where its middle is across
     * @param along  where its middle is along
     * @param half   how far it reaches each way
     */
    record Plot(double across, double along, double half) {
    }

    /** Where the streets run, from the town's middle, the same lines both ways. */
    List<Double> lines() {
        return List.of(-0.45 * cell, -0.15 * cell, 0.15 * cell, 0.45 * cell);
    }

    /** How wide a street is, kerb to kerb. */
    double street() {
        return new StreetSurface().section(spec(1_000)).wide();
    }

    /** How far either side of the town's middle the elevated road reaches, its parapets included. */
    double elevated() {
        return section().wide() / 2 + PARAPET;
    }

    /** Every road there is: the streets, the elevated road, the spirals. */
    List<Way> ways() {
        final List<Way> ways = new ArrayList<>(streets());
        ways.addAll(elevatedRoad());
        ways.addAll(spirals());
        return ways;
    }

    /** Every street, where it runs. */
    List<Way> streets() {
        final List<Way> streets = new ArrayList<>();
        final double half = cell / 2;
        final double side = street() / 2;
        for (final double line : lines()) {
            // along the width, whole
            streets.add(street(streets.size() + 1, cell, new Vec3(0, 0, line), 90));
            // along the length, between the streets it crosses
            double from = -half;
            for (final double crossing : lines()) {
                streets.add(street(streets.size() + 1, crossing - side - from,
                        new Vec3(line, 0, (from + crossing - side) / 2), 0));
                from = crossing + side;
            }
            streets.add(street(streets.size() + 1, half - from, new Vec3(line, 0, (from + half) / 2), 0));
        }
        // from the streets at each end to the foot of the elevated road's ramps
        final double foot = VIADUCT / 2 + RAMP;
        final double end = lines().getLast() - side;
        streets.add(street(streets.size() + 1, end - foot, new Vec3(0, 0, -(end + foot) / 2), 0));
        streets.add(street(streets.size() + 1, end - foot, new Vec3(0, 0, (end + foot) / 2), 0));
        return streets;
    }

    /** The elevated road: the viaduct, then the ramp up to it at each end, each where it runs. */
    List<Way> elevatedRoad() {
        final List<Double> piers = new ArrayList<>();
        for (double s = SPAN / 2; s < VIADUCT; s += SPAN) {
            piers.add(s);
        }
        final double middle = (VIADUCT + RAMP) / 2;
        final Leaf<?> kind = new SubWorlds.GenericElevatedRoad();
        final List<Double> under = List.of(RAMP / 4, RAMP / 2, RAMP * 3 / 4);
        final Course level = new Placed<>(new Straight(VIADUCT, HIGH));
        final Course south = new Placed<>(new Straight(RAMP, 0, HIGH / RAMP), 0, 0, -middle);
        final Course north = new Placed<>(new Straight(RAMP, 0, HIGH / RAMP), Math.PI, 0, middle);
        return List.of(
                new Way("elevated road 1", kind, section(), level, standing(new Bridge(section(), level, DEPTH,
                        piers, Piers.SINGLE, new Flat(0)).structure())),
                new Way("elevated road 2", kind, section(), south, standing(new Bridge(section(), south, DEPTH,
                        under, Piers.SINGLE, new Flat(0)).structure())),
                new Way("elevated road 3", kind, section(), north, standing(new Bridge(section(), north, DEPTH,
                        under, Piers.SINGLE, new Flat(0)).structure())));
    }

    /**
     * Three spiral ramps, each by itself on a plot among the housing: a tight one of two turns round a core; a wide
     * one of a single turn on columns, as high as the viaduct; and a tall one of four turns on columns.
     */
    List<Way> spirals() {
        return List.of(
                spiral(1, new SpiralRampSpec<>(1, 350, 50, 1_400, 700, 2, Carried.CORE), -8_000, -30_000),
                spiral(2, new SpiralRampSpec<>(2, 350, 100, 3_000, 800, 1, Carried.COLUMNS), 8_500, -30_000),
                spiral(3, new SpiralRampSpec<>(1, 350, 50, 1_800, 800, 4, Carried.COLUMNS), -8_000, 30_000));
    }

    /** The ground each spiral stands on, kept clear of housing. */
    List<Plot> plots() {
        return spirals().stream().map(way -> {
            final Placed<?> line = (Placed<?>) way.course();
            return new Plot(line.across(), line.along(), ((Helix) line.course()).radius() + ROUND);
        }).toList();
    }

    private Way spiral(final int number, final SpiralRampSpec<Civilization, CommonEras.Contemporary> spec,
                       final double across, final double along) {
        final Spiral own = new GenericSpiralRamp().spiral(spec);
        final Placed<Helix> line = new Placed<>(own.helix(), 0, across, along);
        final Spiral placed = new Spiral(own.section(), line, own.depth(), own.carried(), new Flat(0));
        return new Way("spiral ramp " + number, new SubWorlds.GenericElevatedRoad(), placed.section(), line,
                standing(placed.structure()));
    }

    private Way street(final int number, final double length, final Vec3 at, final double turned) {
        final Section across = new StreetSurface().section(spec(length));
        final Course course = new Placed<>(new Straight(length, 0), Math.toRadians(turned), at.x(), at.z());
        return new Way("street " + number, new SubWorlds.GenericRoad(), across, course,
                standing(new Stretch(across, course).structure()));
    }

    /** A thing built where its own course has it: stood at the town's middle, turned no way. */
    private Built standing(final Structure structure) {
        return new Built(structure, new Vec3(0, 0, 0), 0);
    }

    private StreetSpec<Civilization, CommonEras.Contemporary> spec(final double length) {
        return new StreetSpec<>(LANES, LANE, Math.max(1_000, length));
    }

    /** The elevated road across: a shoulder, two lanes each way, a shoulder. */
    private Section section() {
        return new Section(List.of(new Strip(Strip.Kind.SHOULDER, SHOULDER),
                new Strip(Strip.Kind.LANE, ELEVATED_LANE), new Strip(Strip.Kind.LANE, ELEVATED_LANE),
                new Strip(Strip.Kind.LANE, ELEVATED_LANE, true), new Strip(Strip.Kind.LANE, ELEVATED_LANE, true),
                new Strip(Strip.Kind.SHOULDER, SHOULDER)), FALL, true);
    }
}
