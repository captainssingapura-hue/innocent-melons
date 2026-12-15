package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.FourFooted;
import melons.innocent.core.moves.Long;
import melons.innocent.core.moves.OnFours;
import melons.innocent.core.moves.Paws;
import melons.innocent.core.moves.Reading;
import melons.innocent.core.moves.Surroundings;
import melons.innocent.core.moves.Trot;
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
    /** As it last was, for it to be drawn so between being taken up and set down. */
    private Optional<Shown> last = Optional.empty();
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
            now = Optional.of(aloft(feet, from, body));
            before = now;
        }
        final OnFours was = now.get().on();
        final OnFours on = new FourFooted(body, PULL).stepped(was, wanted(told, was.yaw() + told.turn()),
                told.turn(), around, seconds);
        gone += Math.hypot(on.middle().across() - was.middle().across(), on.middle().along() - was.middle().along());
        // a step is come up and down in a little while, so its back does not jump
        final double share = Math.min(1, EASES * seconds);
        final double down = on.falling() ? 1 : share;
        final double tilt = (on.front().high() - on.rear().high()) / body.span();
        now = Optional.of(new Shown(on, now.get().high() + (on.middle().up() - now.get().high()) * down,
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

    /** Set down in the air where {@code from} has it: level, both its ends falling. */
    private Shown aloft(final Spot feet, final Aloft from, final Long body) {
        final OnFours on = new FourFooted(body, PULL).dropped(feet, from.yaw(), new Spot(from.going().x(),
                from.going().y(), from.going().z()), around);
        return new Shown(on, on.middle().up(), (on.front().high() - on.rear().high()) / body.span(),
                new Trot(body, around).set(on));
    }

    private Aloft at(final Spot feet, final double yaw, final Spot going, final Aloft from) {
        return new Aloft(new Vec3(feet.across(), feet.up(), feet.along()), yaw,
                new Vec3(going.across(), going.up(), going.along()), from.gear(), 0);
    }

    @Override
    public Optional<List<Courier.Placed>> drawn(final double blend, final boolean headless) {
        return now.or(() -> last).map(shown -> new Hound(size).held(stood(blend), headless));
    }

    @Override
    public Optional<Vec3> eyes(final double blend) {
        return now.or(() -> last).map(shown -> new Hound(size).eyes(stood(blend)));
    }

    @Override
    public OptionalDouble head() {
        return OptionalDouble.of(HEAD * size);
    }

    /** How it stands between its last two ticks. */
    private Hound.Stood stood(final double blend) {
        final Shown is = now.or(() -> last).orElseThrow();
        final Shown was = before.or(() -> last).orElseThrow();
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
        last = now.or(() -> last);
        now = Optional.empty();
        before = Optional.empty();
    }

    @Override
    public void left() {
        dropped();
    }

    @Override
    public Doing doing() {
        return now.filter(shown -> !shown.on().falling()).isPresent() ? Doing.ON_ITS_FEET : Doing.FALLING;
    }

    @Override
    public boolean afoot() {
        return doing() == Doing.ON_ITS_FEET;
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
        if (doing() == Doing.FALLING) {
            return "The four-legged robot is falling";
        }
        final OnFours on = now.get().on();
        final Long body = new Long(size);
        final Spot front = on.along(body.span() / 2, body.span());
        final Reading reading = new Reading(around, body.limits());
        final String ahead = reading.footed(front, on.front().high(), on.facing())
                .map(found -> reading.read(front, found, on.facing(), 2 * body.span()).said(front))
                .orElse(on.front().held() ? "its front feet over a gap" : "its front out past an edge");
        return String.format(Locale.ENGLISH, "The four-legged robot is on its feet, its front %.1f cm high and its rear"
                + " %.1f, going %.1f m a second", on.front().high(), on.rear().high(), on.going().length() / 100)
                + System.lineSeparator() + "Ahead of its front feet: " + ahead;
    }
}
