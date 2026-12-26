package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * The figures of what each sort of vehicle is steered by, the middle of its wheel wherever that is.
 *
 * <p>How big the wheels are: a car's 38 cm across, as the retro saloon's maker lists its small cars' of that time; a
 * light pickup's 15.5 in, sources having it from 15 to 16; a heavy one's 16 in; both pickups' rims 4.5 in round the
 * grip; a truck's 45 cm, as its maker sells it. A car's is tipped 25 degrees from upright, as a study of drivers had it
 * in a middling saloon. All the rest is chosen.
 */
public record SteeringSizes() {

    private static final String SIGNALS = "signal stalk";
    private static final String WIPERS = "wiper stalk";
    private static final String GEARS = "gear stalk";

    /** A car's: four spokes, a broad pad, and a lever on either side. */
    public SteeringLines car(final Vec3 middle) {
        return new SteeringLines(middle, 65, new WheelLines(19, 1.4, 3.5,
                new WheelLines.Spokes(List.of(8.0, 172.0, 218.0, 322.0), 4, 2.6), new WheelLines.Rod(2.6, 3),
                new WheelLines.Pad(9, 5.5, 2, 2.6)),
                new ColumnLines(new WheelLines.Rod(1, 50), new ColumnLines.Tube(2.3, 8.5, 46),
                        new ColumnLines.Tube(4.6, 7.5, 22), List.of(
                        new ColumnLines.Stalk(SIGNALS, true, 0.7, 17, 11),
                        new ColumnLines.Stalk(WIPERS, false, 0.7, 17, 11))));
    }

    /** A light pickup's: a round pad on four spokes, and its gears on a lever by the wheel. */
    public SteeringLines pickup(final Vec3 middle) {
        return pickup(middle, 15.5 * 2.54 / 2);
    }

    /** A heavy one's: the same, larger. */
    public SteeringLines heavyPickup(final Vec3 middle) {
        return pickup(middle, 16 * 2.54 / 2);
    }

    /** A truck's: more level, larger and flat, its gears on a lever by it. */
    public SteeringLines truck(final Vec3 middle) {
        return new SteeringLines(middle, 30, new WheelLines(22.5, 1.5, 0,
                new WheelLines.Spokes(List.of(12.0, 168.0, 228.0, 312.0), 2.6, 2.6), new WheelLines.Rod(3, 4),
                new WheelLines.Pad(7.5, 7.5, 7.5, 2.2)),
                new ColumnLines(new WheelLines.Rod(1.1, 50), new ColumnLines.Tube(2.6, 7, 44),
                        new ColumnLines.Tube(5, 6, 20), List.of(
                        new ColumnLines.Stalk(SIGNALS, true, 0.8, 19, 9),
                        new ColumnLines.Stalk(GEARS, false, 0.8, 19, 9))));
    }

    private SteeringLines pickup(final Vec3 middle, final double round) {
        return new SteeringLines(middle, 62, new WheelLines(round, 4.5 * 2.54 / 2 / Math.PI, 4.5,
                new WheelLines.Spokes(List.of(5.0, 175.0, 240.0, 300.0), 4.6, 3), new WheelLines.Rod(3, 3.5),
                new WheelLines.Pad(8.5, 7.5, 5.5, 4)),
                new ColumnLines(new WheelLines.Rod(1.1, 52), new ColumnLines.Tube(2.6, 10, 47),
                        new ColumnLines.Tube(5.2, 9, 24), List.of(
                        new ColumnLines.Stalk(SIGNALS, true, 0.8, 17.5, 12.5),
                        new ColumnLines.Stalk(GEARS, false, 1.1, 21, 15))));
    }
}
