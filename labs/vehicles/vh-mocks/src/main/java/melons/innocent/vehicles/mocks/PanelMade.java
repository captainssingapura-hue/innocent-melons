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
            -7.4, List.of("heading", "height", "speed", "to"), List.of("HEADING", "METRES UP", "KM/H", "LAND ON")),
    /** What flies one that stands in the air by itself, and where to. */
    BY_ITSELF("By itself", 36, List.of(
            new Fitting(Fitting.Sort.BUTTON, "flight", "FLY THERE", -14.5, 2.4, 5.6, 2.8),
            new Fitting(Fitting.Sort.BUTTON, "land", "LAND HERE", -14.5, -3, 5.6, 2.8)),
            -7.4, List.of("heading", "height", "speed", "to"), List.of("HEADING", "METRES OVER", "KM/H", "GO TO")),
    /** How much is done for whoever flies one by hand. */
    HELP("Help by hand", 21.4, List.of(), -6.9, List.of("over", "rises", "turns"), List.of("OVER GROUND", "UP AND DOWN",
            "TURNING")),
    /** How it goes. */
    FLIGHT("Flight", 23, List.of(
            new Fitting(Fitting.Sort.GAUGE, "goes", "KM/H", -7.4, 1, 6.8, 6.8),
            new Fitting(Fitting.Sort.GAUGE, "up", "METRES UP", 0, 1, 6.8, 6.8),
            new Fitting(Fitting.Sort.GAUGE, "climbs", "M/S UP", 7.4, 1, 6.8, 6.8)), 0, List.of(), List.of()),
    /** What drives it. */
    ENGINES("Engines", 19, List.of(
            new Fitting(Fitting.Sort.GAUGE, "power", "POWER", -5.4, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.LAMP, "fails", "FAILURE", 4.6, 1.8, 3, 3),
            new Fitting(Fitting.Sort.SCREEN, "fuel", "", 0, -4.8, 18, 2)), 0, List.of(), List.of()),
    /** What two jets do, each by itself; what is left for them to burn, and how heavy that leaves it. */
    JETS("Jets", 32.4, List.of(
            new Fitting(Fitting.Sort.GAUGE, "fan 1", "FAN 1", -12.8, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 1", "HEAT 1", -6.8, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.LAMP, "fails 1", "1 OUT", -1.9, 1.8, 3, 3),
            new Fitting(Fitting.Sort.LAMP, "fails 2", "2 OUT", 1.9, 1.8, 3, 3),
            new Fitting(Fitting.Sort.GAUGE, "fan 2", "FAN 2", 6.8, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 2", "HEAT 2", 12.8, 1.6, 5.6, 5.6),
            new Fitting(Fitting.Sort.SCREEN, "fuel", "", -6.2, -4.8, 18, 2),
            new Fitting(Fitting.Sort.SCREEN, "weighs", "", 9.4, -4.8, 11, 2)), 0, List.of(), List.of()),
    /** The same of four, whose lamps are together between them. */
    FOUR_JETS("Four jets", 48.4, List.of(
            new Fitting(Fitting.Sort.GAUGE, "fan 1", "FAN 1", -21.05, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 1", "HEAT 1", -16.15, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "fan 2", "FAN 2", -11.25, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 2", "HEAT 2", -6.35, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.LAMP, "fails 1", "1 OUT", -1.9, 3.6, 2.4, 2.4),
            new Fitting(Fitting.Sort.LAMP, "fails 2", "2 OUT", -1.9, -0.4, 2.4, 2.4),
            new Fitting(Fitting.Sort.LAMP, "fails 3", "3 OUT", 1.9, -0.4, 2.4, 2.4),
            new Fitting(Fitting.Sort.LAMP, "fails 4", "4 OUT", 1.9, 3.6, 2.4, 2.4),
            new Fitting(Fitting.Sort.GAUGE, "fan 3", "FAN 3", 6.35, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 3", "HEAT 3", 11.25, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "fan 4", "FAN 4", 16.15, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.GAUGE, "heat 4", "HEAT 4", 21.05, 1.6, 4.6, 4.6),
            new Fitting(Fitting.Sort.SCREEN, "fuel", "", -9, -4.8, 18, 2),
            new Fitting(Fitting.Sort.SCREEN, "weighs", "", 9, -4.8, 11, 2)), 0, List.of(), List.of()),
    /** What an airliner is set by to come in and to go off: each seen to by itself, or as a hand has it. */
    SETTING("Setting", 28.8, List.of(
            new Fitting(Fitting.Sort.SCREEN, "flaps", "", -10.35, 3.6, 6.4, 2),
            new Fitting(Fitting.Sort.LEVER, "flaps", "FLAPS", -10.35, -1.2, 4.4, 7, 9),
            new Fitting(Fitting.Sort.SCREEN, "legs", "", -3.45, 3.6, 6.4, 2),
            new Fitting(Fitting.Sort.LEVER, "legs", "LEGS", -3.45, -1.2, 4.4, 7, 3),
            new Fitting(Fitting.Sort.SCREEN, "spoilers", "", 3.45, 3.6, 6.4, 2),
            new Fitting(Fitting.Sort.LEVER, "spoilers", "SPOILERS", 3.45, -1.2, 4.4, 7, 4)),
            10.35, List.of("brakes"), List.of("BRAKES ITSELF")),
    /** What it lets down behind. */
    RAMP("Ramp", 9, List.of(new Fitting(Fitting.Sort.SWITCH, "ramp", "", 0, 1, 4, 6),
            new Fitting(Fitting.Sort.SCREEN, "ramp", "", 0, -4.8, 8.4, 2)), 0, List.of(), List.of()),
    /** What takes what hangs under it, and lets it go. */
    HOOK("Hook", 9, List.of(new Fitting(Fitting.Sort.SWITCH, "hook", "", 0, 1, 4, 6),
            new Fitting(Fitting.Sort.SCREEN, "hook", "", 0, -4.8, 8.4, 2)), 0, List.of(), List.of());

    private static final double HIGH = 14;
    /** How far apart a panel's knobs are, and how high the screens over them. */
    private static final double APART = 6.9;
    private static final double SCREENS = 3.6;

    private final PanelSheet sheet;

    PanelMade(final String title, final double wide, final List<Fitting> fittings, final double first,
              final List<String> knobs, final List<String> labels) {
        this.sheet = new PanelSheet(title, wide, HIGH, Stream.concat(fittings.stream(), IntStream.range(0, knobs
                .size()).boxed().flatMap(k -> Stream.of(new Fitting(Fitting.Sort.SCREEN, knobs.get(k), "", first + k
                        * APART, SCREENS, 6.4, 2), new Fitting(Fitting.Sort.KNOB, knobs.get(k), labels.get(k), first
                                + k * APART, -1.6, 5, 5)))).toList());
    }

    public PanelSheet sheet() {
        return sheet;
    }

    /** What it is for, in a sentence. */
    String about() {
        return switch (this) {
            case AUTOPILOT -> "What an aeroplane's autopilot is told by: on or off, a whole flight, and what it holds.";
            case BY_ITSELF -> "What sends a helicopter somewhere by itself, or has it land where it is.";
            case HELP -> "How much is done for whoever flies a helicopter by hand, over the ground, up and round.";
            case FLIGHT -> "How fast an aircraft goes, how high it is and how fast it climbs.";
            case ENGINES -> "How hard an aircraft's engines work, whether one fails, and what is left to burn.";
            case JETS -> "How fast the fans of an airliner's two jets turn, how hot they run and whether one fails.";
            case FOUR_JETS -> "The same of an airliner's four jets, from the left to the right.";
            case SETTING ->
                    "An airliner's flaps, legs and spoilers, by their levers, and how hard it brakes by itself.";
            case HOOK -> "The switch of a helicopter's hook, and whether something is on it.";
            case RAMP -> "The switch of a freighter's ramp, and how that stands.";
        };
    }
}
