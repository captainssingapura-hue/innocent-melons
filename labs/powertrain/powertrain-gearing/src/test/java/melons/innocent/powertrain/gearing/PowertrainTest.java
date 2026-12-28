package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Starter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine and a gearbox as one: put together only where they fit, and turning a load ahead or back. */
class PowertrainTest {

    private static final double STEP = 1.0 / 120;
    private static final Cart CART = new Cart(1_500, 0.1, 0.4, 200, 9_000, 15_000, 0.9, 0, 0);
    private final Motor motor = new Motor("one", new Pulling(List.of(new Pulling.At(700, 200), new Pulling.At(1_700,
            400), new Pulling.At(5_000, 400), new Pulling.At(6_000, 330))), 700, 6_000, 20, 0.006, 0.2,
            new Starter(380, 200, 15));

    @Test
    void onlyWhatFits() {
        final Powertrain light = new Powertrain(motor, Optional.empty(), Gearboxes.EIGHT_SPEED);
        assertEquals(List.of(Gearboxes.DUAL_CLUTCH, Gearboxes.EIGHT_SPEED, Gearboxes.TEN_SPEED, Gearboxes.MANUAL),
                light.fitting());
        assertEquals(Gearboxes.MANUAL, light.with(Gearboxes.MANUAL).box());
        assertThrows(IllegalArgumentException.class, () -> light.with(Gearboxes.TRUCK_TWELVE_SPEED));
    }

    /** Back is one gear and no more, and turns the engine as that has it. */
    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = {"HEAVY_TEN_SPEED", "TRUCK_TWELVE_SPEED"})
    void backInItsOneGear(final Gearboxes box) {
        final Powertrain powertrain = new Powertrain(motor, Optional.empty(), box);
        Hauled now = new Hauled();
        for (int k = 0; k < 15 / STEP; k++) {
            now = k < 3 / STEP ? powertrain.back(CART.with(1, 0)).stepped(now, new HaulAsked(true, 0, 0), STEP)
                    : powertrain.back(CART).stepped(now, new HaulAsked(true, 0.5, 0), STEP);
            assertEquals(1, now.box().next());
        }
        assertTrue(now.box().locked() && now.kmh() > 20, now + "");
        assertEquals(CART.turned(now.speed(), box.back()), now.stood().engine().revs(), 1e-6);
        assertTrue(box.back() > box.gears().ladder().ratio(2), "slow");
    }

    /** Near as fast as the load may go, the engine is given less, and it goes no faster. */
    @Test
    void noFasterThanTheLoadLets() {
        final Load limited = new Limited(CART);
        final Powertrain powertrain = new Powertrain(motor, Optional.empty(), Gearboxes.EIGHT_SPEED);
        Hauled now = new Hauled();
        for (int k = 0; k < 40 / STEP; k++) {
            now = powertrain.ahead(limited).stepped(now, new HaulAsked(true, k < 2 / STEP ? 0 : 1, 0), STEP);
        }
        assertEquals(20, now.speed(), 1);
    }

    /** One let go no faster than twenty metres a second. */
    private record Limited(Cart cart) implements Load {

        @Override
        public double heavy() {
            return cart.heavy();
        }

        @Override
        public double by(final double ratio) {
            return cart.by(ratio);
        }

        @Override
        public double turned(final double speed, final double ratio) {
            return cart.turned(speed, ratio);
        }

        @Override
        public double pushes(final double pull, final double ratio) {
            return cart.pushes(pull, ratio);
        }

        @Override
        public double gripped(final double pushes) {
            return cart.gripped(pushes);
        }

        @Override
        public double against(final double speed) {
            return cart.against(speed);
        }

        @Override
        public double moved(final double speed, final double pushes, final double moves, final double seconds) {
            return cart.moved(speed, pushes, moves, seconds);
        }

        @Override
        public double lets(final double speed) {
            return Math.clamp(20 - speed, 0, 1);
        }
    }
}
