package melons.innocent.frame.running;

import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.powertrain.gearing.Gearboxes;
import melons.innocent.powertrain.petrol.running.PetrolAlone;
import melons.innocent.powertrain.petrol.running.PetrolRuns;
import melons.innocent.sound.voices.PistonState;

/**
 * A pickup's engine by itself: pulling as {@link PickupMotor} has it and heard as {@link PickupVoice} does, through the
 * exhaust it has in the pickup. What the pickup goes by and what a bench tries are this one.
 *
 * @param engine which engine
 */
public record PickupAlone(PickupEngine engine) {

    /** How it runs, all a pickup needs of it to go and be heard. */
    public EngineRuns<PistonState> runs() {
        return new PetrolRuns("The pickup's " + engine.title(), new PickupMotor(engine).motor(),
                new PickupVoice(engine).spec());
    }

    /** What the pickup comes with to drive it: this engine, and the gearbox of ten gears that is made for it. */
    public PowerUnit<PistonState> unit() {
        return new PowerUnit<>(runs(), engine.size() == FrameSize.HEAVY ? Gearboxes.HEAVY_TEN_SPEED
                : Gearboxes.TEN_SPEED);
    }

    /** With its parts. */
    public EngineAlone<PistonState> alone() {
        return new PetrolAlone<>(engine.figures(), runs());
    }
}
