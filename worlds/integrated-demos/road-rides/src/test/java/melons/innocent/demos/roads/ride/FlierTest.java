package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import java.util.List;
import java.util.Set;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.GroundSpeed;
import melons.innocent.core.flying.KeepsGoing;
import melons.innocent.core.flying.LeansSo;
import org.junit.jupiter.api.Test;

class FlierTest {

    private final Controls controls = new Controls(new Garage(new Aircraft()));
    /** It minds nothing of how it flies. */
    private final Flight flying = null;

    private Step step(final Set<String> held, final Sticks sticks) {
        return new Step(held, List.of(), 0, 0, false, 0, 0, false, sticks);
    }

    private Flier after(final Flier before, final Set<String> held, final Sticks sticks) {
        return before.stepped(controls.with(step(held, sticks)), flying, new LooksDown(), 0.1);
    }

    private void chosen(final String dial, final int option) {
        controls.panel().dials().stream().filter(one -> one.name().equals(dial)).findFirst().orElseThrow().set(option);
    }

    @Test
    void whoeverTouchedItLastFliesItAndIsHelpedAsSuitsThem() {
        final Sticks ahead = new Sticks(0, 0, 0, 1, 0, 0);
        final Flier pad = after(new Flier(), Set.of(), ahead);
        assertTrue(pad.pad() && pad.asked().ahead() == 1 && pad.helped().ground() instanceof KeepsGoing);
        final Flier let = after(pad, Set.of(), new Sticks());
        assertTrue(let.pad() && let.asked().equals(new Asked()));
        final Flier keys = after(let, Set.of("W"), ahead);
        assertFalse(keys.pad());
        assertTrue(keys.asked().climbs() > 0 && keys.asked().ahead() == 0);
        assertTrue(after(keys, Set.of(), new Sticks()).helped().ground() instanceof GroundSpeed);
    }

    @Test
    void howMuchIsDoneForThemIsChosenInTheConsoleWhoeverFliesIt() {
        chosen("Flown, over the ground", 3);
        assertTrue(after(new Flier(), Set.of("W"), new Sticks()).helped().ground() instanceof LeansSo);
        assertTrue(after(new Flier(), Set.of(), new Sticks(0, 1, 0, 0, 0, 0)).helped().ground() instanceof LeansSo);
    }

    @Test
    void aStickMovedALittleAsksLessThanItsShare() {
        final Asked asked = after(new Flier(), Set.of(), new Sticks(-0.5, 0.2, 1, -1, 0, 0)).asked();
        assertTrue(asked.climbs() > 0 && asked.climbs() < 0.12 && asked.turns() < -0.15 && asked.turns() > -0.4);
        assertEquals(List.of(-1.0, 1.0), List.of(asked.ahead(), asked.aside()));
    }

    @Test
    void asAGamesTheTriggersLiftItAndTheRightStickLooksRound() {
        chosen("A controller's sticks", 1);
        final Step step = controls.with(step(Set.of("PAD-LEFT_BUMPER"), new Sticks(0, 1, 0.9, 0.5, 0, 1)));
        assertEquals(new Asked(1, 0, 1, -1), new AirSticks(step).asked());
        final Step looks = new AirSticks(step).looks(0.1);
        assertTrue(looks.held().contains("RIGHT") && looks.tilt() > 0);
    }

    @Test
    void itsButtonsPressTheKeysTheyStandFor() {
        final Step pressed = new Step(Set.of(), List.of("PAD-Y", "PAD-X", "PAD-A"), 0, 0, false, 0, 0, false);
        assertEquals(List.of("V", "R", "PAD-A"), controls.with(pressed).pressed());
    }
}
