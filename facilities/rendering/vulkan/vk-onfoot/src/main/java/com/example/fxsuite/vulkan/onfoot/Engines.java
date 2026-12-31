package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.subworld.Walkable;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Several walk engines, one of which has charge of the figure at a time. Another may be chosen while the walk goes
 * on: if the figure is off its jets the one chosen has it fall from where it is, a hair over what it stands on, so it
 * is on its feet again at once and goes on under the new engine. The figure may be sent somewhere too, and is dropped
 * there. Both are taken up at the next step, so whatever asks them need not know when a step is taken.
 */
public final class Engines implements WalkEngine {

    private final Setting setting;
    private final Supplier<List<WalkEngine>> afresh;
    private List<WalkEngine> engines;
    /** Which of them is asked to have charge, before each step; nothing, where only {@link #chosen} says. */
    private Optional<IntSupplier> asked = Optional.empty();
    /** How far over what it stands on a figure is dropped from when another engine takes it over, in centimetres. */
    private static final double OVER = 2;

    private int at;
    private boolean taken;
    private BiConsumer<Doing, Vec3> telling = (doing, feet) -> { };
    private Optional<Aloft> sent = Optional.empty();
    private Optional<Rested> rested = Optional.empty();
    /** How far round from the way its place faces a figure at rest looks, in degrees. */
    private double look;
    /** Which of the figures that draw themselves is worn in place of the engines' own: none, at nothing. */
    private int worn;

    /** {@code engines} for a figure in {@code setting}, the first in charge to begin with. */
    public Engines(final Setting setting, final List<WalkEngine> engines) {
        this(setting, () -> engines);
    }

    /** Those that {@code afresh} makes, as they are when a run begins: made again for each run there is. */
    public Engines(final Setting setting, final Supplier<List<WalkEngine>> afresh) {
        this.setting = setting;
        this.afresh = afresh;
        this.engines = List.copyOf(afresh.get());
        if (engines.isEmpty()) {
            throw new IllegalArgumentException("a walk is moved by one engine at least");
        }
    }

    /** The one {@code which} says has charge, asked before each step: so a run played again changes at the same one. */
    public void asking(final IntSupplier which) {
        asked = Optional.of(which);
    }

    @Override
    public Runnable aside() {
        final List<WalkEngine> were = engines;
        final int had = at;
        final boolean took = taken;
        final double looked = look;
        final Optional<Aloft> going = sent;
        final Optional<Rested> resting = rested;
        engines = List.copyOf(afresh.get());
        at = 0;
        taken = false;
        look = 0;
        sent = Optional.empty();
        rested = Optional.empty();
        return () -> {
            engines = were;
            at = had;
            taken = took;
            look = looked;
            sent = going;
            rested = resting;
        };
    }

    /** What each is called, in their order. */
    public List<String> names() {
        return engines.stream().map(WalkEngine::name).toList();
    }

    /** The engine numbered {@code which} has charge from now on; nothing changes where it already has. */
    public void chosen(final int which) {
        if (which == at) {
            return;
        }
        final boolean flying = doing() == Doing.ON_ITS_JETS;
        engines.get(at).left();
        at = which;
        if (!flying) {
            now().dropped();
            taken = true;
        }
    }

    /** The figure is at {@code feet}, turned {@code yaw} degrees, from the next step, and dropped there. */
    public void sent(final Vec3 feet, final double yaw) {
        sent = Optional.of(new Aloft(feet, yaw, 3));
    }

    /** After each step on foot or falling {@code who} is told how the figure goes and where its feet are. */
    public void telling(final BiConsumer<Doing, Vec3> who) {
        telling = who;
    }

    /** The figure rests as {@code resting} says from now on, stepped by no engine; or, with none, goes about again. */
    public void resting(final Optional<Rested> resting) {
        rested = resting;
        look = 0;
    }

    /** A figure that draws itself is worn from now on, the {@code which}th of them; none, at nothing. */
    public void worn(final int which) {
        worn = which;
    }

    /** Which figure that draws itself is worn; nothing, where the engines' own figure is drawn. */
    public int worn() {
        return worn;
    }

