package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Where;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.walk.Standing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The walk's own figure, gone by the core: what a walk shows and follows, where the one who walks is the core's
 * walker and not the old engine's avatar. Each step of the walk is one tick of the world the walker is in
 * ({@link Stage}), the keys of the step turned into what the walker is asked. Nothing of the old engine is stepped.
 *
 * <p>The figure is drawn from the walker's posture, which the core works out and keeps: the walk only asks the
 * figure to hold it. What is borrowed from the old engine is its pacer, which says how many ticks a frame takes and
 * reads the one clock.
 * The camera is the flights' own, which follows behind and is swung, tilted and brought nearer as theirs is.
 */
public final class Walked implements Roaming {

    /** How far over its feet a walk says its head is. */
    private static final double EYES = 160;

    /** Where the line over the picture is written, and how big: as the old walk writes its speed. */
    private static final double MARGIN = 0.06;
    private static final double FOOT = -0.92;
    private static final double LETTER = 0.045;

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Skies skies;
    private final Stage stage;
    private final Bot bot;
    private final Optional<OwnFigure> own;
    private final Trial trial = new Trials().of();
    private final Drawn figured;
    private final List<Leaf<?>> holds;
    private List<Standing> besideNow = List.of();
    private List<Standing> besideBefore = List.of();
    private Gaits gait = new Gaits();
    private List<Courier.Placed> drawn = List.of();
    private long drawnAt = -1;
    private double drawnBlend = -1;
    private final Spot first;
    private final double facing;
    private Standing now;
    private Standing before;
    private Chasing chasing = new Chasing();
    private Chasing chased = chasing;
    private Clock clock = Clock.START;
    private long step;

    /** A walk of {@code stage}, its figure set down at {@code first} facing {@code facing} degrees, empty-handed. */
    public Walked(final Source source, final Optional<Keeping> keeping, final Skies skies, final Stage stage,
           final Bot bot, final Spot first, final double facing) {
        this(source, keeping, skies, stage, bot, first, facing, List.of());
    }

    /**
     * A walk of {@code stage}, its figure set down at {@code first} facing {@code facing} degrees, its hands
     * keeping hold as {@code holds} say. Who walks with it and what lies about loose are the trial's
     * ({@link Trials}): each who walks with it is a walker of its own
     * asked the same at every tick, wherever the stage has room for them: whatever the legs do, all of them do.
     */
    public Walked(final Source source, final Optional<Keeping> keeping, final Skies skies, final Stage stage,
           final Bot bot, final Spot first, final double facing, final List<Leaf<?>> holds) {
        this(source, keeping, skies, stage, bot, first, facing, holds, Optional.empty());
    }

    /**
     * The same, its own figure {@code own} where one is said, which draws itself, in place of the bot; those who
     * walk with it are bots still.
     */
    public Walked(final Source source, final Optional<Keeping> keeping, final Skies skies, final Stage stage,
           final Bot bot, final Spot first, final double facing, final List<Leaf<?>> holds,
           final Optional<OwnFigure> own) {
        this.own = own;
        this.source = source;
        this.keeping = keeping;
        this.skies = skies;
        this.stage = stage;
        this.bot = bot;
        this.first = first;
        this.facing = facing;
        // what is said to be in its hands, or what its kind has in them
        this.holds = holds.isEmpty() ? trial.lead().holds() : List.copyOf(holds);
        this.figured = new Drawn(bot);
        // the walker is as big as the figure drawn for it
        stage.sized(own.map(OwnFigure::sizes).orElse(figured.sizes(trial.lead())));
        stage.beside(figured.beside(trial));
        stage.marching(gait.leaf());
        stage.holding(this.holds);
        stage.set(first, facing);
        stage.strewn(strewn());
        this.now = stage.standing();
        this.before = now;
        this.besideNow = stage.companions();
        this.besideBefore = besideNow;
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        // what is in the walker's way is the core's to find: the place's obstacles are handed to its world
        stage.inTheWay(blocks);
    }

    @Override
    public double stepped(final double seconds) {
        final Clock.Ticked ticked = clock.advance(seconds);
        clock = ticked.clock();
        for (int done = 0; done < ticked.steps() && !over(); done++) {
            taken(source.step(step + 1, ticked.steps() - done));
        }
        return ticked.blend();
    }

