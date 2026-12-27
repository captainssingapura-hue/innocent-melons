package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Retarder;

import java.util.Optional;

/**
 * An engine by itself on a test stand, bolted to nothing but what holds its crank back and says how hard: let rev free,
 * loaded by a water brake, or held at some speed, where the stand turns it if it will not turn itself, so what it holds
 * back can be read too. Stepped a moment at a time; it lets go of an engine that is not running.
 *
 * <p>How soon it brings an engine to the speed it is to be held at, from standing to its limit in two seconds, is
 * Claude's estimate; what it weighs itself is left out.
 *
 * @param motor the engine
 * @param brake its own brake, where it has one
 */
public record EngineStand(Motor motor, Optional<Retarder> brake) {

    /** How long a step is cut into for its sums, at most, in seconds. */
    private static final double FINE = 1.0 / 960;
    private static final double MINUTE = 60 / (2 * Math.PI);
    private static final double DEGREES = 6;
    private static final double BRINGS = 2;

    /** {@code seconds} on from {@code was}, doing as {@code asked}. */
    public Stood stepped(final Stood was, final StandAsked asked, final double seconds) {
        final int times = Math.max(1, (int) Math.ceil(seconds / FINE - 1e-9));
        final double fine = seconds / times;
        final Fuelling fuelling = new Fuelling(motor, was.engine());
        double revs = was.engine().revs();
        double turned = was.turned();
        double braking = 0;
        double makes = 0;
        double taken = 0;
        for (int k = 0; k < times; k++) {
            fuelling.followed(asked.throttle(), fine);
            final double pull = fuelling.pull(asked.on(), true, revs, 1, 1);
            braking = braked(fuelling, asked, revs);
            final double at = revs;
            final double share = braking;
            makes = pull - brake.map(b -> b.held(share, at)).orElse(0.0);
            final StandLoad load = fuelling.fires() ? asked.load() : new StandLoad();
            final double next;
            if (load.way() == StandLoad.Way.HELD) {
                final double most = motor.limit() / BRINGS * fine;
                next = Math.max(0, revs + Math.clamp(load.amount() - revs, -most, most));
                taken = makes - motor.heavy() * (next - revs) / MINUTE / fine;
            } else {
                final double spun = revs / motor.limit();
                taken = load.way() == StandLoad.Way.WATER ? load.amount() * spun * spun : 0;
                next = Math.max(0, revs + (makes - taken) / motor.heavy() * MINUTE * fine);
            }
            turned += (revs + next) / 2 * DEGREES * fine;
            revs = next;
        }
        return new Stood(fuelling.now(revs, Math.clamp(taken / motor.pulling().pull(revs), 0, 1)), braking, makes,
                taken, turned);
    }

    /** How much of its own brake is on: what is asked, once its throttle is shut, turning fast enough. */
    private double braked(final Fuelling fuelling, final StandAsked asked, final double revs) {
        return fuelling.fires() && asked.throttle() <= 0 && fuelling.shut()
                && brake.filter(b -> revs >= b.from()).isPresent() ? asked.braking() : 0;
    }
}
