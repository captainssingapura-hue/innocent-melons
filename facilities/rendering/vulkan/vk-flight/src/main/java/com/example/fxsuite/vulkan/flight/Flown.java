package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.avatar.look.Gait;
import com.example.fxsuite.avatar.sim.Avatar;
import com.example.fxsuite.avatar.sim.Body;
import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Pictured;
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
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Moving;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * A flight: a figure on its jets ({@link Aloft}) and the camera following it ({@link Chasing}), stepped together in
 * the engine's fixed steps, each step as its source tells it (someone playing, a script, or a run kept and read
 * back), and kept above whatever is {@link Below}. Each step may be kept as it is taken, and where the source knows
 * where the figure was after a step the flight is checked against it, and stops, saying where, as soon as it has
 * gone astray. Its steps move the sky's clock on, where it is given one.
 *
 * <p>Nothing of the engine is stepped or changed: the engine's clock only shares the steps out, and the figure is
 * drawn by asking the engine's own gait how a body flying so would hold itself. A flight may be handed a figure
 * that draws itself ({@link SelfDrawn}), drawn in the bot's place: it is told what the flight knows ({@link Flier}).
 * Handed none, it draws its bot as it always did.
 */
public final class Flown implements Roaming {

    /** How high a figure's head is over its feet, for the camera to look at. */
    private static final double HEAD = 170;
    /** How far a figure of full size goes in one turn of its stride, on its feet, in centimetres. */
    private static final double STRIDE = 150;

    private final Source source;
    private final Optional<Keeping> keeping;
    private final Optional<Skies> skies;
    private final Below below;
    private final Bot bot;
    private Aloft now;
    private Aloft before;
    /** The nearest the camera is ever brought to the head it follows, in centimetres. */
    private static final double LEAST = 10;

    private Chasing chasing = new Chasing();
    private Chasing chased = chasing;
    private Clock clock = Clock.START;
    private long step;
    /** How it moves, detected from its steps: the core engine's. */
    private final Moving moving;
    /** What keeps it out of somewhere. */
    private final Barred barred;
    /** What may take the figure onto its feet. */
    private final Grounding grounding;
    /** A figure that draws itself, in place of the bot, where it has one. */
    private final Optional<SelfDrawn> figure;
    /** Whether the view is from the figure's own eyes, whether that view is steadied, and how big the figure is. */
    private boolean own;
    private boolean steady = true;
    private double scale = 1;

    /** A flight nothing bars. */
    public Flown(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Below below,
                 final Bot bot, final Aloft first) {
        this(source, keeping, skies, below, bot, first, (from, to) -> to);
    }

    /**
     * A flight told by {@code source}, kept by {@code keeping} where there is one, its sky's clock {@code skies}
     * moved on, over {@code below}, the figure drawn as {@code bot}, beginning as {@code first}.
     */
    public Flown(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Below below,
                 final Bot bot, final Aloft first, final Barred barred) {
        this(source, keeping, skies, below, bot, first, barred, new Ungrounded());
    }

    /** A flight that {@code grounding} may take onto its feet. */
    public Flown(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Below below,
                 final Bot bot, final Aloft first, final Barred barred, final Grounding grounding) {
        this(source, keeping, skies, below, bot, first, barred, grounding, Optional.empty());
    }

    /** The same, its figure {@code figure} where one is said, which draws itself, in place of the bot. */
    public Flown(final Source source, final Optional<Keeping> keeping, final Optional<Skies> skies, final Below below,
                 final Bot bot, final Aloft first, final Barred barred, final Grounding grounding,
                 final Optional<SelfDrawn> figure) {
        this.figure = figure;
        this.grounding = grounding;
        this.source = source;
        this.keeping = keeping;
        this.skies = skies;
        this.below = below;
        this.bot = bot;
        this.barred = barred;
        final double lowest = below.under(first.feet().x(), first.feet().z()) + first.clear();
        this.now = first.feet().y() >= lowest ? first
                : new Aloft(new Vec3(first.feet().x(), lowest, first.feet().z()), first.yaw(), first.gear());
        this.before = now;
        this.moving = new Moving(spot(now), now.yaw());
    }

