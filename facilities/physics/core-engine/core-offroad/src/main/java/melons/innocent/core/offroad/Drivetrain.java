package melons.innocent.core.offroad;

/**
 * What turns a vehicle's driven wheels: an engine and its gears, whichever they are, as a value stepped along with the
 * wheels. The off-road engine knows nothing of it but this. A vehicle that has none said is driven by the power its
 * sheet says, as plainly as that can be done.
 */
public interface Drivetrain {

    /**
     * The driven wheels as it feels them, all as one: as what goes by under their rims, in metres, newtons and
     * kilograms.
     *
     * @param speed   how fast their rims go; less than nought, backward
     * @param heavy   how heavy they are to get turning
     * @param held    how hard what they stand on holds them back; less than nought, turns them on
     * @param slows   what holds back whichever way they turn: their brakes, and rolling
     * @param mass    how heavy the vehicle is
     * @param against how hard it is to keep the vehicle going ahead as fast as it goes: the air, rolling and the hill
     */
    record Rims(double speed, double heavy, double held, double slows, double mass, double against) {
    }

    /**
     * What it gives for a step.
     *
     * @param next   it, the step on
     * @param pushes how hard it turns the wheels, all told, at their rims: ahead as it is more, and less than nought
     *               back
     */
    record Given(Drivetrain next, double pushes) {
    }

    /** {@code seconds} on, its throttle open {@code drive}: nought to one, or in reverse, less than nought. */
    Given turned(Rims rims, double drive, double seconds);

    /** How fast its engine turns, in turns a minute. */
    double rpm();

    /** The gear it is in, as its driver reads it. */
    String gear();
}
