package melons.innocent.demos.roads.ride;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;

import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * An airliner's jets, in words.
 *
 * @param by them
 */
record Thrusting(Jets by) implements Fuelled {

    private static final double KILO = 1_000;
    private static final double HOUR = 3_600;
    /** With no more than this left for each of them, in kilograms, it is time to be down. */
    private static final double LOW = 600;

    @Override
    public boolean runs() {
        return by.run() > 0;
    }

    /** How fast the fan of each turns, of its most, as whoever flies it sets them by. */
    @Override
    public String engine() {
        return runs() ? failed() + "ans at " + IntStream.range(0, by.by().many()).mapToObj(k ->
                String.format(Locale.ROOT, "%.0f%%", 100 * by.turns(k))).collect(Collectors.joining(" ")) : by.fuel() >
                        0 ? "Engines stopped" : "Engines stopped, no fuel";
    }

    /** Which of them have failed, as the beginning of how fast all turn. */
    private String failed() {
        return by.still().isEmpty() ? "F" : "Engine " + by.still().stream().map(k -> Integer.toString(k + 1)).collect(
                Collectors.joining(" and ")) + " failed, f";
    }

    @Override
    public String battery() {
        return gives(null);
    }

    @Override
    public String petrol() {
        return runs() ? String.format(Locale.ROOT, "Fuel %.0f kg, lasts %.1f h", by.fuel(), by.fuel() / by.burnt()
                / HOUR) : String.format(Locale.ROOT, "Fuel %.0f kg", by.fuel());
    }

    @Override
    public boolean fails() {
        return by.run() < by.by().many() || by.fuel() < LOW * by.by().many();
    }

    @Override
    public String gives(final Flight now) {
        return String.format(Locale.ROOT, "pulls %.0f kN", by.pulls() / KILO);
    }
}
