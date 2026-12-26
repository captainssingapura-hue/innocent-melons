package melons.innocent.core.driving.rider;

import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Pulling;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.balance.Leant;

/**
 * A rider that rides a motorcycle along its road with nobody at the keys: it looks ahead by as long as its machine
 * takes to lean, asks the lean that the bend there wants at the speed it will go, and corrects by where it will be by
 * then against the line it keeps to; it opens the throttle or brakes toward the speed planned a little ahead. It is a
 * controller over the engine, which it tells as anyone at the keys would, and is no part of it. In metres and seconds.
 *
 * @param plan  how fast it may go along the road
 * @param pulls how hard its drivetrain could pull, as it reckons it
 * @param pull  how hard the world pulls
 */
public record Rider(Plan plan, Pulling pulls, double pull) {

    /** How far ahead it looks for its speed, and how soon it would have it; the most it corrects by, of its weight. */
    private static final double SOON = 0.12;
    private static final double SETTLES = 0.25;
    private static final double MOST = 0.45;
    private static final double OVER = 1.03;
    /** How far ahead it looks for its speed at the least, a little more than the plan's places are apart. */
    private static final double NEAREST = 2.5;

    /** What it tells {@code ridden}'s engine. */
    public Told told(final Balanced ridden) {
        final double speed = ridden.speed();
        final Leant own = ridden.own();
        final Lie lie = ridden.lie();
        final double quick = ridden.bike().quickness(speed, 0);
        final double lag = Math.clamp(1.7 / quick, 0.12, 1.4);
        final Lie ahead = ridden.course().at(own.along() + speed * lag);
        final double coming = Math.min(speed, plan.speed(own.along() + speed * lag));
        final double grip = ridden.bike().grip() * pull * (speed > plan.speed(own.along()) * OVER ? 0.8 : 1);
        final double sideways = coming * coming * ahead.bend() + corrected(ridden, lie, quick);
        final double wanted = Math.atan(Math.clamp(sideways, -grip, grip) / pull);
        final double bank = Math.atan(lie.tilt());
        final double most = ridden.bike().most(speed, pull);
        final double reach = wanted >= 0 ? most + bank : most - bank;
        final double steer = reach > 1e-6 ? Math.clamp(wanted / reach, -1, 1) : 0;
        final double gather = (plan.speed(own.along() + Math.max(NEAREST, speed * SOON)) - speed) / SETTLES
                + pull * Math.sin(Math.atan(lie.climb()));
        final double throttle = Math.clamp((gather + pulls.lost(speed)) / pulls.most(speed), 0, 1);
        final double brake = Math.clamp(-gather / ridden.bike().stops(), 0, 1);
        return new Told(gather > 0 ? throttle : 0, gather > 0 ? 0 : brake, steer);
    }

    /** How much more or less to the right it should be pulled, by where it will be against its line. */
    private double corrected(final Balanced ridden, final Lie lie, final double quick) {
        final double speed = ridden.speed();
        final Leant own = ridden.own();
        final double off = own.aside();
        final double drifting = speed * Math.sin(own.off());
        final double settles = 0.3 * quick;
        final double soon = 1 / quick;
        final double now = pull * Math.tan(own.lean()) - speed * speed * lie.bend();
        final double will = off + drifting * soon + 0.5 * now * soon * soon;
        final double willDrift = drifting + now * soon;
        return Math.clamp(-settles * settles * will - 1.7 * settles * willDrift, -MOST * pull, MOST * pull);
    }
}
