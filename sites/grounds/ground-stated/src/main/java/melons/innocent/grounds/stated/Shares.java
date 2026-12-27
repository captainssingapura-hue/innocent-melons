package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.EnumMap;
import java.util.Map;

/**
 * How much of a land is what, seen from straight above, as shares of one.
 *
 * @param sea     under the sea
 * @param grounds each kind of ground there is over it
 */
public record Shares(double sea, Map<Ground, Double> grounds) {

    /** How many spots of the longer side are looked at. */
    private static final int LOOKED = 256;
    /** How far to either side the land's lie is measured, where it does not know it, centimetres. */
    private static final double ASIDE = 1_500;

    public Shares {
        grounds = Map.copyOf(grounds);
    }

    /** Of {@code land}, covered as {@code by} says. */
    public Shares(final Relief land, final Restated by) {
        this(new Counted(land, by));
    }

    private Shares(final Counted counted) {
        this(counted.sea(), counted.grounds());
    }

    /** The share of it that is of {@code ground}. */
    public double of(final Ground ground) {
        return grounds.getOrDefault(ground, 0.0);
    }

    private static final class Counted {

        private final Map<Ground, Integer> met = new EnumMap<>(Ground.class);
        private int under;
        private int all;

        private Counted(final Relief land, final Restated by) {
            final double apart = Math.max(land.side(), land.deep()) / LOOKED;
            for (double across = apart / 2 - land.side() / 2; across < land.side() / 2; across += apart) {
                for (double along = apart / 2 - land.deep() / 2; along < land.deep() / 2; along += apart) {
                    final double high = land.high(across, along);
                    all++;
                    if (by.under(across, along, high)) {
                        under++;
                    } else {
                        met.merge(by.cover(across, along, high, upward(by, across, along)), 1, Integer::sum);
                    }
                }
            }
        }

        private double upward(final Restated by, final double across, final double along) {
            return by.faces(across, along).orElseGet(() -> new Spot(by.high(across - ASIDE, along) - by.high(across
                    + ASIDE, along), 2 * ASIDE, by.high(across, along - ASIDE) - by.high(across, along + ASIDE)).unit())
                    .up();
        }

        private double sea() {
            return (double) under / all;
        }

        private Map<Ground, Double> grounds() {
            final Map<Ground, Double> shares = new EnumMap<>(Ground.class);
            met.forEach((ground, many) -> shares.put(ground, (double) many / all));
            return shares;
        }
    }
}
