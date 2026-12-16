package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.interaction.Offer;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Solidly;
import melons.innocent.core.moving.Body;
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.moving.Riders;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.AtHand;
import melons.innocent.core.working.Working;
import melons.innocent.testkit.Stepping;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The figure's hands on the bench, and all that goes on of itself there: kept in step with the walk, a tick to a step.
 * T does what is first offered of whatever is at hand, by the operation model; then everything that can be worked is a
 * tick on, waiting for the figure where it would come into it. Nothing is said here of what is worked.
 *
 * <p>The figure is a thing of the scene, attached to whatever bears it. So when what moves of itself is a tick on, the
 * figure is elsewhere with it, and only told that it has been carried.
 */
public final class AtWork {

    private static final double TICK = 1.0 / 120;
    /** How high the hands are, of how high the eyes are. */
    private static final double HANDS = 0.65;

    /** What the figure is called in the scene, and how heavy the bot and the robot dog are. */
    private static final String FIGURE = "the figure";
    private static final double BOT = 90;
    private static final double DOG = 40;
    /** How finely a body's sizes are told, so that it is the same body as it goes: so many to a centimetre. */
    private static final double FINE = 100;

    private final Consumer<Scene> told;
    private final Supplier<Map<String, Mover>> motions;
    private final Riders riders = new Riders();
    private final InScene setting;
    private final Engines engines;
    private final Working working = new Working(new Handled().bindings());
    private Optional<Hands> hands = Optional.empty();

    /** The hands of whatever figure {@code engines} move about {@code setting}, at work on what {@code stand} has. */
    public AtWork(final Stand stand, final InScene setting, final Engines engines) {
        this(setting, engines, stand::worked, () -> stand.subject().motions());
    }

    /** At work on the scene that {@code setting} is, {@code told} being told of each that comes of it. */
    public AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told) {
        this(setting, engines, told, Map::of);
    }

    private AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told,
                   final Supplier<Map<String, Mover>> motions) {
        this.motions = motions;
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
        final List<Bounds> bodies = engines.bodies().orElseGet(() -> List.of(setting.figure(feet)));
        setting.borne(stood(new Frame(feet, going.yaw(1)), bodies));
        final double eyes = going.head(1).y() - feet.up();
        hands = Optional.of(new Hands(feet.plus(new Spot(0, eyes * HANDS, 0)), going.yaw(1)));
        if (step.pressed().contains("T")) {
            atHand().ifPresent(hand -> setting.become(working.worked(setting.scene(), hand.path(),
                    hand.offered().getFirst().action())));
        }
        setting.become(working.ticked(setting.scene(), bodies, TICK));
        final Scene before = setting.scene();
        setting.moved(new Machinery(motions.get()).ticked(before, TICK), TICK);
        riders.carried(before, setting.scene(), FIGURE).ifPresent(going::carried);
        told.accept(setting.scene());
    }

    /** The scene with the figure in it where it now stands, on what bears it. */
    private Scene stood(final Frame stands, final List<Bounds> bodies) {
        final List<Bounds> boxes = bodies.stream().map(box -> {
            final Spot middle = fine(stands.inward(box.middle()));
            final Spot half = fine(box.most().minus(box.middle()));
            return new Bounds(middle.minus(half), middle.plus(half));
        }).toList();
        final Optional<Path> on = engines.bearer().filter(Solidly.class::isInstance).map(Solidly.class::cast)
                .map(solid -> solid.solid().path())
                .filter(path -> setting.scene().things().containsKey(path.thing()));
        return riders.stood(setting.scene(), FIGURE, new Body(boxes, boxes.size() > 1 ? DOG : BOT), stands, on);
    }

    private Spot fine(final Spot spot) {
        return new Spot(Math.round(spot.across() * FINE) / FINE, Math.round(spot.up() * FINE) / FINE,
                Math.round(spot.along() * FINE) / FINE);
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