    @Override
    public Optional<com.example.fxsuite.vulkan.flight.Reposed> reposed() {
        return rested.map(is -> new com.example.fxsuite.vulkan.flight.Reposed(is.lying(), is.matrix(), look));
    }

    @Override
    public Optional<com.example.fxsuite.vulkan.flight.Gaze> gaze(final double blend) {
        return rested.flatMap(is -> now().restedGaze(is, look));
    }

    /** How it rests, if it does. */
    public Optional<Rested> rested() {
        return rested;
    }

    /** The postures of rest the figure now in charge holds. */
    @Override
    public java.util.Set<com.example.fxsuite.taxonomy.Leaf<?>> holds() {
        return now().holds();
    }

    private WalkEngine now() {
        return engines.get(at);
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        asked.ifPresent(which -> chosen(which.getAsInt()));
        if (rested.isPresent()) {
            // at rest it is where its place is, whatever is asked of it
            // and all it does is look about: its head first, then a little of its body, and no further
            look = rested.get().held(look + told.turn());
            return Optional.of(new Aloft(rested.get().feet(setting.scale()), rested.get().yaw() + look,
                    before.gear()));
        }
        Aloft from = before;
        if (sent.isPresent()) {
            from = new Aloft(sent.get().feet(), sent.get().yaw(), before.gear());
            sent = Optional.empty();
            now().dropped();
        } else if (taken) {
            // dropped straight down from a little over where it is, so it does not go into a slope it was walking up
            from = new Aloft(before.feet().plus(new Vec3(0, OVER, 0)), before.yaw(), before.gear());
        }
        taken = false;
        final Optional<Aloft> walked = now().walked(from, told, seconds);
        walked.ifPresent(after -> telling.accept(doing(), after.feet()));
        return walked;
    }

    @Override
    public OptionalDouble size() {
        return OptionalDouble.of(setting.scale());
    }

    @Override
    public Optional<List<Courier.Placed>> drawn(final double blend, final boolean headless) {
        if (rested.isPresent()) {
            // a figure that draws itself holds itself at rest too, and is no boxes
            return worn > 0 ? Optional.empty() : now().rested(rested.get(), look, headless);
        }
        return now().drawn(blend, headless);
    }

    @Override
    public Optional<Vec3> eyes(final double blend) {
        if (rested.isPresent()) {
            return now().restedEyes(rested.get());
        }
        return now().eyes(blend);
    }

    @Override
    public OptionalDouble head() {
        return now().head();
    }

    /** The figure as the engine now in charge of it has it, for a picture drawn while its steps go on. */
    @Override
    public Optional<Grounding> still() {
        return rested.isPresent() ? Optional.empty() : now().still();
    }

    @Override
    public List<String> keys() {
        return List.of("  F: its jets on and off; off in the air, it falls",
                "  Ctrl down onto something to walk on: it lands and walks (Shift: at a walk)",
                "  Space, on its feet: a jump; let go at once a hop, held to gather a full one",
                "  The robot dog: F spreads its propellers, and stops them; Space, Ctrl: up, and down to land");
    }

    @Override
    public boolean afoot() {
        return rested.isPresent() || now().afoot();
    }

    @Override
    public double rise(final double across, final double along) {
        return now().rise(across, along);
    }

    @Override
    public double strode() {
        return now().strode();
    }

    @Override
    public String name() {
        return now().name();
    }

    @Override
    public Doing doing() {
        return now().doing();
    }

    @Override
    public void dropped() {
        now().dropped();
    }

    @Override
    public void left() {
        now().left();
    }

    @Override
    public Optional<List<Bounds>> bodies() {
        return now().bodies();
    }

    @Override
    public Optional<Walkable> bearer() {
        return now().bearer();
    }

    @Override
    public void carried(final Carried by) {
        now().carried(by);
    }

    @Override
    public void jumping(final double speed) {
        engines.forEach(engine -> engine.jumping(speed));
    }

    @Override
    public String said() {
        return now().said();
    }
}
