package melons.innocent.powertrain.mocks;

import melons.innocent.sound.voices.Cylinder;
import melons.innocent.sound.voices.EngineFacts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The engines and gears that stand in for those not made yet. */
class UsualUnitTest {

    @ParameterizedTest
    @EnumSource
    void itsClutchHoldsMoreThanItsEnginePulls(final UsualUnit usual) {
        final MockUnit unit = usual.unit();
        final double most = unit.engine().motor().pulling().most();
        assertTrue(switch (unit.gears().gears()) {
            case melons.innocent.powertrain.gearing.Gears.OneClutch one -> one.clutch().grips();
            case melons.innocent.powertrain.gearing.Gears.TwoClutches two -> two.clutch().grips();
            case melons.innocent.powertrain.gearing.Gears.Automatic oil -> oil.converter().grip();
        } > 1.2 * most);
    }

    /** It works harder than nothing at its idle, so it gets away. */
    @ParameterizedTest
    @EnumSource
    void itPullsMoreAtItsIdleThanItTakesToTurnOver(final UsualUnit usual) {
        final var motor = usual.unit().engine().motor();
        assertTrue(motor.made(1, motor.idle()) > 0 && motor.made(0, motor.limit()) < 0);
    }

    @ParameterizedTest
    @EnumSource
    void itIsHeardIdlingWhereItIdles(final UsualUnit usual) {
        final MotorSheet engine = usual.unit().engine();
        assertEquals(engine.idle(), engine.runs().spec().idle());
        assertEquals(engine.cylinders(), engine.runs().spec().cylinders().size());
        assertEquals(engine.blown(), engine.runs().boost(new EngineFacts(engine.idle(), 1, 1)).isPresent());
    }

    @Test
    void aVOfTwoFiresUnevenlyAndAFlatOneEvenly() {
        assertEquals(List.of(0.0, 270.0), fires(UsualUnit.MOTORCYCLE));
        assertEquals(List.of(0.0, 360.0), fires(UsualUnit.SIDECAR_OUTFIT));
        assertEquals(List.of(0.0, 180.0, 360.0, 540.0), fires(UsualUnit.MICRO_VAN));
    }

    private List<Double> fires(final UsualUnit usual) {
        return usual.unit().engine().runs().spec().cylinders().stream().map(Cylinder::fires).toList();
    }
}
