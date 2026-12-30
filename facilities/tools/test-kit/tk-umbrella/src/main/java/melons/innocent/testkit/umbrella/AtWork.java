package melons.innocent.testkit.umbrella;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Rested;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.interaction.Relation;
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
import melons.innocent.core.working.Answering;
import melons.innocent.core.working.Asking;
import melons.innocent.core.working.AtHand;
import melons.innocent.core.working.Working;
import melons.innocent.physics.existences.Postures;
import melons.innocent.testkit.Stepping;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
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
    public static final String FIGURE = "the figure";
    private static final double BOT = 90;
    private static final double DOG = 40;
    /** How finely a body's sizes are told, so that it is the same body as it goes: so many to a centimetre. */
    /** How far before where it rested a figure is set on its feet again, and what is said of what it cannot do. */
    private static final double RISES = 75;
    /**
     * How far from its place room to stand is looked for, at most and how far apart; and how much room a figure
     * wants.
     */
    private static final double FURTHEST = 260;
    private static final double APART = 15;
    private static final double ROOM = 36;
    private static final double NEAREST = 45;
    private static final double DOWN = 110;
    private static final double BESIDE = 38;
    private static final double CLEAR = 6;
    private static final double TALL = 150;
    private static final String NOT_YET = "NOT YET FOR THIS FIGURE";
    private static final double FINE = 100;

    private final Consumer<Scene> told;
    private final BiFunction<Scene, Double, Scene> also;
    private final Supplier<Map<String, Mover>> motions;
    private final Riders riders = new Riders();
    private final InScene setting;
    private final Engines engines;
    private final Working working = new Working(new Handled().bindings());
    private Optional<Hands> hands = Optional.empty();
    /** The word being typed, and what was last said to whoever asked something. */
    private Optional<Typing> typing = Optional.empty();
    private String said = "";
    /** Which of what is offered T does, counted from the first; and what the figure rests on, while it does. */
    private int marked;
    private Optional<Path> resting = Optional.empty();

    /** The hands of whatever figure {@code engines} move about {@code setting}, at work on what {@code stand} has. */
    public AtWork(final Stand stand, final InScene setting, final Engines engines) {
        this(setting, engines, stand::worked, () -> stand.subject().motions());
    }

    /** At work on the scene that {@code setting} is, {@code told} being told of each that comes of it. */
    public AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told) {
        this(setting, engines, told, Map::of);
    }

    /** At work on a scene in which what {@code motions} says, at each tick, moves of itself. */
    public AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told,
                   final Supplier<Map<String, Mover>> motions) {
        this(setting, engines, told, motions, (scene, seconds) -> scene);
    }

    /**
     * The same, and whatever else goes of itself by no mover: {@code also} gives the scene so many seconds on, the
     * very same scene where nothing of its own has moved.
     */
    public AtWork(final InScene setting, final Engines engines, final Consumer<Scene> told,
                   final Supplier<Map<String, Mover>> motions, final BiFunction<Scene, Double, Scene> also) {
        this.also = also;
        this.motions = motions;
        this.setting = setting;
        this.engines = engines;
        this.told = told;
    }

    /** {@code roamer} with these in step with it. */
    public Roamer told(final Roamer roamer) {
        return new Stepping(roamer, this::stepped, List.of("  T: what is written low in the picture, where anything is"
                + " at hand: a door opened and shut"), this::hints, this::aside);
    }

    /** The scene as it was at first and nothing at hand, for another run to begin; and what puts all of it back. */
    private Runnable aside() {
        final Runnable scene = setting.aside();
        final Optional<Hands> had = hands;
        final Optional<Typing> was = typing;
        final Optional<Path> on = resting;
        final String last = said;
        final int offered = marked;
        hands = Optional.empty();
        typing = Optional.empty();
        resting = Optional.empty();
        said = "";
        marked = 0;
        return () -> {
            scene.run();
            hands = had;
            typing = was;
            resting = on;
            said = last;
            marked = offered;
        };
    }

    private void stepped(final Step step, final Roaming going) {
        final Spot feet = going.motion().map(Motion::at).orElseThrow();
        final List<Bounds> bodies = engines.bodies().orElseGet(() -> List.of(setting.figure(feet)));
        setting.borne(stood(new Frame(feet, going.yaw(1)), bodies));
        final double eyes = going.head(1).y() - feet.up();
        hands = Optional.of(new Hands(feet.plus(new Spot(0, eyes * HANDS, 0)), going.yaw(1)));
        typed(step.pressed());
        setting.become(working.ticked(setting.scene(), bodies, TICK));
        final Scene before = setting.scene();
        setting.moved(also.apply(new Machinery(motions.get()).ticked(before, TICK), TICK), TICK);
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
        final Optional<Path> on = resting.isPresent() ? resting :
                engines.bearer().filter(Solidly.class::isInstance).map(Solidly.class::cast) .map(solid ->
                        solid.solid().path())
                .filter(path -> setting.scene().things().containsKey(path.thing()));
        return riders.stood(setting.scene(), FIGURE, new Body(boxes, boxes.size() > 1 ? DOG : BOT), stands, on);
    }

    private Spot fine(final Spot spot) {
        return new Spot(Math.round(spot.across() * FINE) / FINE, Math.round(spot.up() * FINE) / FINE,
                Math.round(spot.along() * FINE) / FINE);
    }

    /** What the keys {@code pressed} do: T what is written, and the rest a word, where one is being typed. */
    private void typed(final List<String> pressed) {
        final boolean done = pressed.contains("T") || pressed.contains("ENTER");
        if (typing.isPresent()) {
            // gone from where it was typed, there is nobody to ask
            typing = typing.filter(is -> asking(is.to()).isPresent()).map(is -> is.typed(pressed));
            if (done) {
                typing.filter(is -> !is.word().isEmpty()).ifPresent(is -> asked(is.to(), is.word()));
                typing = Optional.empty();
            }
        } else if (resting.isPresent()) {
            if (pressed.contains("T")) {
                risen();
            }
        } else if (pressed.contains("G")) {
            // the next of what is offered is the one T does
            marked = atHand().map(hand -> (marked + 1) % hand.offered().size()).orElse(0);
        } else if (pressed.contains("T")) {
            said = "";
            final Optional<Path> answering = hands.flatMap(is -> working.answering(setting.scene(), is));
            if (answering.isEmpty()) {
                atHand().ifPresent(hand -> done(hand, hand.offered().get(Math.min(marked, hand.offered().size()
                        - 1)).action()));
            } else if (asking(answering.get()).filter(Asking::typed).isPresent()) {
                typing = Optional.of(new Typing(answering.get(), ""));
            } else {
                asked(answering.get(), "");
            }
        }
    }

    /** What {@code action} does with what is at hand: it is worked; or, to sit or lie, the figure is set to rest. */
    private void done(final AtHand hand, final Action action) {
        final Optional<Leaf<?>> posture = posture(action);
        if (posture.isEmpty()) {
            setting.become(working.worked(setting.scene(), hand.path(), action));
        } else if (!engines.holds().contains(posture.get())) {
            said = NOT_YET;
        } else {
            working.rest(setting.scene(), hand.path(), action, hands.orElseThrow()).ifPresent(rest -> {
                resting = Optional.of(hand.path());
                // where its place is now, asked each time: it goes as what it rests on goes
                engines.resting(Optional.of(new Rested(posture.get(), () -> setting.scene().frame(hand.path())
                        .with(rest.at()))));
            });
        }
    }

    /** The posture an action brings whoever does it to, of those that change them and not the thing. */
    private Optional<Leaf<?>> posture(final Action action) {
        return action == Action.SIT ? Optional.of(new Postures.GenericSeated()) : action == Action.LIE
                ? Optional.of(new Postures.GenericLying()) : Optional.empty();
    }

    /**
     * Up again: set on its feet at the nearest spot beside where it rested that has room for it and something to
     * stand on, facing as its place did. Seated, before its seat first; lying, to either side first, then at its
     * feet, and before its head last, where a bed has its headboard. Where there is no such spot it stays as it is.
     */
    private void risen() {
        final Optional<Rested> was = engines.rested();
        if (was.isEmpty()) {
            resting = Optional.empty();
            return;
        }
        final Frame at = was.get().at().get();
        final double half = Math.sqrt(0.5);
        final double[][] ways = was.get().lying()
                ? new double[][] {{1, 0}, {-1, 0}, {half, -half}, {-half, -half}, {0, -1}, {half, half}, {-half, half},
                    {0, 1}}
                : new double[][] {{0, 1}, {half, half}, {-half, half}, {1, 0}, {-1, 0}, {half, -half}, {-half, -half},
                    {0, -1}};
        for (double far = NEAREST; far <= FURTHEST; far += APART) {
            for (final double[] way : ways) {
                final Spot tried = at.outward(new Spot(way[0] * far, 0, way[1] * far));
                if (roomy(tried)) {
                    engines.resting(Optional.empty());
                    final Spot ahead = at.outward(new Spot(0, 0, 1)).minus(at.at());
                    // straight onto what is under it there: what carries it may be going fast, and would be
                    // gone from under a figure let fall
                    final double floor = new com.example.fxsuite.vulkan.onfoot.Underneath(setting, tried.up() - DOWN)
                            .under(tried.across(), tried.along(), tried.up());
                    engines.sent(new Vec3(tried.across(), floor, tried.along()), Math.toDegrees(Math.atan2(
                            ahead.across(), ahead.along())));
                    resting = Optional.empty();
                    return;
                }
            }
        }
        // nowhere near with room to stand and something to stand on: it stays as it is, and is told so
        said = "NO ROOM TO STAND UP HERE";
    }

    /** Whether there is room for a figure over {@code spot}: nothing solid but itself in as much as it fills. */
    private boolean roomy(final Spot spot) {
        // from a little under what it rested on, so that it is set down beside that and not upon it
        final Bounds body = new Bounds(spot.plus(new Spot(-ROOM, -BESIDE, -ROOM)), spot.plus(new Spot(ROOM, TALL,
                ROOM)));
        // and something under it to stand on, no further down than a seat is high: never out into the air
        final Bounds under = new Bounds(spot.plus(new Spot(-ROOM / 2, -DOWN, -ROOM / 2)), spot.plus(new Spot(ROOM / 2,
                -BESIDE, ROOM / 2)));
        // each solid asked by its own shape: the first look gives all of a small thing's solids at once
        final Scene scene = setting.scene();
        return scene.solids(new melons.innocent.core.scene.Place(body), 0).stream().noneMatch(
                solid -> !solid.thing().equals(FIGURE) && scene.standing(solid).meets(body))
                && scene.solids(new melons.innocent.core.scene.Place(under), 0).stream().anyMatch(
                        solid -> !solid.thing().equals(FIGURE) && scene.standing(solid).meets(under));
    }

    private void asked(final Path path, final String word) {
        final Answering.Answer answer = working.asked(setting.scene(), path, hands.orElseThrow(), word);
        answer.state().ifPresent(state -> setting.become(setting.scene().changes().state(path, Optional.of(state))
                .scene()));
        said = answer.said();
    }

    /** What may be asked of what is at {@code path} from where the hands are. */
    private Optional<Asking> asking(final Path path) {
        return hands.flatMap(is -> working.asking(setting.scene(), path, is));
    }

    /** What is at hand now: looked for when it is asked, and not at every step. */
    private Optional<AtHand> atHand() {
        return hands.flatMap(reaching -> working.atHand(setting.scene(), reaching));
    }

    /** What is at hand, and what T does with it. */
    public List<String> hints() {
        if (typing.isPresent()) {
            return List.of(asking(typing.get().to()).map(Asking::of).orElse(""), "TO " + typing.get().word() + "_",
                    "[0-9 G B] TYPE IT   [T] GO");
        }
        final List<String> hints = new ArrayList<>(said.isEmpty() ? List.of() : List.of(said));
        hands.flatMap(is -> working.answering(setting.scene(), is)).flatMap(this::asking).ifPresentOrElse(
                asking -> hints.addAll(List.of(asking.of(), "[T] " + asking.does())), () -> hints.addAll(worked()));
        return hints;
    }

    /**
     * What is at hand and all that is offered with it, the one T does marked; G marks the next. What the figure that
     * goes about cannot do yet is written with why, and T does nothing with it.
     */
    private List<String> worked() {
        if (resting.isPresent()) {
            return List.of(resting.get().thing(), "[T] " + engines.rested().map(was -> was.posture().equals(
                    new Postures.GenericLying()) ? Action.LIE : Action.SIT).flatMap(action ->
                            action.offered(Relation.HELD)).orElse("")
                    .toUpperCase(java.util.Locale.ROOT));
        }
        return atHand().map(hand -> {
            final List<String> lines = new ArrayList<>(List.of(hand.path().parts().isEmpty() ? hand.path().thing()
                    : hand.path().parts().getLast()));
            final int at = Math.min(marked, hand.offered().size() - 1);
            for (int offer = 0; offer < hand.offered().size(); offer++) {
                final Offer one = hand.offered().get(offer);
                final boolean can = posture(one.action()).map(engines.holds()::contains).orElse(true);
                lines.add((offer == at ? "[T] " : "    ") + one.label().toUpperCase(java.util.Locale.ROOT) + (can ? ""
                        : "  (" + NOT_YET + ")"));
            }
            if (hand.offered().size() > 1) {
                lines.add("[G] THE NEXT");
            }
            return lines;
        }).orElse(List.of());
    }
}
