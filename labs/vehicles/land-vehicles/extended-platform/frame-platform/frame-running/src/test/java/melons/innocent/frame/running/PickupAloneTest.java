package melons.innocent.frame.running;

import melons.innocent.frame.driveline.PickupEngine;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Each pickup's engine by itself is the one the pickup goes by. */
class PickupAloneTest {

    private static final double STEP = 1.0 / 120;

    @ParameterizedTest
    @EnumSource(PickupEngine.class)
    void itIsTheOneThePickupGoesBy(final PickupEngine which) {
        final EngineAlone<?> engine = new PickupAlone(which).alone();
        assertEquals(new PickupAlone(which).unit().powertrain().motor(), engine.motor());
        assertEquals(new PickupVoice(which).spec(), engine.spec());
        assertTrue(engine.turned(100, 0).parts().size() > 3 * which.figures().cylinders());
    }

    @ParameterizedTest
    @EnumSource(PickupEngine.class)
    void onTheStandItIsAsStrongAsItsMakerSays(final PickupEngine which) {
        final EngineAlone<?> engine = new PickupAlone(which).alone();
        final double revs = switch (which) {
            case V6 -> 5_000;
            case V8 -> 5_990;
            case TRUCK_V8 -> 5_500;
        };
        final EngineStand stand = new EngineStand(engine.motor(), engine.brake());
        Stood now = new Stood();
        for (int k = 0; k < 6 / STEP; k++) {
            now = stand.stepped(now, new StandAsked(true, 1, 0, new StandLoad(StandLoad.Way.HELD, revs)), STEP);
        }
        final double horses = which == PickupEngine.V6 ? 325 : which == PickupEngine.V8 ? 400 : 430;
        assertEquals(horses, now.kilowatts() / 0.7457, 2);
    }
}
