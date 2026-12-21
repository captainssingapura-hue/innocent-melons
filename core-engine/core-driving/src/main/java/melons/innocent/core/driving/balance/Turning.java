package melons.innocent.core.driving.balance;

/**
 * How fast a motorcycle turns for a tick, from its lean: as fast as balances the earth's pull against the bend's at
 * that lean, less a part for how its lean is gathering, which is what turns it the wrong way for a moment as it leans
 * in; no faster than its steering's lock allows. Slowly, where balance means nothing, it is steered as a thing on two
 * wheels a wheelbase apart, the one going over into the other between two speeds.
 *
 * @param bike the motorcycle
 * @param pull how hard the world pulls, in metres a second each second
 */
record Turning(Bike bike, double pull) {

    /** Under this speed it is taken as going this fast, in metres a second, so a balance is never over nothing. */
    private static final double SLOWEST = 0.5;

    /** How fast it turns leaning as {@code lean} has it, going {@code speed}, its steering put {@code steer} over. */
    Turn turned(final Leaning.Lean lean, final double speed, final double steer) {
        final double most = bike.locked(speed);
        final double going = Math.max(speed, SLOWEST);
        final double balances = pull * Math.tan(lean.lean()) / going;
        final double against = -bike.high() * lean.accel() / (Math.cos(lean.lean()) * going);
        final double balanced = Math.clamp(balances + against, -most, most);
        final double blend = Math.clamp((speed - bike.balanced()) / (bike.steered() - bike.balanced()), 0, 1);
        return new Turn(blend * balanced + (1 - blend) * steer * most, balances, against, blend);
    }

    /**
     * How fast a motorcycle turns, and why.
     *
     * @param yaw      how fast it turns, to the right as it is more
     * @param balances how fast its lean alone would turn it
     * @param against  how much its leaning in takes from that: the wrong way, as it leans in
     * @param blend    how far it is balanced and not steered, nought to one
     */
    record Turn(double yaw, double balances, double against, double blend) {
    }
}
