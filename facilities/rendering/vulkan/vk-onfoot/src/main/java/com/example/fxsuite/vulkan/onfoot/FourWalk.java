package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Grounding;
import com.example.fxsuite.vulkan.flight.Still;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Arms;
import melons.innocent.core.moves.Folding;
import melons.innocent.core.moves.FoldingDrone;
import melons.innocent.core.moves.Found;
import melons.innocent.core.moves.Long;
import melons.innocent.core.moves.OnFours;
import melons.innocent.core.moves.Pair;
import melons.innocent.core.moves.Reading;
import melons.innocent.core.moves.Surroundings;
import melons.innocent.core.subworld.Hovering;
import melons.innocent.core.subworld.Rotors;
import melons.innocent.core.subworld.Walkable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * A robot dog as a walk engine, which is a figure of its own too: moved by the core's engines for a long body on its
 * feet and for one held up by its propellers, its feet set down by the core, and drawn as {@link Hound}. W, S, A and D
 * take it ahead, back and sideways, Shift slowly, and the mouse turns it. F spreads its propellers, and in the air
 * stops them; on them Space climbs and Control sinks, till it lands. It does not jump: set down in the air it falls.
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

    private final Setting setting;
    private Optional<Spot> gathered = Optional.empty();
    private long changed;
    private Surroundings around = new Surroundings(List.of(), List.of());
    private Optional<Folding> now = Optional.empty();
    /** As it is drawn after the last tick and the one before: kept while it is taken up. */
    private Optional<Posed> posed = Optional.empty();
    private Optional<Posed> before = Optional.empty();
    private double size = 1;
    private double gone;
    /** Whether it falls when it is next set down in the air, or flies. */
    private boolean falls;

    /** A robot going about in {@code setting}, in the air to begin with. */
    public FourWalk(final Setting setting) {
        this.setting = setting;
    }

    @Override
    public Optional<Aloft> walked(final Aloft from, final Step told, final double seconds) {
        if (size != setting.scale()) {
            size = setting.scale();
            falls = now.map(is -> !is.flying()).orElse(falls);
            now = Optional.empty();
        }
        final Long body = new Long(size);
        final Spot feet = new Spot(from.feet().x(), from.feet().y(), from.feet().z());
        gather(feet);
        if (now.isEmpty()) {
            now = Optional.of(aloft(feet, from));
            posed = now.map(is -> new Posed(is, body, around));
        }
        final Folding was = now.get();
        final Folding is = drone().stepped(was, asked(told, was.yaw() + told.turn()), around, seconds);
        if (!is.flying()) {
            gone += Math.hypot(is.feet().across() - was.feet().across(), is.feet().along() - was.feet().along());
        }
        before = posed;
        posed = posed.map(drawn -> drawn.stepped(is, body, around, seconds));
        now = Optional.of(is);
        final Spot going = is.going();
        return Optional.of(new Aloft(new Vec3(is.feet().across(), is.feet().up(), is.feet().along()), is.yaw(),
                new Vec3(going.across(), going.up(), going.along()), from.gear(), 0));
    }

    @Override
    public Optional<Walkable> bearer() {
        return now.filter(is -> !is.flying() && !is.on().falling()).flatMap(is -> Stream.of(is.on().front(), is.on()
                .rear()).filter(Pair::held).findFirst().flatMap(held -> {
                    final double half = new Long(size).span() / 2;
                    final Spot spot = is.on().along(held == is.on().front() ? half : -half, 2 * half);
                    return around.top(spot, held.high() + 1, 2).map(Found::on);
                }));
    }

    @Override
    public void carried(final Carried by) {
        now = now.map(is -> is.carried(by));
        posed = posed.map(is -> is.carried(by));
        before = before.map(is -> is.carried(by));
        now.ifPresent(is -> gather(is.feet()));
    }

    private FoldingDrone drone() {
        return new FoldingDrone(new Long(size), size, PULL);
    }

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

    private FoldingDrone.Asked asked(final Step told, final double yaw) {
        final double pace = (gently(told) ? WALKS : TROTS) * size;
        final int shifts = !gently(told) ? 0 : told.pressed().contains("UP") ? 1 : told.pressed().contains("DOWN")
                ? -1 : 0;
        return new FoldingDrone.Asked(wanted(told, yaw, pace), wanted(told, yaw, 1),
                held(told, "SPACE") - held(told, "CONTROL"), told.turn(), gently(told), shifts, told.flies());
    }

    private boolean gently(final Step told) {
        return told.held().contains("SHIFT") || told.pressed().contains("SHIFT");
    }

    private Spot wanted(final Step told, final double yaw, final double pace) {
        final double turned = Math.toRadians(yaw);
        final double ahead = held(told, "W") - held(told, "S");
        final double aside = held(told, "D") - held(told, "A");
        return new Spot(Math.sin(turned) * ahead + Math.cos(turned) * aside, 0, Math.cos(turned) * ahead
                - Math.sin(turned) * aside).times(pace / Math.max(1, Math.hypot(ahead, aside)));
    }

    private double held(final Step told, final String key) {
        return told.held().contains(key) ? 1 : 0;
    }

    /** Set down in the air where {@code from} has it: both its ends falling, or flying, where it is to and can. */
    private Folding aloft(final Spot feet, final Aloft from) {
        final Spot going = new Spot(from.going().x(), from.going().y(), from.going().z());
        final Folding falling = drone().dropped(feet, from.yaw(), going, around);
        return falls ? falling : drone().taken(falling, new Hovering(feet, from.yaw(), going, new Spot(0, 1, 0)),
                around);
    }

    @Override
    public Optional<List<Courier.Placed>> drawn(final double blend, final boolean headless) {
        return stood(blend).map(stood -> new Hound(size).held(stood, headless));
    }

    @Override
    public Optional<Vec3> eyes(final double blend) {
        return stood(blend).map(stood -> new Hound(size).eyes(stood));
    }

    @Override
    public OptionalDouble head() {
        return OptionalDouble.of(HEAD * size);
    }

    /** How it stands between its last two ticks. */
    private Optional<Hound.Stood> stood(final double blend) {
        return posed.map(is -> is.stood(before.orElse(is), blend, size));
    }

    @Override
    public void dropped() {
        now = Optional.empty();
        falls = true;
    }

    @Override
    public void left() {
        now = Optional.empty();
        falls = false;
    }

    @Override
    public Doing doing() {
        return now.filter(Folding::flying).isPresent() ? Doing.ON_ITS_JETS
                : now.filter(is -> !is.on().falling()).isPresent() ? Doing.ON_ITS_FEET : Doing.FALLING;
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

    /** It as it stands now, for a picture drawn while its steps go on: afoot or not, and how far it has gone. */
    @Override
    public Optional<Grounding> still() {
        return Optional.of(new Still(afoot(), gone, (across, along) -> 0));
    }

    /** Three boxes along it, each as wide as it is, for as it is turned it is in no one upright box. */
    @Override
    public Optional<List<Bounds>> bodies() {
        final Long body = new Long(size);
        final double half = body.limits().figure().wide() / 2;
        final double end = body.span() / 2 + body.nose() - half;
        return now.map(is -> DoubleStream.of(-end, 0, end).mapToObj(far -> {
            final double turned = Math.toRadians(is.yaw());
            final Spot middle = is.feet().plus(new Spot(Math.sin(turned) * far, 0, Math.cos(turned) * far));
            return new Bounds(middle.minus(new Spot(half, 0, half)),
                    middle.plus(new Spot(half, body.limits().figure().tall(), half)));
        }).toList());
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
        final String room = now.filter(Folding::cramped).map(is -> "No room to spread its propellers: "
                + String.join(", ", barring(is)) + System.lineSeparator()).orElse("");
        return room + switch (doing()) {
            case ON_ITS_JETS -> now.map(is -> String.format(Locale.ENGLISH, "The robot dog is flying, %.1f m high,"
                    + " going %.0f km an hour of the %.0f of its gear, leaning %.0f degrees", is.feet().up() / 100,
                    is.going().length() * 0.036, drone().speed(is.gear()) * 0.036, is.air().orElseThrow().leans()))
                    .orElse("");
            case ON_ITS_FEET, CLIMBING -> afoot(now.orElseThrow().on());
            case FALLING -> "The robot dog is falling";
        };
    }

    /** What its propellers would be in, spread where it is. */
    private SortedSet<String> barring(final Folding is) {
        final SortedSet<String> names = new TreeSet<>();
        new Rotors(size).boxes(new Hovering(is.feet(), is.yaw(), is.going(), new Spot(0, 1, 0)))
                .forEach(box -> names.addAll(setting.barring(box)));
        return names;
    }

    private String afoot(final OnFours on) {
        final Long body = new Long(size);
        final Spot front = on.along(body.span() / 2, body.span());
        final Reading reading = new Reading(around, body.limits());
        final String ahead = reading.footed(front, on.front().high(), on.facing())
                .map(found -> reading.read(front, found, on.facing(), 2 * body.span()).said(front))
                .orElse(on.front().held() ? "its front feet over a gap" : "its front out past an edge");
        return String.format(Locale.ENGLISH, "The robot dog is on its feet, its front %.1f cm high and its rear"
                + " %.1f, going %.1f m a second", on.front().high(), on.rear().high(), on.going().length() / 100)
                + System.lineSeparator() + "Ahead of its front feet: " + ahead;
    }

    /** The robot dog sits on its haunches and lies on its belly. */
    @Override
    public java.util.Set<com.example.fxsuite.taxonomy.Leaf<?>> holds() {
        return java.util.Set.of(new melons.innocent.physics.existences.Postures.GenericSeated(),
                new melons.innocent.physics.existences.Postures.GenericLying());
    }

    @Override
    public Optional<List<Courier.Placed>> rested(final Rested rested, final double look, final boolean headless) {
        return Optional.of(new HoundRested(rested, size).drawn(headless));
    }

    @Override
    public Optional<Vec3> restedEyes(final Rested rested) {
        return Optional.of(new HoundRested(rested, size).eyes());
    }
}
