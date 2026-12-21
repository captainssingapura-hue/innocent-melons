package melons.innocent.core.driving.balance;

import melons.innocent.core.driving.Told;

/**
 * How a motorcycle leans for a tick: as far as is asked, a share of the most it may lean, the most being the least of
 * how far it may lean before something touches down, how far its grip allows, and how far its steering's lock allows
 * slowly; what is asked never changing faster than a rate; and its lean following that as a spring that never
 * overshoots, the more slowly the faster it goes and under braking, never faster than a rate. How far it may lean is
 * from the road under it, which may fall across; how far it leans is from upright, as the earth has it, so a road
 * banked into a bend asks less of it and the steering let go holds it upright.
 *
 * @param bike the motorcycle
 * @param pull how hard the world pulls, in metres a second each second
 */
record Leaning(Bike bike, double pull) {

    /**
     * How far it leans and how fast, and what is asked, a tick of {@code seconds} on from {@code own}, going
     * {@code speed} on a road banked {@code bank}, told {@code told}.
     */
    Lean leant(final Leant own, final double bank, final double speed, final Told told, final double seconds) {
        final double clearance = bike.leans();
        final double grip = Math.atan(bike.grip());
        final double lock = Math.atan(speed * bike.locked(speed) / pull);
        final double most = bike.most(speed, pull);
        final Limit by = most == lock ? Limit.LOCK : most == grip ? Limit.GRIP : Limit.CLEARANCE;
        final double steer = told.steer();
        final double asked = steer >= 0 ? steer * (most + bank) : steer * (most - bank);
        final double slew = bike.slewed() * seconds;
        final double aimed = own.aimed() + Math.clamp(asked - own.aimed(), -slew, slew);
        final double quick = bike.quickness(speed, Math.max(told.brake(), told.handbrake()));
        final double accel = quick * quick * (aimed - own.lean()) - 2 * bike.damped() * quick * own.leaning();
        final double rate = Math.clamp(own.leaning() + accel * seconds, -bike.fastest(), bike.fastest());
        return new Lean(own.lean() + rate * seconds, rate, aimed, accel, most, by);
    }

    /**
     * A motorcycle's lean a tick on.
     *
     * @param lean   how far it leans from upright
     * @param rate   how fast that changes
     * @param aimed  what its rider's asking has come to
     * @param accel  how fast its leaning gathers: what turns it the wrong way to lean
     * @param most   how far it may lean from the road
     * @param by     which of the three sets that
     */
    record Lean(double lean, double rate, double aimed, double accel, double most, Limit by) {
    }
}
