package melons.innocent.powertrain.twelvespeed;

/**
 * The teeth of a gearbox of twelve gears and four back, which are three things one after another. Two pairs take the
 * turning down to the lay shaft, one or the other, a small step apart. From there one of two pairs takes it up to the
 * main shaft, or a third by way of an idler, which turns it backwards; or the second of the first two pairs does, or
 * the input shaft itself turns the main one through that pair's upper gear. And behind, a set of planets gears it down
 * once more, or lets it through as it is.
 *
 * @param slow    the first pair, the slower: on the input shaft, and on the lay shaft
 * @param quick   the other
 * @param first   the pair for the lowest gears: on the main shaft, and on the lay shaft
 * @param second  the pair for those over them
 * @param reverse the pair for going back, which do not touch each other
 * @param idler   how many the one between those has
 * @param planets the planets
 */
public record GearboxTeeth(Pair slow, Pair quick, Pair first, Pair second, Pair reverse, int idler, Planets planets) {

    /** How many gears there are ahead, and how many back. */
    public static final int GEARS = 12;
    public static final int BACK = 4;
    private static final int LOW = GEARS / 2;

    /**
     * Two that turn each other.
     *
     * @param upper how many teeth the one on the input or the main shaft has
     * @param lay   how many the one on the lay shaft has
     */
    public record Pair(int upper, int lay) {
    }

    /**
     * The gears that go round.
     *
     * @param sun    how many teeth the middle one has
     * @param planet how many each that goes round it has
     * @param count  how many of those there are
     */
    public record Planets(int sun, int planet, int count) {
        public Planets {
            if (2 * (sun + planet) % count != 0) {
                throw new IllegalArgumentException(count + " planets do not go evenly between " + sun + " teeth and "
                        + (sun + 2 * planet));
            }
        }

        /** How many the ring round them has. */
        public int ring() {
            return sun + 2 * planet;
        }

        /** How many turns of the sun make one of what carries them, the ring held. */
        public double down() {
            return 1 + (double) ring() / sun;
        }
    }

    /** How many turns of the engine make one of the propeller shaft in {@code gear}, from the lowest, 1. */
    public double ahead(final int gear) {
        if (gear < 1 || gear > GEARS) {
            throw new IllegalArgumentException("no gear " + gear);
        }
        final double range = gear <= LOW ? planets.down() : 1;
        return range * switch ((gear - 1) / 2 % 3) {
            case 0 -> split(gear) * first.upper() / first.lay();
            case 1 -> split(gear) * second.upper() / second.lay();
            default -> split(gear) * quick.upper() / quick.lay();
        };
    }

    /** The same going back, the other way round. */
    public double back(final int gear) {
        if (gear < 1 || gear > BACK) {
            throw new IllegalArgumentException("no gear back " + gear);
        }
        return (gear <= BACK / 2 ? planets.down() : 1) * split(gear) * reverse.upper() / reverse.lay();
    }

    /** How many turns of the engine make one of the lay shaft: the first of each two gears by the slower pair. */
    private double split(final int gear) {
        final Pair by = gear % 2 == 1 ? slow : quick;
        return (double) by.lay() / by.upper();
    }
}
