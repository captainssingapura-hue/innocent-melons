package melons.innocent.demos.roads.ride;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import melons.innocent.core.driving.four.Bound;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.driving.four.Loads;
import melons.innocent.core.driving.four.Why;

/**
 * What is seen of a car driven along a road, tick by tick: how fast it went, how high and how steep the road was, how
 * much of its weight was on the road and how far it moved, how far its body rolled and pitched, and what held it back.
 */
final class CarTally {

    private static final double G = 9.81;

    private final Car car;
    private final double weight;
    private final Map<Bound, Integer> bound = new EnumMap<>(Bound.class);
    private final double[] pressed;
    private final double[] across;
    private int ticks;
    private double fastest;
    private double sum;
    private double fore;
    private double aft;
    private double sideways;
    private double steepest;
    private double fallest;
    private double rolled;
    private double pitched;
    private double highest = Double.NEGATIVE_INFINITY;
    private double lowest = Double.POSITIVE_INFINITY;

    /** Of {@code car}, for at most {@code most} ticks. */
    CarTally(final Car car, final int most) {
        this.car = car;
        this.weight = car.mass() * G;
        this.pressed = new double[most];
        this.across = new double[most];
    }

    /** A tick that left it as {@code now}, as {@code why} explains. */
    void add(final Gripped now, final Why.Worked why) {
        final Loads loads = why.loads();
        bound.merge(why.bound(), 1, Integer::sum);
        pressed[ticks] = loads.sum() / weight;
        across[ticks] = Math.abs(why.across()) / G;
        ticks++;
        fastest = Math.max(fastest, now.speed());
        sum += now.speed();
        final double still = loads.sum() * car.front();
        fore = Math.max(fore, (loads.front() - still) / weight);
        aft = Math.max(aft, (still - loads.front()) / weight);
        sideways = Math.max(sideways, Math.abs(loads.left() - loads.right()) / 2 / weight);
        steepest = Math.max(steepest, now.lie().climb());
        fallest = Math.min(fallest, now.lie().climb());
        rolled = Math.max(rolled, Math.abs(why.roll()));
        pitched = Math.max(pitched, Math.abs(why.pitch()));
        highest = Math.max(highest, now.lie().up());
        lowest = Math.min(lowest, now.lie().up());
    }

    /** How far up and down it went, in metres. */
    double rose() {
        return highest - lowest;
    }

    /** The most of its weight moved forward, back and across, as shares of it. */
    double[] moved() {
        return new double[] {fore, aft, sideways};
    }

    /** What it says, in lines. */
    String said(final double length, final double seconds, final int met) {
        final double[] each = Arrays.copyOf(pressed, ticks);
        final double[] pulls = Arrays.copyOf(across, ticks);
        Arrays.sort(each);
        Arrays.sort(pulls);
        return String.format(Locale.ROOT, "the car: %.1f km in %.0f min %.0f s, %.1f km/h on average, %.1f at most;"
                + " from %.0f m to %.0f m and down again, climbing %.1f%% at most and going down %.1f%%; the edge"
                + " met %d times%n  its weight on the road %.2f to %.2f of itself (1 in 1,000 under %.2f, over %.2f);"
                + " moved forward %.3f of it, back %.3f, across %.3f at most; pulled across %.2f g in 999 of 1,000;"
                + " rolled %.2f and pitched %.2f degrees at most%n  held back, ticks: %s", length / 1000,
                Math.floor(seconds / 60), seconds % 60, sum / ticks * 3.6, fastest * 3.6, lowest, highest,
                100 * steepest, -100 * fallest, met, each[0], each[ticks - 1], each[ticks / 1000],
                each[ticks * 999 / 1000], fore, aft,
                sideways, pulls[ticks * 999 / 1000], Math.toDegrees(rolled), Math.toDegrees(pitched), bound);
    }
}
