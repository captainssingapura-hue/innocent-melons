package melons.innocent.demos.roads.ride;

import java.util.Locale;

import melons.innocent.core.flying.Turbines;

/**
 * A helicopter's turbines, in words.
 *
 * @param by them
 */
record Burning(Turbines by) implements Fuelled {

    private static final double KILO = 1_000;
    private static final double HOUR = 3_600;
    /** With no more than this left, in kilograms, it is time to be down. */
    private static final double LOW = 160;

    @Override
    public boolean runs() {
        return by.runs();
    }

    @Override
    public String engine() {
        return by.runs() ? String.format(Locale.ROOT, "%d engine%s, ready for %.0f kW", by.run(), by.run() == 1 ? "" :
                "s", by .most() / KILO)
                : by.fuel() > 0 ? "Engines stopped" : "Engines stopped, no fuel";
    }

    @Override
    public String battery() {
        return String.format(Locale.ROOT, "Gearbox at %.0f%% of its limit", 100 * by.gives() / by.by().limit());
    }

    @Override
    public String petrol() {
        return by.runs() ? String.format(Locale.ROOT, "Fuel %.0f kg, lasts %.1f h", by.fuel(), by.fuel() / by.burns()
                / HOUR) : String.format(Locale.ROOT, "Fuel %.0f kg", by.fuel());
    }

    @Override
    public boolean fails() {
        return !by.runs() || by.fuel() < LOW;
    }
}
