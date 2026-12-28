package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;

/**
 * The gearboxes there are to put behind an engine, each as one that is made: its gears, forward and back, how hard and
 * how fast it may be turned, and the axle's gear it goes with in a car or a truck.
 *
 * <p>Their makers': every ratio, but that makers and sellers do not agree on how the manual goes back; what the dual
 * clutch, the automatics and the axles are rated at; and how fast the dual clutch and the manual may turn, the
 * manual's as its own sister may. The stronger dual clutch is given the lighter one's gears; the manual is rated at
 * the most of its kind, which goes from 580 to 880 newton metres by its gears. Claude's estimates: how fast the
 * others may turn; what the truck's is rated at; how long each takes to change; how its clutches grip; and the
 * converters.
 */
public enum Gearboxes {
    DUAL_CLUTCH("7-speed dual clutch", 450, 8_000, 3.44, 3.55, new Gears.TwoClutches(new Ladder(3.91, 2.29, 1.65,
            1.30, 1.08, 0.88, 0.62), new Clutch(700, 0.03, 1_500, 1), 0.12)),
    STRONG_DUAL_CLUTCH("7-speed dual clutch", 700, 8_000, 3.44, 3.55, new Gears.TwoClutches(new Ladder(3.91, 2.29,
            1.65, 1.30, 1.08, 0.88, 0.62), new Clutch(1_050, 0.04, 1_500, 1), 0.12)),
    EIGHT_SPEED("8-speed automatic", 450, 7_500, 3.15, 3.317, new Gears.Automatic(new Ladder(4.714, 3.143, 2.106,
            1.667, 1.285, 1.000, 0.839, 0.667), new Converter(110, 1.9, 0.88, 540, 0.05), 0.2)),
    STRONG_EIGHT_SPEED("8-speed automatic", 700, 7_500, 3.15, 3.317, new Gears.Automatic(new Ladder(4.714, 3.143,
            2.106, 1.667, 1.285, 1.000, 0.839, 0.667), new Converter(95, 1.9, 0.88, 840, 0.07), 0.2)),
    TEN_SPEED("10-speed automatic", 800, 7_500, 3.55, 4.866, new Gears.Automatic(new Ladder(4.696, 2.985, 2.146,
            1.769, 1.520, 1.275, 1.000, 0.854, 0.689, 0.636), new Converter(100, 1.9, 0.88, 960, 0.06), 0.22)),
    HEAVY_TEN_SPEED("10-speed automatic", 1_400, 6_000, 3.73, 4.695, new Gears.Automatic(new Ladder(4.615, 2.919,
            2.132, 1.773, 1.519, 1.277, 1.000, 0.851, 0.687, 0.632), new Converter(88, 1.9, 0.88, 1_700, 0.1), 0.3)),
    MANUAL("6-speed manual", 880, 7_800, 3.31, 2.90, new Gears.OneClutch(new Ladder(2.66, 1.82, 1.30, 1.00, 0.77,
            0.50), new Clutch(1_250, 0.04, 1_800, 1), 0.2, 0.15, false)),
    TRUCK_TWELVE_SPEED("12-speed automated manual", 2_550, 2_500, 2.41, 20.9, new Gears.OneClutch(new Ladder(18.8,
            14.56, 11.13, 8.61, 6.58, 5.09, 3.7, 2.86, 2.19, 1.69, 1.29, 1.0), new Clutch(3_800, 0.25, 0, 0.5), 0.25,
            0.25, true));

    private final String title;
    private final double rated;
    private final double fastest;
    private final double axles;
    private final double back;
    private final Gears gears;

    Gearboxes(final String title, final double rated, final double fastest, final double axles, final double back,
              final Gears gears) {
        this.title = title;
        this.rated = rated;
        this.fastest = fastest;
        this.axles = axles;
        this.back = back;
        this.gears = gears;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** How hard an engine may turn it, in newton metres. */
    public double rated() {
        return rated;
    }

    /** The axles' own gear it goes with, where a vehicle has none of its own. */
    public double axles() {
        return axles;
    }

    /** Its gear for going back: how many times its first shaft turns to its last's once. */
    public double back() {
        return back;
    }

    /** It. */
    public Gears gears() {
        return gears;
    }

    /** When it changes, behind {@code motor}: as one made for hauling does, or as one for going about does. */
    Shifting shifting(final Motor motor) {
        return this == TRUCK_TWELVE_SPEED ? new HaulingShifts(motor).shifting() : new Shifting(motor);
    }

    /** Whether it can take all that {@code motor} pulls, and turns, right up to its limit. */
    public boolean fits(final Motor motor) {
        return motor.pulling().most() <= rated && motor.limit() <= fastest;
    }
}
