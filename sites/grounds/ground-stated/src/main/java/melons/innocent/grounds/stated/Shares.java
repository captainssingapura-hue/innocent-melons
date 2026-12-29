package melons.innocent.grounds.stated;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.EnumMap;
import java.util.Map;

/**
 * How much of a land is what, seen from straight above, as shares of one.
 *
 * @param sea     under the sea
 * @param snowed  under snow, whatever else it is: under the trees of a wood as well
 * @param grounds each kind of ground there is over it
 */
public record Shares(double sea, double snowed, Map<Ground, Double> grounds) {

    /** How many spots of the longer side are looked at. */
    private static final int LOOKED = 256;

    public Shares {
        grounds = Map.copyOf(grounds);
    }

    /** Of {@code land}, covered as {@code by} says. */
    public Shares(final Relief land, final Restated by) {
        this(new Counted(land, by));
    }

    private Shares(final Counted counted) {
        this(counted.of(counted.under), counted.of(counted.snowed), counted.grounds());
    }

    /** The share of it that is of {@code ground}. */
    public double of(final Ground ground) {
        return grounds.getOrDefault(ground, 0.0);
    }

    private static final class Counted {

        private final Map<Ground, Integer> met = new EnumMap<>(Ground.class);
        private int under;
        private int snowed;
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
                        covered(by, across, along, high);
                    }
                }
            }
        }

        private void covered(final Restated by, final double across, final double along, final double high) {
            final double upward = by.upward(across, along);
            final Ground ground = by.cover(across, along, high, upward);
            met.merge(ground, 1, Integer::sum);
            if (ground == Ground.SNOW || ground == Ground.FOREST && by.beneath(across, along, high, upward)
                    == Ground.SNOW) {
                snowed++;
            }
        }

        private double of(final int many) {
            return (double) many / all;
        }

        private Map<Ground, Double> grounds() {
            final Map<Ground, Double> shares = new EnumMap<>(Ground.class);
            met.forEach((ground, many) -> shares.put(ground, of(many)));
            return shares;
        }
    }
}
