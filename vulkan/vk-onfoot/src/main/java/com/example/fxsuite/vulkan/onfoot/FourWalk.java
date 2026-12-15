package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Falling;
import melons.innocent.core.moves.Found;
import melons.innocent.core.moves.FourFooted;
import melons.innocent.core.moves.Long;
import melons.innocent.core.moves.OnFours;
import melons.innocent.core.moves.Pair;
import melons.innocent.core.moves.Paws;
import melons.innocent.core.moves.Reading;
import melons.innocent.core.moves.SurfaceMoves;
import melons.innocent.core.moves.Surroundings;
import melons.innocent.core.moves.Trot;
import melons.innocent.core.subworld.Fell;
import melons.innocent.core.subworld.Walkable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.SortedSet;
import java.util.stream.IntStream;

/**
 * A robot on four legs as a walk engine, which is a figure of its own too: moved by the core's engine for a long body,
 * its feet set down by the core, and drawn as {@link Hound}. W, S, A and D take it ahead, back and sideways, Shift
 * slowly, and the mouse turns it. It has no jets and does not jump: set down in the air it falls.
 */
public final class FourWalk implements WalkEngine {

    /** How fast it walks and trots at full size, in centimetres a second. */
    private static final double WALKS = 130;
    private static final double TROTS = 350;
    private static final double PULL = 981;
    private static final double ROUND = 500;
    private static final double AGAIN = 120;
    /** How high over its feet it is looked at by the camera behind, at full size. */
    private static final double HEAD = 60;
    /** How quickly its back comes to the height and tilt its feet have it, a second. */
    private static final double EASES = 14;

    /** It as it stands after a tick: its body, its height and tilt as they are eased to, and its feet. */
    private record Shown(OnFours on, double high, double tilt, Paws paws) {
    }

    private final Setting setting;
    private Optional<Spot> gathered = Optional.empty();
    private Surroundings around = new Surroundings(List.of(), List.of());
    private Optional<Shown> now = Optional.empty();
    private Optional<Shown> before = Optional.empty();
    private Aloft fell = new Aloft(new Vec3(0, 0, 0), 0, 3);
    private double size = 1;
    private double gone;

    /** A robot going about in {@code setting}, in the air to begin with. */
    public FourWalk(final Setting setting) {
        this.setting = setting;
    }

    @Override
    public Optional<Aloft> walked(final Aloft from, final Step told, final double seconds) {
        if (size != setting.scale()) {
            size = setting.scale();
            dropped();
        }
        final Long body = new Long(size);
        final Spot feet = new Spot(from.feet().x(), from.feet().y(), from.feet().z());
        gather(feet);
        before = now;
        if (now.isEmpty()) {
            return Optional.of(fallen(feet, from, told, body, seconds));
        }
        final OnFours was = now.get().on();
        final OnFours on = new FourFooted(body).stepped(was, wanted(told, was.yaw() + told.turn()), told.turn(), around,
                seconds);
        gone += Math.hypot(on.middle().across() - was.middle().across(), on.middle().along() - was.middle().along());
        // a step is come up and down in a little while, so its back does not jump
        final double share = Math.min(1, EASES * seconds);
        final double tilt = (on.front().high() - on.rear().high()) / body.span();
        now = Optional.of(new Shown(on, now.get().high() + (on.middle().up() - now.get().high()) * share,
                now.get().tilt() + (tilt - now.get().tilt()) * share,
                new Trot(body, around).stepped(now.get().paws(), on, seconds)));
        return Optional.of(at(on.middle(), on.yaw(), on.going(), from));
    }

    private void gather(final Spot feet) {
        if (gathered.isPresent() && gathered.get().minus(feet).length() < AGAIN) {
            return;
        }
        final Spot round = new Spot(ROUND, ROUND, ROUND);
        final SortedSet<String> names = setting.around(new Bounds(feet.minus(round), feet.plus(round))).fine();
        final List<Walkable> surfaces = new ArrayList<>(setting.surfaces());
        surfaces.addAll(setting.within(names));
        around = new Surroundings(surfaces, setting.solids(names));
        gathered = Optional.of(feet);
    }

