package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.flight.Still;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Automatic;
import melons.innocent.core.moves.Falling;
import melons.innocent.core.moves.Found;
import melons.innocent.core.moves.Going;
import melons.innocent.core.moves.Limits;
import melons.innocent.core.moves.Move;
import melons.innocent.core.moves.SurfaceMoves;
import melons.innocent.core.moves.Surroundings;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.Leap;
import melons.innocent.core.subworld.Trod;
import melons.innocent.core.subworld.Walkable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.SortedSet;

/**
 * The core's surface moves as a walk engine: the keys turned into the way asked, what is round the figure gathered
 * for the engine, and the figure carried by whatever move the surface ahead offers and the controller picks. Off its
 * surface it is free fall's, and on its jets the flight's. Its keys are the town's walk's.
 */
public final class SurfaceWalk implements WalkEngine {

    /** How fast it walks and runs at full size, in centimetres a second. */
    private static final double WALKS = 320;
    private static final double RUNS = 760;
    /** From how far over a surface it lands when sunk toward it. */
    private static final double REACH = 60;
    /** How hard the ground pulls, in centimetres a second each second: the Earth's. */
    private static final double PULL = 981;
    /** How far round the figure things are gathered, and how far it goes before they are gathered again. */
    private static final double ROUND = 600;
    private static final double AGAIN = 150;
    /** How far over its feet a surface is looked for that has come up to them, in centimetres. */
    private static final double RISEN = 30;

    private final Setting setting;
    private final Leap leap = new Leap();
    private Doing doing = Doing.ON_ITS_JETS;
    private Optional<Going> going = Optional.empty();
    private Optional<Spot> gathered = Optional.empty();
    private long changed;
    private Surroundings around = new Surroundings(List.of(), List.of());
    private Limits limits;
    private double strode;
    private double readied;
    private double jumps = 400;

    /** Afoot in {@code setting}, on its jets to begin with. */
    public SurfaceWalk(final Setting setting) {
        this.setting = setting;
        this.limits = new Limits(setting.wide(), setting.tall());
    }

