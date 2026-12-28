package melons.innocent.powertrain.petrol.running;

import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

import java.util.List;

/**
 * How hard each of the range's engines pulls in a car, after the engine it is after as its maker gives that:
 *
 * <ul>
 *   <li>the four, 370 newton metres from 1,600 to 4,300 turns a minute, and 180 kilowatts at 5,000;</li>
 *   <li>the five, 480 from 1,700 to 5,850, and 294 kilowatts from there to 7,000;</li>
 *   <li>the V6, 500 from 1,370 to 4,500, and 250 kilowatts from 5,000 to 6,400;</li>
 *   <li>the V8, 650 from 1,700 to 5,500, and 382 kilowatts at 5,800;</li>
 *   <li>the flat four, 380 from 1,950 to 4,500, 220 kilowatts at 6,500, and turning to 7,500;</li>
 *   <li>the flat six, 450 from 1,950 to 5,000, and 283 kilowatts at 6,500.</li>
 * </ul>
 *
 * <p>Claude's estimates, all the rest: the V6's breathing freely, 330 newton metres at its best; all of
 * the V12's, which is after none, breathing freely, some 100 newton metres to the litre at its best; how hard the
 * others pull under and over those; how fast they idle; but for the flat four, where they are limited; and how heavy
 * what turns in them is.
 */
record RangePulls() {

    Motor four() {
        return motor(new EngineRange().l4(), 720, 6_500, 0.15, new double[][] {{700, 140}, {1_000, 210}, {1_600, 370},
            {4_300, 370}, {5_000, 344}, {6_000, 286}, {6_500, 245}});
    }

    Motor flatFour() {
        return motor(new EngineRange().b4(), 750, 7_500, 0.13, new double[][] {{700, 140}, {1_200, 220}, {1_950, 380},
            {4_500, 380}, {5_500, 358}, {6_500, 323}, {7_500, 250}});
    }

    Motor five() {
        return motor(new EngineRange().l5(), 780, 7_000, 0.18, new double[][] {{700, 170}, {1_000, 260}, {1_700, 480},
            {5_850, 480}, {7_000, 401}});
    }

    /** Idling and limited as its voice has it ({@link V6Voice}). */
    Motor six() {
        return motor(new EngineRange().v6(), 800, 6_500, 0.22, new double[][] {{700, 220}, {1_000, 350}, {1_370, 500},
            {4_500, 500}, {5_000, 477}, {6_400, 373}, {6_500, 350}});
    }

    /** The same breathing freely. */
    Motor freeSix() {
        return motor(new EngineRange().v6(), 800, 6_500, 0.2, new double[][] {{700, 210}, {1_500, 254}, {2_500, 295},
            {3_500, 321}, {4_500, 330}, {5_500, 312}, {6_500, 280}});
    }

    Motor flatSix() {
        return motor(new EngineRange().b6(), 750, 7_500, 0.17, new double[][] {{700, 200}, {1_200, 300}, {1_950, 450},
            {5_000, 450}, {6_500, 416}, {7_500, 330}});
    }

    Motor eight() {
        return motor(new EngineRange().v8(), 600, 6_800, 0.28, new double[][] {{600, 280}, {1_000, 420}, {1_700, 650},
            {5_500, 650}, {5_800, 629}, {6_500, 540}, {6_800, 480}});
    }

    Motor twelve() {
        return motor(new EngineRange().v12(), 650, 6_800, 0.36, new double[][] {{600, 400}, {1_500, 480}, {3_000, 560},
            {4_500, 605}, {5_500, 590}, {6_200, 555}, {6_800, 490}});
    }

    private Motor motor(final EngineFigures figures, final double idle, final double limit, final double heavy,
                        final double[][] pulls) {
        final Pulling pulling = new Pulling(List.of(pulls).stream().map(p -> new Pulling.At(p[0], p[1])).toList());
        return new SizedMotor(figures, pulling, idle, limit, heavy).motor();
    }
}
