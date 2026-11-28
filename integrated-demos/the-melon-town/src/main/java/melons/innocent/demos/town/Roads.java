package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;
import melons.innocent.road.bridge.Bridge;
import melons.innocent.road.bridge.Flat;
import melons.innocent.road.bridge.Piers;
import melons.innocent.road.surface.Section;
import melons.innocent.road.surface.StreetSpec;
import melons.innocent.road.surface.StreetSurface;
import melons.innocent.road.surface.Straight;
import melons.innocent.road.surface.Stretch;
import melons.innocent.road.surface.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * The town's roads: one network of streets in a grid, and an elevated road across the town's middle. Streets run
 * both ways on four lines each, the ones along the town's width whole from edge to edge and the ones along its
 * length cut where they cross them. The elevated road runs along the town's length over its middle, between the
 * streets, eight metres up: a ramp up from the ground at each end, and between them a viaduct on single piers set
 * clear of the streets it crosses. Every figure is Claude's.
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
    private static final double PARAPET = 50;
    private static final double FALL = 0.025;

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

    /** Every street, stood where it runs. */
    List<Built> streets() {
        final List<Built> streets = new ArrayList<>();
        final double half = cell / 2;
        final double side = street() / 2;
        for (final double line : lines()) {
            // along the width, whole
            streets.add(street(cell, new Vec3(0, 0, line), 90));
            // along the length, between the streets it crosses
            double from = -half;
            for (final double crossing : lines()) {
                streets.add(street(crossing - side - from, new Vec3(line, 0, (from + crossing - side) / 2), 0));
                from = crossing + side;
            }
            streets.add(street(half - from, new Vec3(line, 0, (from + half) / 2), 0));
        }
        // from the streets at each end to the foot of the elevated road's ramps
        final double foot = VIADUCT / 2 + RAMP;
        final double end = lines().getLast() - side;
        streets.add(street(end - foot, new Vec3(0, 0, -(end + foot) / 2), 0));
        streets.add(street(end - foot, new Vec3(0, 0, (end + foot) / 2), 0));
        return streets;
    }

    /** The elevated road: a ramp up at each end and the viaduct between, stood where they run. */
    List<Built> elevatedRoad() {
        final List<Double> piers = new ArrayList<>();
        for (double s = SPAN / 2; s < VIADUCT; s += SPAN) {
            piers.add(s);
        }
        final Structure viaduct = new Bridge(section(), new Straight(VIADUCT, HIGH), DEPTH, piers, Piers.SINGLE,
                new Flat(0)).structure();
        final Structure ramp = new Bridge(section(), new Straight(RAMP, 0, HIGH / RAMP), DEPTH,
                List.of(RAMP / 4, RAMP / 2, RAMP * 3 / 4), Piers.SINGLE, new Flat(0)).structure();
        final double middle = (VIADUCT + RAMP) / 2;
        return List.of(new Built(viaduct, new Vec3(0, 0, 0), 0), new Built(ramp, new Vec3(0, 0, -middle), 0),
                new Built(ramp, new Vec3(0, 0, middle), 180));
    }

    private Built street(final double length, final Vec3 at, final double turned) {
        final Stretch stretch = new Stretch(new StreetSurface().section(spec(length)), length);
        return new Built(stretch.structure(), at, turned);
    }

    private StreetSpec<Civilization, CommonEras.Contemporary> spec(final double length) {
        return new StreetSpec<>(LANES, LANE, Math.max(1_000, length));
    }

    /** The elevated road's own road: a shoulder, two lanes each way, a shoulder. */
    private Section section() {
        return new Section(List.of(new Strip(Strip.Kind.SHOULDER, SHOULDER),
                new Strip(Strip.Kind.LANE, ELEVATED_LANE), new Strip(Strip.Kind.LANE, ELEVATED_LANE),
                new Strip(Strip.Kind.LANE, ELEVATED_LANE, true), new Strip(Strip.Kind.LANE, ELEVATED_LANE, true),
                new Strip(Strip.Kind.SHOULDER, SHOULDER)), FALL, true);
    }
}