    @Override
    public void inTheWay(final Obstacles blocks) {
        // nothing is in a flight's way: it keeps above what is below it, and that is all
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

    /** One step taken as {@code told} says. */
    private void taken(final Step told) {
        before = now;
        chased = chasing;
        final Optional<Aloft> walked = grounding.walked(now, told, Clock.STEP);
        now = walked.orElseGet(() -> flown(told));
        grounding.size().ifPresent(this::sized);
        moving.stepped(spot(now), now.yaw(), Clock.STEP);
        chasing = chasing.stepped(told, Clock.STEP);
        if (told.pressed().contains("V")) {
            own = !own;
        }
        step++;
        skies.ifPresent(sky -> sky.stepped(Clock.STEP));
        final Where stood = new Where(now.feet().x(), now.feet().y(), now.feet().z());
        keeping.ifPresent(kept -> kept.kept(step, told, stood));
        source.check(step).ifPresent(kept -> {
            if (!kept.equals(stood)) {
                throw new IllegalStateException("the replay has gone astray at step " + step + ": the figure was at "
                        + stood + ", and the kept run has it at " + kept + "; a rule has changed since it was kept");
            }
        });
    }

    /** Both as it is and as it was a step before, so that it is drawn where it is on what carries it. */
    @Override
    public void carried(final Carried by) {
        grounding.carried(by);
        now = now.carried(by);
        before = before.carried(by);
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

    /** The figure {@code blend} of the way from its step before the last to its last. */
    public Aloft shown(final double blend) {
        return now.between(before, blend);
    }

    /** The figure that draws itself, where there is one and it is drawing. */
    private Optional<SelfDrawn> self() {
        return figure.filter(SelfDrawn::draws);
    }

    @Override
    public Vec3 head(final double blend) {
        return shown(blend).feet().plus(new Vec3(0, grounding.head().orElse(self().map(drawing -> drawing.head()
                * scale).orElse(HEAD)), 0));
    }

    @Override
    public double yaw(final double blend) {
        return shown(blend).yaw();
    }

    @Override
    public Camera camera(final double blend) {
        return camera(blend, below);
    }

    private Camera camera(final double blend, final Below under) {
        final Chasing looking = chasing.between(chased, blend);
        return own ? grounding.gaze(blend).map(looking::own).orElseGet(() -> looking.own(eyes(blend), yaw(blend)))
                : unhidden(looking, blend, under).camera(head(blend), yaw(blend), under);
    }

    /** {@code looking}, brought in to this side of whatever stands between it and the figure's head. */
    private Chasing unhidden(final Chasing looking, final double blend, final Below under) {
        final Vec3 head = head(blend);
        final double clear = barred.clear(head, looking.camera(head, yaw(blend), under).eye());
        return clear >= 1 ? looking : new Chasing(looking.round(), looking.down(),
                Math.max(LEAST, looking.distance() * clear));
    }

    @Override
    public Vec3 foot(final double blend) {
        return foot(blend, below);
    }

    private Vec3 foot(final double blend, final Below under) {
        final Vec3 feet = shown(blend).feet();
        return new Vec3(feet.x(), under.under(feet.x(), feet.z(), feet.y() + 1), feet.z());
    }

    @Override
    public List<Courier.Placed> figures(final double blend) {
        final Optional<List<Courier.Placed>> drawn = grounding.drawn(blend, false);
        if (drawn.isPresent() || self().isPresent()) {
            // a figure that draws itself is drawn by itself, and is no boxes
            return drawn.orElse(List.of());
        }
        final Aloft shown = shown(blend);
        // a body flying where the figure is, the engine's way up (down is up), for its gait to hold itself as it would
        if (grounding.afoot()) {
            return new Scaled(scale).about(afoot(shown), shown.feet());
        }
        final Body body = Body.standing(new com.example.fxsuite.avatar.sim.Vec3(shown.feet().x(), -shown.feet().y(),
                shown.feet().z()), shown.yaw()).toggledFlight();
        return new Scaled(scale).about(bot.placed(body, shown.thrust(), Gait.of(new Avatar(body, false), shown.yaw(),
                -chasing.between(chased, blend).down())), shown.feet());
    }

    /**
     * Where on the Earth {@code feet} are: as what is below says, where it is a place of the Earth; else taking the
     * world's middle for the place the sky's clock was set at, so an invented land lies where the window says.
     */
    private Optional<double[]> onEarth(final Vec3 feet) {
        return below.onEarth(feet.x(), feet.z()).or(() -> skies.map(sky -> sky.site().offset(feet.z() / 100,
                feet.x() / 100)));
    }

    /** What the flight is told by over its picture: see {@link Readout}. */
    @Override
    public void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
        readout(blend, below).drawn(pass, over);
    }

    private Readout readout(final double blend, final Below under) {
        final Aloft shown = shown(blend);
        return new Readout(shown, moving.motion().hourly(), grounding.afoot(), under.under(shown.feet().x(),
                shown.feet().z(), shown.feet().y() + 1), below.datum(), onEarth(shown.feet()));
    }

    /**
     * What a picture reads of it as a value, all it asks of what is below and what bars it asked now, while it is
     * held: so a picture slow to draw holds up none of its steps. Its figure, where it draws itself, is told what
     * grounds it as that stood. Nothing, where what grounds it cannot be had so.
     */
    @Override
    public Optional<Pictured> pictured(final double blend) {
        final Below once = new BelowOnce(below);
        return grounding.still().map(still -> new FlownPicture(camera(blend, once), foot(blend, once), figures(blend),
                seen(blend), motion(), readout(blend, once), self().filter(drawing -> grounding.drawn(blend, false)
                .isEmpty()), new Flier(shown(blend), still, scale, false), own));
    }

    @Override
    public Optional<Motion> motion() {
        return Optional.of(moving.motion());
    }

    /** Where {@code flying}'s feet are, as the core engine says a place. */
    private Spot spot(final Aloft flying) {
        return new Spot(flying.feet().x(), flying.feet().y(), flying.feet().z());
    }

    /** The step {@code told} flown from where the figure is, kept out of whatever bars it. */
    private Aloft flown(final Step told) {
        final Aloft flew = now.stepped(told, Clock.STEP, below);
        final Vec3 allowed = barred.allowed(now.feet(), flew.feet());
        if (allowed.equals(flew.feet())) {
            return flew;
        }
        // stopped the ways it was barred, going on the ways it was not
        return new Aloft(allowed, flew.yaw(), new Vec3(allowed.x() == flew.feet().x() ? flew.going().x() : 0,
                allowed.y() == flew.feet().y() ? flew.going().y() : 0,
                allowed.z() == flew.feet().z() ? flew.going().z() : 0), flew.gear(), flew.thrust());
    }

    /** The figure on its feet where {@code shown} has it: walking as fast as it goes, its stride by how far it has. */
    private List<Courier.Placed> afoot(final Aloft shown) {
        final double speed = Math.hypot(shown.going().x(), shown.going().z());
        final Body body = new Body(new com.example.fxsuite.avatar.sim.Vec3(shown.feet().x(), -shown.feet().y(),
                shown.feet().z()), shown.yaw(), shown.yaw(), speed, 0, 0, 0, false, true,
                grounding.strode() / (STRIDE * scale) * 2 * Math.PI, 0);
        return bot.placed(body, 0, Gait.of(new Avatar(body, false), shown.yaw(), 0), false, grounding::rise);
    }

    /** From its own eyes the figure sees itself without its head, which is round the eye and not before it. */
    @Override
    public List<Courier.Placed> seen(final double blend) {
        return own ? grounding.drawn(blend, true).orElseGet(() -> bot.headless(figures(blend))) : figures(blend);
    }

    @Override
    public void steadied(final boolean steadily) {
        steady = steadily;
    }

    /** Whether the view is from the figure's own eyes. */
    public boolean own() {
        return own;
    }

    /** From now on the figure is drawn, and its eyes are, {@code share} of its full size, about its feet. */
    public void sized(final double share) {
        scale = share;
    }

    /**
     * Where the figure's own view is taken from. Steadied, it is where its eyes would be if it stood still where it
     * is, facing as it faces, so it goes as the body goes and not as the head does; not steadied, it is where its
     * eyes are as the figure is drawn.
     */
    private Vec3 eyes(final double blend) {
        final Optional<Vec3> seeing = grounding.eyes(blend);
        if (seeing.isPresent()) {
            return seeing.get();
        }
        if (self().isPresent() && grounding.reposed().isEmpty()) {
            return figure.get().eyes(flier(blend, true));
        }
        final BotEyes looking = new BotEyes(bot, HEAD);
        return steady ? looking.steady(shown(blend), scale)
                : looking.glowing(figures(blend)).orElseGet(() -> head(blend));
    }

    /** The figure as one that draws itself is told it, {@code blend} of the way between its last two steps. */
    private Flier flier(final double blend, final boolean headless) {
        return new Flier(shown(blend), grounding, scale, headless);
    }

    /** Its own figure, where it has one that draws itself, put on the card. */
    @Override
    public void carded(final Card card, final Laid laid) {
        figure.ifPresent(drawing -> drawing.carded(card, laid));
    }

    /**
     * Its own figure, where it has one that draws itself and what grounds it draws none of its own: whole where it
     * casts its shadow by rays, and without its head in the view from its own eyes.
     */
    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        if (self().isPresent() && grounding.drawn(blend, false).isEmpty()) {
            figure.get().drawn(pass, camera, flier(blend, own && !pass.gathers()));
        }
    }

    /** Its own figure, where it draws itself, made ready on the card for the next picture, as it now is. */
    @Override
    public void readied() {
        self().ifPresent(drawing -> drawing.readied(flier(1, own)));
    }

    @Override
    public void uncarded() {
        figure.ifPresent(SelfDrawn::uncarded);
    }

    /** How many steps have been taken. */
    public long steps() {
        return step;
    }
}
