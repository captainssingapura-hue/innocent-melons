package melons.innocent.demos.roads.ride;

import java.util.Locale;

import melons.innocent.core.flying.Pistons;

/**
 * An aeroplane's engine with pistons, in words.
 *
 * @param by it
 */
record Cranking(Pistons by) implements Fuelled {

    private static final double KILO = 1_000;
    private static final double HOUR = 3_600;
    /** With no more than this left, in kilograms, it is time to be down. */
    private static final double LOW = 15;

    @Override
    public boolean runs() {
        return by.runs();
    }

    @Override
    public String engine() {
        return by.runs() ? String.format(Locale.ROOT, "Engine good for %.0f kW", by.most() / KILO)
                : by.fuel() > 0 ? "Engine stopped" : "Engine stopped, no fuel";
    }

    @Override
    public String battery() {
        return String.format(Locale.ROOT, "Working at %.0f%%", 100 * by.works());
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