    /** One step of the walk: the keys become what the walker is asked, and its world is a tick on. */
    private void taken(final Step told) {
        if (!stage.set()) {
            stage.set(first, facing);
        }
        if (told.pressed().contains("M")) {
            // the next way of going on foot, for the figure and all beside it
            gait = gait.next();
            stage.marching(gait.leaf());
        }
        before = stage.standing();
        besideBefore = stage.companions();
        chased = chasing;
        now = stage.ticked(new Keyed(told.held(), told.pressed()).wish(told.turn(), told.flies()));
        besideNow = stage.companions();
        chasing = chasing.stepped(told, Clock.STEP);
        step++;
        skies.stepped(Clock.STEP);
        final Where stood = new Where(now.feet().across(), now.feet().up(), now.feet().along());
        keeping.ifPresent(kept -> kept.kept(step, told, stood));
        source.check(step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + step + ": the figure was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since it was kept");
            }
        });
    }

    /** How many steps the walk has taken: each one tick of its world. */
    public long steps() {
        return step;
    }

    @Override
    public boolean over() {
        return source.over(step);
    }

    @Override
    public boolean ends() {
        return source.ends();
    }

    @Override
    public double seconds() {
        return source.ends() ? source.length() * Clock.STEP : Double.POSITIVE_INFINITY;
    }

    /** Where its feet are, between the last two steps. */
    private Spot feet(final double blend) {
        return before.feet().plus(now.feet().minus(before.feet()).times(blend));
    }

    @Override
    public Vec3 head(final double blend) {
        final Spot feet = feet(blend);
        return new Vec3(feet.across(), feet.up() + own.map(figure -> figure.sizes().eyes()).orElse(EYES),
                feet.along());
    }

    @Override
    public double yaw(final double blend) {
        return before.yaw() + ((now.yaw() - before.yaw() + 540) % 360 - 180) * blend;
    }

    @Override
    public double tilt(final double blend) {
        return new Chasing().down() - chasing.between(chased, blend).down();
    }

    @Override
    public Camera camera(final double blend) {
        // kept this side of whatever of the world stands between it and the figure's head
        return new Unhidden(stage.state()).of(chasing.between(chased, blend), head(blend), yaw(blend))
                .camera(head(blend), yaw(blend), (x, z) -> 0);
    }

    @Override
    public Vec3 foot(final double blend) {
        final Spot feet = feet(blend);
        return new Vec3(feet.across(), feet.up(), feet.along());
    }

    /**
     * The figure with what it holds, and each one walking beside it: each as the core says its body is, between
     * the last two ticks.
     */
    @Override
    public List<Courier.Placed> figures(final double blend) {
        // a frame asks for the figures more than once, for the picture and for their shadows: worked out once
        if (drawnAt != step || drawnBlend != blend) {
            drawn = List.copyOf(posed(blend));
            drawnAt = step;
            drawnBlend = blend;
        }
        return drawn;
    }

    /** Every figure as the core says its body is, {@code blend} of the way between the last two ticks. */
    private List<Courier.Placed> posed(final double blend) {
        final Upright posture = before.posture().toward(now.posture(), blend);
        final Hands hands = before.hands().toward(now.hands(), blend);
        final List<Courier.Placed> all = new ArrayList<>(stood(lead(posture, hands), feet(blend), yaw(blend)));
        for (int place = 0; place < Math.min(besideBefore.size(), besideNow.size()); place++) {
            final Standing was = besideBefore.get(place);
            final Standing is = besideNow.get(place);
            final Kind kind = trial.beside().get(place).kind();
            all.addAll(stood(figured.held(kind, kind.holds(), was.posture().toward(is.posture(), blend),
                            was.hands().toward(is.hands(), blend)),
                    was.feet().plus(is.feet().minus(was.feet()).times(blend)),
                    was.yaw() + ((is.yaw() - was.yaw() + 540) % 360 - 180) * blend));
        }
        for (final Trial.Scattered loose : trial.strewn()) {
            stage.state().placed(loose.rigid().name())
                    .ifPresent(placed -> all.addAll(figured.thing(loose.rigid(), placed)));
        }
        return all;
    }

    /**
     * The walk's own figure in its own frame, as the core says its body is: its bot with what is in its hands; or,
     * where its figure draws itself, only what is in its hands, at that figure's palms.
     */
    private List<Courier.Placed> lead(final Upright posture, final Hands hands) {
        if (own.isEmpty()) {
            return figured.held(trial.lead(), holds, posture, hands);
        }
        final OwnFigure figure = own.get();
        return new Dressed(bot, holds).things(figure.palm(posture, hands, gait.leaf(), Leg.LEFT),
                figure.palm(posture, hands, gait.leaf(), Leg.RIGHT), figure.sizes().tall() / new Bot().tall());
    }

    /** Over the picture, low on its left: how they are going on foot, and the key that changes it. */
    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        over.text(pass, "M  " + gait.name(), -over.aspect() + MARGIN, FOOT, LETTER, new Vec3(0.35, 1, 0.45));
    }

    /** Its own figure, where it has one that draws itself, put on the card. */
    @Override
    public void carded(final Card card, final Laid laid) {
        own.ifPresent(figure -> figure.carded(card, laid));
    }

    /** Its own figure, where it has one that draws itself, drawn as the core says its body is, between two ticks. */
    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        own.ifPresent(figure -> figure.drawn(pass, camera, stands(feet(blend), yaw(blend)),
                before.posture().toward(now.posture(), blend), before.hands().toward(now.hands(), blend),
                gait.leaf(), false));
    }

    @Override
    public void uncarded() {
        own.ifPresent(OwnFigure::uncarded);
    }

    /** Where a figure's own frame is in the world, standing at {@code feet} facing {@code yaw}. */
    private Mat4 stands(final Spot feet, final double yaw) {
        return new Mat4(new Vec3(feet.across(), feet.up(), feet.along()))
                .times(new Turned(new Vec3(0, 1, 0), yaw).matrix());
    }

    /** {@code parts}, said in a figure's own frame, where it stands in the world facing {@code yaw}. */
    private List<Courier.Placed> stood(final List<Courier.Placed> parts, final Spot feet, final double yaw) {
        final Mat4 stands = stands(feet, yaw);
        return parts.stream()
                .map(part -> new Courier.Placed(part.tone(), stands.times(part.stands()), part.round(), part.tint()))
                .toList();
    }

    /** What lies about loose, each thing where the trial has it from where the figure starts and the way it faces. */
    private List<Strewn> strewn() {
        final double way = Math.toRadians(facing);
        final Spot right = new Spot(Math.cos(way), 0, -Math.sin(way));
        final Spot ahead = new Spot(Math.sin(way), 0, Math.cos(way));
        return trial.strewn().stream().map(loose -> new Strewn(loose.rigid(), new Placed(first
                .plus(right.times(loose.right())).plus(ahead.times(loose.ahead())).plus(new Spot(0, loose.up(), 0)))))
                .toList();
    }
}
