package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.flying.AlongItsPath;
import melons.innocent.core.flying.ClimbSpeed;
import melons.innocent.core.flying.GroundSpeed;
import melons.innocent.core.flying.Helped;
import melons.innocent.core.flying.KeepsGoing;
import melons.innocent.core.flying.LeansSo;
import melons.innocent.core.flying.LiftsSo;
import melons.innocent.core.flying.OverGround;
import melons.innocent.core.flying.RoundAbout;
import melons.innocent.core.flying.TurnSpeed;
import melons.innocent.core.flying.UpAndDown;

/**
 * How much is done for whoever flies an aircraft, as it is chosen in the console: over the ground, up and down and
 * turning about, each by its number among what there is to choose. Nought, it is as suits what
 * it is flown by: as much as can be for the keys, and less for a controller.
 *
 * @param ground over the ground
 * @param up     up and down
 * @param round  turning about
 */
record Help(int ground, int up, int round) {

    /** What a step holds for each that is chosen, its number after it. */
    private static final String GROUND = "HELP-GROUND-";
    private static final String UP = "HELP-UP-";
    private static final String ROUND = "HELP-ROUND-";

    /** As {@code step} holds it. */
    Help(final Step step) {
        this(new Chosen(step).of(GROUND), new Chosen(step).of(UP), new Chosen(step).of(ROUND));
    }

    /** What {@code step} holds of what is chosen. */
    private record Chosen(Step step) {

        int of(final String what) {
            return step.held().stream().filter(key -> key.startsWith(what)).mapToInt(key -> Integer.parseInt(key
                    .substring(what.length()))).findFirst().orElse(0);
        }
    }

    /** What there is to choose over the ground, by number. */
    List<String> grounds() {
        return List.of("As suits what flies it", "Let go it stops", "Let go it keeps going", "It leans, no more");
    }

    List<String> ups() {
        return List.of("As suits what flies it", "Let go it keeps its height", "It is lifted, no more");
    }

    List<String> rounds() {
        return List.of("As suits what flies it", "Let go it keeps pointing so", "Fast, it points the way it goes");
    }

    /** What a step holds for these; nothing for what is left as suits. */
    List<String> held() {
        final List<String> held = new ArrayList<>();
        if (ground > 0) {
            held.add(GROUND + ground);
        }
        if (up > 0) {
            held.add(UP + up);
        }
        if (round > 0) {
            held.add(ROUND + round);
        }
        return held;
    }

    /** What it comes to for whoever flies by a controller, where {@code pad}, or by the keys. */
    Helped helped(final boolean pad) {
        final OverGround over = switch (ground == 0 ? pad ? 2 : 1 : ground) {
            case 1 -> new GroundSpeed();
            case 2 -> new KeepsGoing();
            default -> new LeansSo();
        };
        final UpAndDown rises = up == 2 ? new LiftsSo() : new ClimbSpeed();
        final RoundAbout turns = (round == 0 ? pad ? 2 : 1 : round) == 1 ? new TurnSpeed() : new AlongItsPath();
        return new Helped(over, rises, turns);
    }
}
