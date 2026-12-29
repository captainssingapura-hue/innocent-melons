package melons.innocent.vehicles.driven;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.powertrain.running.EngineNow;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;

import java.util.Optional;

/**
 * An engine with a propeller on it, at a moment: the propeller holds it back by the square of how fast it turns, as a
 * water brake does, and pushes by that too, the less the faster it already goes.
 *
 * @param motor  the engine
 * @param pushes how hard it pushes standing, flat out, in newtons
 * @param stood  how the engine is
 */
public record Pushing(Motor motor, double pushes, Stood stood) implements Drivetrain {

    /** How fast it goes when its propeller, turning flat out, only screws itself through the air. */
    private static final double SCREWS = 70;
    /** How hard it holds back at the most, turning too slowly for how fast it goes, as a share of its push. */
    private static final double HOLDS = 0.05;

    /** Standing, its engine idling. */
    public Pushing(final Motor motor, final double pushes) {
        this(motor, pushes, new Stood(new EngineNow(motor.idle(), true, 0, 0, 0, 0), 0, 0, 0, 0));
    }

    @Override
    public Given turned(final Rims rims, final double drive, final double seconds) {
        final Stood next = new EngineStand(motor, Optional.empty()).stepped(stood, new StandAsked(true, Math.max(0,
                drive), 0, new StandLoad(StandLoad.Way.WATER, motor.pulling().pull(motor.limit()))), seconds);
        final double turns = next.engine().revs() / motor.limit();
        final double gives = turns * turns - turns * rims.speed() / SCREWS;
        return new Given(new Pushing(motor, pushes, next), pushes * Math.max(-HOLDS, gives));
    }

    @Override
    public double rpm() {
        return stood.engine().revs();
    }

    /** It has none to change. */
    @Override
    public String gear() {
        return "-";
    }
}
