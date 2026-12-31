package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;

/**
 * What the air of a place is like: the wind over it, with its gusts, and how thin the air is so high over the sea. The
 * same spot at the same time has the same air whenever it is asked.
 *
 * @param from  which way the wind comes from, in radians to the right of the way along
 * @param speed how fast it is ten metres over the ground, in metres a second
 * @param gusts how much of that it comes and goes by, up to one
 */
public record Weather(double from, double speed, double gusts) {

    /** How high over the ground the wind is said to be so fast; how it grows from there, and how high up it no more
     * does. */
    private static final double SAID = 10;
    private static final double GROWS = 1.0 / 7;
    private static final double TOP = 400;
    /** How long, in metres, gusts are, the longest first; and how much of the whole each is. */
    private static final double LONG = 410;
    private static final double SHORTER = 0.37;
    private static final double LESS = 0.62;
    private static final int KINDS = 3;
    /** How much of a gust goes aside and how much up and down; and how high up it may do that freely. */
    private static final double ASIDE = 0.7;
    private static final double UP = 0.5;
    private static final double FREE = 60;
    /** How much thinner the air is for each metre up, and how that tells, as the air is on a usual day. */
    private static final double THINNER = 2.2558e-5;
    private static final double TELLS = 4.256;
    private static final double HIGHEST = 11_000;

    public Weather {
        if (!(speed >= 0 && gusts >= 0 && gusts <= 1)) {
            throw new IllegalArgumentException("a wind, and how it comes and goes: " + speed + ", " + gusts);
        }
    }

    /** Still. */
    public Weather() {
        this(0, 0, 0);
    }

    /** How heavy a cubic metre of the air is so high over the sea, in metres. */
    public double thick(final double sea) {
        return Air.USUAL * Math.pow(1 - THINNER * Math.clamp(sea, 0, HIGHEST), TELLS);
    }

    /**
     * How the air goes at a spot, so high {@code over} the ground there, at a time in seconds. The gusts go along with
     * the
     * wind.
     */
    public Spot goes(final Spot at, final double over, final double time) {
        if (speed == 0) {
            return new Spot(0, 0, 0);
        }
        final double fast = speed * Math.pow(Math.clamp(over, 1, TOP) / SAID, GROWS);
        final Spot down = new Spot(-Math.sin(from), 0, -Math.cos(from));
        final Spot right = new Spot(down.along(), 0, -down.across());
        final double gone = at.dot(down) - speed * time;
        final double beside = at.dot(right);
        final double along = gust(gone, beside, 0.3);
        final double aside = ASIDE * gust(gone, beside, 2.1);
        final double up = UP * gust(gone, beside, 4.4) * Math.clamp(over / FREE, 0, 1);
        return down.times(fast * (1 + gusts * along)).plus(right.times(fast * gusts * aside)).plus(new Spot(0, fast *
                gusts * up, 0));
    }

    /** From less one to one, so far along with the wind and to its side; {@code other} for another that goes with it.
     * */
    private double gust(final double gone, final double beside, final double other) {
        double all = 0;
        double sum = 0;
        double size = LONG;
        double share = 1;
        for (int kind = 0; kind < KINDS; kind++) {
            all += share * Math.sin(2 * Math.PI * (gone + 0.35 * beside * Math.sin(other + kind)) / size + other * (kind
                    + 1) + Math.sin(2 * Math.PI * beside / (2.7 * size) + other));
            sum += share;
            size *= SHORTER;
            share *= LESS;
        }
        return all / sum;
    }
}
