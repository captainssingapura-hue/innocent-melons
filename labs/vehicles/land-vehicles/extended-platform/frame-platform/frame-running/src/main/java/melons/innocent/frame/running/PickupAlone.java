package melons.innocent.frame.running;

import melons.innocent.extended.alone.EngineAlone;
import melons.innocent.extended.alone.EngineRuns;
import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.glm.alone.PetrolAlone;
import melons.innocent.glm.alone.PetrolRuns;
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

    /** With its parts. */
    public EngineAlone<PistonState> alone() {
        return new PetrolAlone<>(engine.figures(), runs());
    }
}