    private Spot wanted(final Step told, final double yaw) {
        final double turned = Math.toRadians(yaw);
        final double pace = (told.held().contains("SHIFT") ? WALKS : TROTS) * size;
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        return new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0, Math.cos(turned) * ahead
                - Math.sin(turned) * aside).times(pace / Math.max(1, Math.hypot(ahead, aside)));
    }

    private double held(final Step told, final String key) {
        return told.held().contains(key) ? 1 : 0;
    }

    /** A tick in the air: falling still, or come down, each pair of its feet on what is under it. */
    private Aloft fallen(final Spot feet, final Aloft from, final Step told, final Long body, final double seconds) {
        final double yaw = from.yaw() + told.turn();
        final SurfaceMoves.Came came = new Falling(body.limits(), PULL).stepped(new Fell(feet,
                new Spot(0, from.going().y(), 0)), around, seconds);
        came.now().ifPresent(down -> {
            final double high = down.on().high();
            final OnFours level = new OnFours(down.stood(), yaw, new Spot(0, 0, 0), new Pair(high, 0),
                    new Pair(high, 0));
            final OnFours on = new FourFooted(body).held(new OnFours(level.middle(), yaw, level.going(),
                    new Pair(under(level, body.span() / 2, high), 0),
                    new Pair(under(level, -body.span() / 2, high), 0)),
                    level.middle(), yaw, new Reading(around, body.limits())).orElse(level);
            now = Optional.of(new Shown(on, on.middle().up(), (on.front().high() - on.rear().high()) / body.span(),
                    new Trot(body, around).set(on)));
            before = now;
        });
        fell = came.now().map(down -> at(down.stood(), yaw, new Spot(0, 0, 0), from))
                .orElseGet(() -> at(came.left().orElseThrow().feet(), yaw, came.left().get().going(), from));
        return fell;
    }

    /** How high the ground is so far toward its front, a slope's rise or so off {@code high}. */
    private double under(final OnFours on, final double far, final double high) {
        return around.top(on.middle().plus(on.facing().times(far)), high + Math.abs(far), 2 * Math.abs(far))
                .map(Found::high).orElse(high);
    }

    private Aloft at(final Spot feet, final double yaw, final Spot going, final Aloft from) {
        return new Aloft(new Vec3(feet.across(), feet.up(), feet.along()), yaw,
                new Vec3(going.across(), going.up(), going.along()), from.gear(), 0);
    }

    @Override
    public Optional<List<Courier.Placed>> drawn(final double blend, final boolean headless) {
        return Optional.of(new Hound(size).held(stood(blend), headless));
    }

    @Override
    public Optional<Vec3> eyes(final double blend) {
        return Optional.of(new Hound(size).eyes(stood(blend)));
    }

    @Override
    public OptionalDouble head() {
        return OptionalDouble.of(HEAD * size);
    }

    /** How it stands between its last two ticks; in the air, level with its legs hanging. */
    private Hound.Stood stood(final double blend) {
        if (now.isEmpty() || before.isEmpty()) {
            final OnFours level = new OnFours(new Spot(fell.feet().x(), fell.feet().y(), fell.feet().z()), fell.yaw(),
                    new Spot(0, 0, 0), new Pair(fell.feet().y(), 0), new Pair(fell.feet().y(), 0));
            return stood(level.middle(), level.yaw(), 0, new Trot(new Long(size), new Surroundings(List.of(),
                    List.of())).set(level).feet().stream().map(Paws.Paw::at).toList());
        }
        final Shown is = now.get();
        final Shown was = before.get();
        final Spot middle = between(was.on().middle(), is.on().middle(), blend);
        return stood(new Spot(middle.across(), was.high() + (is.high() - was.high()) * blend, middle.along()),
                was.on().yaw() + ((is.on().yaw() - was.on().yaw() + 540) % 360 - 180) * blend,
                was.tilt() + (is.tilt() - was.tilt()) * blend, IntStream.range(0, is.paws().feet().size())
                        .mapToObj(foot -> between(was.paws().feet().get(foot).at(), is.paws().feet().get(foot).at(),
                                blend)).toList());
    }

    private Hound.Stood stood(final Spot middle, final double yaw, final double tilt, final List<Spot> feet) {
        final double round = Math.toRadians(yaw);
        final Vec3 forward = new Vec3(Math.sin(round), tilt, Math.cos(round)).unit();
        final Vec3 right = new Vec3(Math.cos(round), 0, -Math.sin(round));
        return new Hound.Stood(new Vec3(middle.across(), middle.up(), middle.along()), right, forward.cross(right),
                forward, feet.stream().map(foot -> new Vec3(foot.across(), foot.up(), foot.along())).toList());
    }

    private Spot between(final Spot was, final Spot is, final double blend) {
        return was.plus(is.minus(was).times(blend));
    }

    @Override
    public void dropped() {
        now = Optional.empty();
        before = Optional.empty();
    }

    @Override
    public void left() {
        dropped();
    }

    @Override
    public Doing doing() {
        return now.isPresent() ? Doing.ON_ITS_FEET : Doing.FALLING;
    }

    @Override
    public boolean afoot() {
        return now.isPresent();
    }

    @Override
    public double rise(final double across, final double along) {
        return 0;
    }

    @Override
    public double strode() {
        return gone;
    }

    @Override
    public void jumping(final double speed) {
        // it does not jump
    }

    @Override
    public String name() {
        return "surface moves, on four legs";
    }

    @Override
    public String said() {
        if (now.isEmpty()) {
            return "The four-legged robot is falling";
        }
        final OnFours on = now.get().on();
        final Long body = new Long(size);
        final Spot front = on.along(body.span() / 2, body.span());
        final Reading reading = new Reading(around, body.limits());
        final String ahead = reading.footed(front, on.front().high(), on.facing())
                .map(found -> reading.read(front, found, on.facing(), 2 * body.span()).said(front))
                .orElse("its front feet over a gap");
        return String.format(Locale.ENGLISH, "The four-legged robot is on its feet, its front %.1f cm high and its rear"
                + " %.1f, going %.1f m a second", on.front().high(), on.rear().high(), on.going().length() / 100)
                + System.lineSeparator() + "Ahead of its front feet: " + ahead;
    }
}
