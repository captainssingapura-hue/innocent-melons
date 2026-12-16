package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.interaction.Offer;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.AtHand;
import melons.innocent.core.working.Working;
import melons.innocent.testkit.Stepping;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * The figure's hands on the bench, and all that goes on of itself there: kept in step with the walk, a tick to a step.
 * T does what is first offered of whatever is at hand, by the operation model; then everything that can be worked is a
 * tick on, waiting for the figure where it would come into it. Nothing is said here of what is worked.
 */
public final class AtWork {

    private static final double TICK = 1.0 / 120;
    /** How high the hands are, of how high the eyes are. */
    private static final double HANDS = 0.65;

    private final Consumer<Scene> told;
    private final InScene setting;
    private final Engines engines;
    private final Working working = new Working(new Handled().bindings());
    private Optional<Hands> hands = Optional.empty();

    /** The hands of whatever figure {@code engines} move about {@code setting}, at work on what {@code stand} has. */
    public AtWork(final Stand stand, final InScene setting, final Engines engines) {
        this(setting, engines, stand::worked);
    }

    /** At work on the scene that {@code setting} is, {@code told} being told of each that comes of it. */
    public AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told) {
        this.setting = setting;
        this.engines = engines;
        this.told = told;
    }

    /** {@code roamer} with these in step with it. */
    public Roamer told(final Roamer roamer) {
        return new Stepping(roamer, this::stepped, List.of("  T: what is written low in the picture, where anything is"
                + " at hand: a door opened and shut"), this::hints);
    }

    private void stepped(final Step step, final Roaming going) {
        final Spot feet = going.motion().map(Motion::at).orElseThrow();
        final double eyes = going.head(1).y() - feet.up();
        hands = Optional.of(new Hands(feet.plus(new Spot(0, eyes * HANDS, 0)), going.yaw(1)));
        if (step.pressed().contains("T")) {
            atHand().ifPresent(hand -> setting.become(working.worked(setting.scene(), hand.path(),
                    hand.offered().getFirst().action())));
        }
        setting.become(working.ticked(setting.scene(), engines.bodies().orElseGet(
                () -> List.of(setting.figure(feet))), TICK));
        told.accept(setting.scene());
    }

    /** What is at hand now: looked for when it is asked, and not at every step. */
    private Optional<AtHand> atHand() {
        return hands.flatMap(reaching -> working.atHand(setting.scene(), reaching));
    }

    /** What is at hand, and what T does with it. */
    private List<String> hints() {
        return atHand().map(hand -> List.of(hand.path().parts().isEmpty() ? hand.path().thing()
                : hand.path().parts().getLast(), "[T] " + hand.offered().stream().findFirst().map(Offer::label)
                .orElse(""))).orElse(List.of());
    }
}
