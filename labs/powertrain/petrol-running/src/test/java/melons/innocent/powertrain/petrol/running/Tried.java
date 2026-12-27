package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;

/** Every engine of the range: those a car has, and the twin, through pipes as long as a motorcycle's. */
enum Tried {
    TWIN,
    FOUR,
    FLAT_FOUR,
    FIVE,
    SIX,
    FLAT_SIX,
    EIGHT,
    TWELVE;

    EngineFigures figures() {
        return this == TWIN ? new EngineRange().v2() : car().figures();
    }

    EngineRuns<?> runs() {
        return this == TWIN ? twin().runs() : car().runs();
    }

    EngineAlone<?> alone() {
        return this == TWIN ? twin().alone() : car().alone();
    }

    private RangeAlone car() {
        return RangeAlone.valueOf(name());
    }

    private TwinRuns twin() {
        return new TwinRuns("The twin", new TwinPipes(98.28, 54.98, 6.63, 54.32, 12, 2.2, 0.004266, 32));
    }
}
