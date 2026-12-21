package melons.innocent.core.driving.balance;

/**
 * A motorcycle as the balance of its lean goes by it, in metres, seconds and radians: how high its and its rider's
 * middle is, which sets how much it turns the wrong way to lean; how quickly it leans at a standstill, the speed at
 * which that is halved, how well it is damped, and how fast it may lean and its rider ask; how far it may lean before
 * it touches down, how well its tyres grip, its wheelbase and its steering's lock; the speeds between which it goes
 * from being steered to being balanced; how much braking slows its leaning; how hard its brakes stop it; how far it
 * reaches either side of its middle; and how much more it leans to look at than its balance, for its tyres' width.
 *
 * @param high       how high the middle of it and its rider is
 * @param quick      how quickly it leans at a standstill, its natural frequency
 * @param halved     the speed at which it leans half as quickly
 * @param damped     how well its leaning is damped: one, so it never overshoots
 * @param fastest    how fast it may lean, a second
 * @param slewed     how fast what its rider asks may change, a second
 * @param leans      how far it may lean before something touches the ground
 * @param grip       how well its tyres grip: the most of its weight they hold sideways or along
 * @param wheelbase  how far apart its axles are
 * @param lock       how far its steering turns at most
 * @param balanced   the speed under which it is steered and not balanced at all
 * @param steered    and the speed over which it is balanced and not steered at all
 * @param braked     how much braking full on slows its leaning, as a share
 * @param stops      how hard its brakes full on stop it, a second each second
 * @param reach      how far it reaches either side of its middle
 * @param shown      how many times its balance it is drawn leaning
 */
public record Bike(double high, double quick, double halved, double damped, double fastest, double slewed,
                   double leans, double grip, double wheelbase, double lock, double balanced, double steered,
                   double braked, double stops, double reach, double shown) {

    public Bike {
        if (!(high > 0 && quick > 0 && halved > 0 && damped > 0 && fastest > 0 && slewed > 0 && leans > 0
                && leans < Math.PI / 2 && grip > 0 && wheelbase > 0 && lock > 0 && lock < Math.PI / 2
                && balanced >= 0 && steered > balanced && braked >= 0 && braked < 1 && stops > 0 && reach > 0
                && shown >= 1)) {
            throw new IllegalArgumentException("a motorcycle is some way high, leans some way and grips: " + high
                    + ", " + leans + ", " + grip);
        }
    }

    /** As the user's paper has it: its middle 70 cm up, a wheelbase of 1.4 m, leaning to 55 degrees, grip 1.1. */
    public Bike() {
        this(0.70, 7, 15, 1, Math.toRadians(120), Math.toRadians(150), Math.toRadians(55), 1.1, 1.40,
                Math.toRadians(35), 1.5, 4, 0.5, 9, 0.45, 1.07);
    }

    /** The same, its middle {@code high}, leaning so {@code quick}ly, halved at {@code halved}, to {@code leans}. */
    public Bike tuned(final double high, final double quick, final double halved, final double leans) {
        return new Bike(high, quick, halved, damped, fastest, slewed, leans, grip, wheelbase, lock, balanced, steered,
                braked, stops, reach, shown);
    }

    /** The same on a wheelbase of {@code wheelbase} with a lock of {@code lock}. */
    public Bike framed(final double wheelbase, final double lock) {
        return new Bike(high, quick, halved, damped, fastest, slewed, leans, grip, wheelbase, lock, balanced, steered,
                braked, stops, reach, shown);
    }

    /** How fast it may turn at most going {@code speed}, on its steering's lock. */
    public double locked(final double speed) {
        return speed * Math.tan(lock) / wheelbase;
    }

    /**
     * How far it may lean at most from the road going {@code speed} where the world pulls {@code pull}: the least of
     * how far before something touches down, how far its grip allows and how far its steering's lock allows.
     */
    public double most(final double speed, final double pull) {
        return Math.min(leans, Math.min(Math.atan(grip), Math.atan(speed * locked(speed) / pull)));
    }

    /** How quickly it leans going {@code speed}, braking {@code brake}. */
    public double quickness(final double speed, final double brake) {
        return quick / (1 + speed / halved) * (1 - braked * brake);
    }
}
