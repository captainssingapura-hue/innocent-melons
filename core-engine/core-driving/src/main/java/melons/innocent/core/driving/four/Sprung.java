package melons.innocent.core.driving.four;

/**
 * How a car's body rolls and pitches on its springs for a tick: as a damped spring each, its stiffness and how heavy
 * it is to turn worked out from the car's figures; rolled out of a turn by its tyres' pull across at its middle's
 * height, and to the low side of a road that falls across; pitched nose up as its tyres push it along, squatting as it
 * gathers speed and climbs, and nose down as they hold it back, diving as it brakes and goes down. It goes by the road
 * under it, so it rolls and pitches from that.
 *
 * @param car the car
 */
record Sprung(Car car) {

    /**
     * Its body a tick of {@code seconds} on from {@code own}, its tyres pushing it along with {@code ahead} and
     * across to the right with {@code across}, in newtons.
     */
    Swing swung(final Held own, final double ahead, final double across, final double seconds) {
        // pulled to the right, its body rolls to the left, out of the turn
        final double rolling = own.rolling() + (-across * car.high() - car.roll() * own.roll() - damping(car.roll(),
                car.rollingMass()) * own.rolling()) / car.rollingMass() * seconds;
        final double pitching = own.pitching() + (ahead * car.high() - car.pitch() * own.pitch() - damping(car.pitch(),
                car.pitchingMass()) * own.pitching()) / car.pitchingMass() * seconds;
        return new Swing(own.roll() + rolling * seconds, rolling, own.pitch() + pitching * seconds, pitching);
    }

    /** How hard a spring of {@code stiff}ness turning so {@code heavy} a body is damped, as much as it is asked. */
    private double damping(final double stiff, final double heavy) {
        return 2 * car.damped() * Math.sqrt(stiff * heavy);
    }

    /**
     * A car's body on its springs a tick on.
     *
     * @param roll     how far it rolls, to the right as it is more
     * @param rolling  how fast
     * @param pitch    how far it pitches, nose up as it is more
     * @param pitching how fast
     */
    record Swing(double roll, double rolling, double pitch, double pitching) {
    }
}
