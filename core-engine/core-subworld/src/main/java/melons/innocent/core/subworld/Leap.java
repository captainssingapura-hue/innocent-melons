package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * The jump: the engine that sends a walker off its feet into free fall. A jump is gathered while it is asked for,
 * and made when it is asked for no longer: let go at once it is a hop, with a share of all the walker can put into
 * a jump, and held long enough it is all of it. What it can put in is a budget of energy, as much as takes it
 * straight up from a stand at the speed said. Of that, as much as half goes to bring it toward the way it is asked
 * to go over the ground, by what it lacks of that; all the rest goes upward. So a jump from a stand asked ahead is
 * lower and goes forward, and a jump at a run, lacking nothing, goes as high as a jump straight up and is carried
 * on by the run. Once off, it is free fall's.
 *
 * @param hop  the share of the budget a jump let go at once has
 * @param full how long a jump is gathered before it has all of it, in seconds
 */
public record Leap(double hop, double full) {

    /** A hop has four tenths, and seven tenths of a second gather all. */
    public Leap() {
        this(0.4, 0.7);
    }

    /** The share of the budget a jump gathered for {@code gathered} seconds has. */
    public double share(final double gathered) {
        return hop + (1 - hop) * Math.min(1, Math.max(0, gathered) / full);
    }

    /**
     * The walker {@code trod} as it leaves its feet, asked to go as {@code wanted} over the ground, with
     * {@code share} of the budget that {@code jumps}, the speed of a full jump straight up from a stand, gives.
     */
    public Fell leapt(final Trod trod, final Spot wanted, final double jumps, final double share) {
        final double budget = jumps * jumps / 2 * share;
        final Spot lacks = new Spot(wanted.across() - trod.going().across(), 0,
                wanted.along() - trod.going().along());
        final double asked = lacks.dot(lacks) / 2;
        final Spot gained = asked == 0 ? lacks : lacks.times(Math.min(1, Math.sqrt(budget / 2 / asked)));
        final double up = Math.sqrt(2 * (budget - gained.dot(gained) / 2));
        return new Fell(trod.feet(), new Spot(trod.going().across() + gained.across(), up,
                trod.going().along() + gained.along()));
    }
}
