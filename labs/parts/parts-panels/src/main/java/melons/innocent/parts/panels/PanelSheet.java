package melons.innocent.parts.panels;

import java.util.List;

/**
 * A panel's sheet: how large it is, in centimetres, and what is fitted where on it. All that a mock of it is made
 * from, and all that whoever works it goes by.
 *
 * @param title    what is written along its top
 * @param wide     how wide it is
 * @param high     how high
 * @param fittings what is on it
 */
public record PanelSheet(String title, double wide, double high, List<Fitting> fittings) {

    /** How much of it along its top is for its title, in centimetres. */
    static final double HEAD = 1.8;

    public PanelSheet {
        fittings = List.copyOf(fittings);
        for (final Fitting one : fittings) {
            if (Math.abs(one.across()) + one.wide() / 2 > wide / 2 || one.foot() < -high / 2 || one.up() + one.high()
                    / 2 > high / 2 - HEAD) {
                throw new IllegalArgumentException(one + " is not on " + title + " whole");
            }
            fittings.stream().filter(other -> other != one && one.meets(other)).findFirst().ifPresent(other -> {
                throw new IllegalArgumentException("on " + title + " " + one + " and " + other + " are in one place");
            });
        }
    }
}