    @Override
    public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
        final Spot feet = new Spot(before.feet().x(), before.feet().y(), before.feet().z());
        limits = new Limits(setting.wide(), setting.tall());
        gather(feet);
        final double yaw = before.yaw() + told.turn();
        if (told.flies()) {
            final boolean flew = doing == Doing.ON_ITS_JETS;
            left();
            if (!flew) {
                return Optional.empty();
            }
            doing = Doing.FALLING;
        }
        if (doing == Doing.ON_ITS_JETS && !landed(feet, told)) {
            return Optional.empty();
        }
        if (doing == Doing.FALLING || going.isEmpty()) {
            return Optional.of(at(fallen(new Fell(feet, new Spot(before.going().x(), before.going().y(),
                    before.going().z())), seconds), yaw, before));
        }
        return Optional.of(at(afoot(told, wanted(told, yaw), seconds), yaw, before));
    }

    @Override
    public Optional<Walkable> bearer() {
        return doing == Doing.ON_ITS_JETS ? Optional.empty()
                : going.map(now -> now.under().map(under -> switch (under) {
            case Going.Under.Across across -> across.striding().onto().on();
            case Going.Under.Up up -> up.onto().on();
        }).orElse(now.on().on()));
    }

    @Override
    public void carried(final Carried by) {
        going.ifPresent(now -> {
            gather(by.spot(now.feet()));
            going = Optional.of(now.carried(by, around));
        });
    }

    /** {@code fell} with the going besides of what it has just left. */
    private Fell with(final Walkable left, final Fell fell) {
        return new Fell(fell.feet(), fell.going().plus(setting.going(left, fell.feet())));
    }

    /** What is round the figure gathered, unless it has been and the figure has not gone far since. */
    private void gather(final Spot feet) {
        if (gathered.isPresent() && gathered.get().minus(feet).length() < AGAIN && changed == setting.changed()) {
            return;
        }
        final Spot round = new Spot(ROUND, ROUND, ROUND);
        final SortedSet<String> names = setting.named(new Bounds(feet.minus(round), feet.plus(round)));
        // things before the ground: where a thing is level with it, one is on the thing, and goes with it if it moves
        final List<Walkable> surfaces = new ArrayList<>(setting.within(names));
        surfaces.addAll(setting.surfaces(names));
        around = new Surroundings(surfaces, setting.solids(names));
        gathered = Optional.of(feet);
        changed = setting.changed();
    }

    /** Sunk with Ctrl to within reach of a surface with room on it, it is on that. */
    private boolean landed(final Spot feet, final Step told) {
        if (!told.held().contains("CONTROL")) {
            return false;
        }
        final Optional<Found> under = around.top(feet, feet.up(), REACH)
                .filter(found -> around.fits(limits.figure(), new Spot(feet.across(), found.high(), feet.along())));
        under.ifPresent(found -> on(new Going(new Spot(feet.across(), found.high(), feet.along()),
                new Spot(0, 0, 0), found)));
        return under.isPresent();
    }

    private void on(final Going now) {
        going = Optional.of(now);
        doing = now.under().filter(under -> under instanceof Going.Under.Up).isPresent() ? Doing.CLIMBING
                : Doing.ON_ITS_FEET;
    }

    /** How it is asked to go over the ground: ahead, back and aside of the way it faces, at a run unless Shift. */
    private Spot wanted(final Step told, final double yaw) {
        final double turned = Math.toRadians(yaw);
        final double pace = (told.held().contains("SHIFT") ? WALKS : RUNS) * setting.scale();
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        return new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0, Math.cos(turned) * ahead
                - Math.sin(turned) * aside).times(pace / Math.max(1, Math.hypot(ahead, aside)));
    }

    private double held(final Step told, final String key) {
        return told.held().contains(key) ? 1 : 0;
    }

    /** A step on its feet: a jump gathered or let go, or whatever move its surface offers. */
    private Fell afoot(final Step told, final Spot wanted, final double seconds) {
        final Going now = going.orElseThrow();
        if (now.under().isEmpty()) {
            if (told.held().contains("SPACE") || told.pressed().contains("SPACE")) {
                readied += seconds;
            } else if (readied > 0) {
                final Fell leapt = with(now.on().on(), leap.leapt(new Trod(now.feet(), now.going()), wanted,
                        jumps * setting.scale(), leap.share(readied - seconds)));
                dropped();
                return fallen(leapt, seconds);
            }
        }
        final SurfaceMoves.Came came = new SurfaceMoves(limits, new Automatic()).stepped(now, wanted, around, seconds);
        if (came.left().isPresent()) {
            dropped();
            return with(now.on().on(), came.left().get());
        }
        final Going next = came.now().orElseThrow();
        strode += Math.hypot(next.feet().across() - now.feet().across(), next.feet().along() - now.feet().along());
        on(next);
        return new Fell(next.feet(), next.going());
    }

    private Fell fallen(final Fell fell, final double seconds) {
        final SurfaceMoves.Came came = met(fell, seconds).map(now -> new SurfaceMoves.Came(Optional.of(now),
                Optional.empty())).orElseGet(() -> new Falling(limits, PULL).stepped(fell, around, seconds));
        came.now().map(this::onto).ifPresent(this::on);
        return came.now().map(now -> new Fell(now.feet(), now.going())).orElseGet(() -> came.left().orElseThrow());
    }

    /** A surface that has come up to its feet since the last step, faster than they go up: it is on that. */
    private Optional<Going> met(final Fell fell, final double seconds) {
        return around.top(fell.feet(), fell.feet().up() + RISEN, RISEN).filter(found -> {
            final double up = setting.going(found.on(), fell.feet()).up();
            return up > 0 && up >= fell.going().up() && found.high() - fell.feet().up() <= 2 * up * seconds;
        }).map(found -> new Going(new Spot(fell.feet().across(), found.high(), fell.feet().along()),
                new Spot(fell.going().across(), 0, fell.going().along()), found));
    }

    /** {@code come}, just come down on something: how it goes is from now on to that, which may itself be going. */
    private Going onto(final Going come) {
        final Spot goes = setting.going(come.on().on(), come.feet());
        return new Going(come.feet(), come.going().minus(new Spot(goes.across(), 0, goes.along())), come.on());
    }

    private Aloft at(final Fell now, final double yaw, final Aloft before) {
        return new Aloft(new Vec3(now.feet().across(), now.feet().up(), now.feet().along()), yaw,
                new Vec3(now.going().across(), now.going().up(), now.going().along()), before.gear(), 0);
    }

    @Override
    public void dropped() {
        doing = Doing.FALLING;
        going = Optional.empty();
        readied = 0;
    }

    @Override
    public void left() {
        dropped();
        doing = Doing.ON_ITS_JETS;
    }

    @Override
    public Doing doing() {
        return doing;
    }

    @Override
    public boolean afoot() {
        return doing == Doing.ON_ITS_FEET || doing == Doing.CLIMBING;
    }

    @Override
    public double rise(final double across, final double along) {
        final double high = going.map(now -> now.on().high()).orElse(0.0);
        return around.top(new Spot(across, 0, along), high + limits.steps(), 2 * limits.steps())
                .map(found -> found.high() - high).orElse(0.0);
    }

    @Override
    public double strode() {
        return strode;
    }

    /**
     * It as it stands now, for a picture drawn while its steps go on: afoot or not, how far it has walked, and the
     * ground under a foot as what it now stands among has it, which the steps after replace and do not change.
     */
    @Override
    public Optional<Grounding> still() {
        final double high = going.map(now -> now.on().high()).orElse(0.0);
        final Surroundings near = around;
        final double steps = limits.steps();
        return Optional.of(new Still(afoot(), strode, (across, along) -> near.top(new Spot(across, 0, along),
                high + steps, 2 * steps).map(found -> found.high() - high).orElse(0.0)));
    }

    @Override
    public void jumping(final double speed) {
        jumps = speed;
    }

    @Override
    public String name() {
        return "surface moves: the surface read ahead";
    }

    @Override
    public String said() {
        if (doing == Doing.ON_ITS_JETS) {
            return "The one flown is on its jets (F turns them off, and it falls; Ctrl sinks it onto a surface)";
        }
        if (going.isEmpty()) {
            return "The one flown is in free fall (F turns its jets on)";
        }
        final Going now = going.get();
        final List<String> moves = new SurfaceMoves(limits, new Automatic()).available(now).stream()
                .map(Move::name).distinct().toList();
        return "The one flown is on its feet on " + now.on().on().provider() + String.format(Locale.ENGLISH,
                ", %.1f cm high", now.on().high()) + now.under().map(under -> switch (under) {
                    case Going.Under.Across across -> ", striding across onto " + across.striding().onto().on()
                            .provider();
                    case Going.Under.Up up -> ", " + up.climbing().said();
                }).orElse("") + (readied > 0 ? String.format(Locale.ENGLISH, ", gathering a jump, %.0f%%",
                        leap.share(readied) * 100) : "") + System.lineSeparator()
                + "Ahead: " + now.ahead().map(section -> section.said(now.stood())).orElse("not read yet")
                + System.lineSeparator() + "Moves: " + (moves.isEmpty() ? "none" : String.join(", ", moves));
    }

    /** The low-poly bot sits and lies. */
    @Override
    public java.util.Set<com.example.fxsuite.taxonomy.Leaf<?>> holds() {
        return java.util.Set.of(new melons.innocent.physics.existences.Postures.GenericSeated(),
                new melons.innocent.physics.existences.Postures.GenericLying());
    }

    @Override
    public Optional<List<Courier.Placed>> rested(final Rested rested, final double look, final boolean headless) {
        return new BotRested(rested, setting.scale()).drawn(look, headless);
    }

    @Override
    public Optional<Vec3> restedEyes(final Rested rested) {
        return Optional.of(new BotRested(rested, setting.scale()).eyes());
    }

    /** Lying, it is on its back: its face is up, and the crown of its head toward where its place heads. */
    @Override
    public Optional<com.example.fxsuite.vulkan.flight.Gaze> restedGaze(final Rested rested, final double look) {
        return restedEyes(rested).map(eyes -> rested.gaze(eyes, look, rested.lying()));
    }
}
