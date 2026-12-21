package melons.innocent.core.driving.balance;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.Pulled;
import melons.innocent.core.driving.Told;

/**
 * How fast a motorcycle goes a tick on: pulled by its drivetrain and held back by its brakes, the two together no
 * more than its tyres' grip leaves over from holding it in the bend, the bend and the pull along sharing one circle of
 * grip; and the world pulling it back as the road climbs. On a road that falls across into the bend the tyres are
 * asked less sideways and pressed down more.
 *
 * @param bike the motorcycle
 * @param pull how hard the world pulls, in metres a second each second
 */
record Speeding(Bike bike, double pull) {

    /** How much of the brakes the handbrake is, on a motorcycle: the back brake alone. */
    private static final double HAND = 0.5;

    /** How fast it goes a tick of {@code seconds} on from {@code speed}, turning {@code yaw} on {@code lie}. */
    Sped sped(final double speed, final double yaw, final Lie lie, final Drive drive, final Told told,
              final double seconds) {
        final double bank = Math.atan(lie.tilt());
        final double climb = Math.atan(lie.climb());
        final double bending = speed * yaw;
        final double sideways = bending * Math.cos(bank) - pull * Math.sin(bank);
        final double pressed = (bending * Math.sin(bank) + pull * Math.cos(bank)) * Math.cos(climb);
        final double held = bike.grip() * Math.max(0, pressed);
        final double left = Math.sqrt(Math.max(0, held * held - sideways * sideways));
        final Pulled pulled = drive.pulled(speed, told, seconds);
        final double braking = Math.max(told.brake(), HAND * told.handbrake()) * bike.stops();
        final double along = Math.clamp(pulled.pull() - (speed > 0 ? braking : 0), -left, left)
                - pull * Math.sin(climb);
        return new Sped(Math.max(0, speed + along * seconds), along, left, pulled);
    }

    /**
     * How fast a motorcycle goes a tick on, and why.
     *
     * @param speed  how fast it goes
     * @param along  how fast it gathered speed
     * @param left   how much grip was left over along from the bend
     * @param pulled what its drivetrain gave
     */
    record Sped(double speed, double along, double left, Pulled pulled) {
    }
}
