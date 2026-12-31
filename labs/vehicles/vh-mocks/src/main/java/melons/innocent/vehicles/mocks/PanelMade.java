package melons.innocent.vehicles.mocks;

import melons.innocent.parts.panels.Fitting;
import melons.innocent.parts.panels.PanelSheet;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The panels there are for aircraft, any of them fitted to any dashboard: each says by what names it is wired
 * ({@link Fitting#wired}), and whatever has something by those names works with it.
 */
public enum PanelMade {

    /** What flies it by itself, where to, and what that holds. */
    AUTOPILOT("Autopilot", 36, List.of(
            new Fitting(Fitting.Sort.BUTTON, "autopilot", "HOLD", -14.5, 2.4, 5.6, 2.8),
            new Fitting(Fitting.Sort.BUTTON, "flight", "WHOLE FLIGHT", -14.5, -3, 5.6, 2.8)),
            List.of("heading", "height", "speed", "to"), List.of("HEADING", "METRES UP", "KM/H", "LAND ON")),
    /** How it goes. */
    FLIGHT("Flight", 23, List.of(
            new Fitting(Fitting.Sort.GAUGE, "goes", "KM/H", -7.4, 1, 6.8, 6.8),
            new Fitting(Fitting.Sort.GAUGE, "up", "METRES UP", 0, 1, 6.8, 6.8),
            new Fitting(Fitting.Sort.GAUGE, "climbs", "M/S UP", 7.4, 1, 6.8, 6.8)), List.of(), List.of()),
    /** What drives it. */
    ENGINES("Engines", 19, List.of(
            new Fitting(Fitting.Sort.GAUGE, "power", "POWER", -5.4, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.LAMP, "fails", "FAILURE", 4.6, 1.8, 3, 3),
            new Fitting(Fitting.Sort.SCREEN, "fuel", "", 0, -4.8, 18, 2)), List.of(), List.of()),
    /** What it lets down behind. */
    RAMP("Ramp", 9, List.of(new Fitting(Fitting.Sort.SWITCH, "ramp", "", 0, 1, 4, 6),
            new Fitting(Fitting.Sort.SCREEN, "ramp", "", 0, -4.8, 8.4, 2)), List.of(), List.of());

    private static final double HIGH = 14;
    /** From how far to the right a panel's knobs are, how far apart, and how high the screens over them. */
    private static final double KNOBS = -7.4;
    private static final double APART = 6.9;
    private static final double SCREENS = 3.6;

    private final PanelSheet sheet;

    PanelMade(final String title, final double wide, final List<Fitting> fittings, final List<String> knobs,
              final List<String> labels) {
        this.sheet = new PanelSheet(title, wide, HIGH, Stream.concat(fittings.stream(), IntStream.range(0, knobs
                .size()).boxed().flatMap(k -> Stream.of(new Fitting(Fitting.Sort.SCREEN, knobs.get(k), "", KNOBS + k
                        * APART, SCREENS, 6.4, 2), new Fitting(Fitting.Sort.KNOB, knobs.get(k), labels.get(k), KNOBS
                                + k * APART, -1.6, 5, 5)))).toList());
    }

    public PanelSheet sheet() {
        return sheet;
    }

    /** What it is for, in a sentence. */
    String about() {
        return switch (this) {
            case AUTOPILOT -> "What an aeroplane's autopilot is told by: on or off, a whole flight, and what it holds.";
            case FLIGHT -> "How fast an aeroplane goes, how high it is and how fast it climbs.";
            case ENGINES -> "How hard an aircraft's engines work, whether one fails, and what is left to burn.";
            case RAMP -> "The switch of a freighter's ramp, and how that stands.";
        };
    }
}
