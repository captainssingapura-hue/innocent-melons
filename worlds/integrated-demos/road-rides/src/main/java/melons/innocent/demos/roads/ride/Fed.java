package melons.innocent.demos.roads.ride;

import melons.innocent.vehicles.driven.Generating;

import java.util.Locale;

/**
 * What an aircraft's motors are fed by, in words.
 *
 * @param by it
 */
record Fed(Generating by) {

    private static final double KILO = 1_000;
    /** How heavy a litre of petrol is, in kilograms. */
    private static final double LITRE = 0.74;
    /** Less than this comes and goes and is not told of, in watts. */
    private static final double SOME = 500;
    /** With less left than this, in seconds, it is time to be down. */
    private static final double SOON = 60;

    String engine() {
        return by.runs() ? String.format(Locale.ROOT, "Engine %.0f rpm, gives %.0f kW", by.rpm(), by
                .gives() / KILO) : by.fuel() > 0 ? "Engine stopped" : "Engine stopped, no petrol";
    }

    String battery() {
        final double over = by.gives() - by.draws();
        final String does = !by.runs() && by.draws() > SOME ? String.format(Locale.ROOT, ", lasts %.0f s", by.lasts())
                : Math.abs(over) < SOME ? "" : String.format(Locale.ROOT, ", %s %.0f kW", over > 0 ? "takes" : "gives",
                        Math.abs(over) / KILO);
        return String.format(Locale.ROOT, "Battery %.0f%%%s", 100 * by.share(), by.charge() <= 0 ? ", empty" : does);
    }

    String petrol() {
        return String.format(Locale.ROOT, "Petrol %.1f l", by.fuel() / LITRE);
    }

    /** Whether there is something about it that whoever flies it has to know at once. */
    boolean fails() {
        return !by.runs() || by.lasts() < SOON;
    }
}
