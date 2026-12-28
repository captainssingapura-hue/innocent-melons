package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.sound.voices.PistonState;

/** The range's V6 breathing freely, with no turbocharger: how hard it pulls, and as {@link V6Voice} has it heard. */
public record FreeSix() {

    /** How it runs. */
    public EngineRuns<PistonState> runs() {
        return new PetrolRuns("The V6, breathing freely", new RangePulls().freeSix(), new V6Voice().spec());
    }
}
