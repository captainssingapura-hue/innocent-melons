package melons.innocent.demos.roads.ride;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import melons.innocent.core.flying.Asked;
import melons.innocent.core.onboard.Moved;

/**
 * A game controller made into how an aircraft is to go, one of two ways. As a drone's: the left stick up and down and
 * round, the right one ahead, back and aside, and the cross looks round. As a game's: the triggers up and down, the
 * bumpers round, the left stick ahead, back and aside, and the right one looks round. A stick moved a little does much
 * less than half of what it does half way, so that small things can be asked.
 *
 * @param step what holds it
 */
record AirSticks(Step step) {

    /** What a step holds where it is a game's way. */
    static final String GAME = "PAD-AS-A-GAME";
    /** How much of what a stick does goes with how far it is moved, the rest with that cubed. */
    private static final double EVEN = 0.4;
    /** How fast it looks up and down, in degrees a second; and from how far a stick is moved it looks round. */
    private static final double TILTS = 60;
    private static final double LOOKS = 0.3;

    private boolean game() {
        return step.held().contains(GAME);
    }

    /** What it asks. */
    Asked asked() {
        final Sticks sticks = step.sticks();
        return game() ? new Asked(soft(sticks.leftUp()), soft(sticks.leftAcross()), soft(sticks.rightTrigger())
                - soft(sticks.leftTrigger()), held("PAD-RIGHT_BUMPER") - held("PAD-LEFT_BUMPER")) : new Asked(soft(
                        sticks.rightUp()), soft(sticks.rightAcross()), soft(sticks.leftUp()), soft(sticks
                                .leftAcross()));
    }

    /**
     * What it does in an aeroplane: the same sticks pitch and roll it, pulled back for its nose to come up; what goes
     * up
     * and down is its power, and what turns it its pedals.
     */
    Moved moved() {
        final Asked asked = asked();
        return new Moved(-asked.ahead(), asked.aside(), asked.turns(), asked.climbs());
    }

    private double soft(final double moved) {
        return moved * (EVEN + (1 - EVEN) * moved * moved);
    }

    private int held(final String button) {
        return step.held().contains(button) ? 1 : 0;
    }

    /** What is left of its step to look round with, {@code seconds} long: as the arrows do, and the mouse. */
    Step looks(final double seconds) {
        final double across = game() ? step.sticks().rightAcross() : held("PAD-RIGHT") - held("PAD-LEFT");
        final double up = game() ? step.sticks().rightUp() : held("PAD-UP") - held("PAD-DOWN");
        final Set<String> held = new HashSet<>(step.held());
        held.removeAll(List.of("UP", "DOWN", "LEFT", "RIGHT"));
        if (Math.abs(across) > LOOKS) {
            held.add(across > 0 ? "RIGHT" : "LEFT");
        }
        return new Step(held, step.pressed(), step.turn(), step.tilt() + up * TILTS * seconds, step.flies(), 0, step
                .scrolled(), step.behind());
    }
}
