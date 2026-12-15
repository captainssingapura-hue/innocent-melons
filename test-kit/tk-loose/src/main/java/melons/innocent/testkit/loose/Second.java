package melons.innocent.testkit.loose;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.onfoot.Beside;
import com.example.fxsuite.vulkan.onfoot.Keyed;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.World;
import melons.innocent.core.surface.Facts;
import melons.innocent.core.walk.Bulk;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Stride;
import melons.innocent.core.walk.Walker;
import melons.innocent.core.walk.Walks;
import melons.innocent.core.walk.Wish;
import melons.innocent.core.whole.Asking;
import melons.innocent.core.whole.Dispatcher;
import melons.innocent.core.whole.Given;
import melons.innocent.core.whole.Whole;
import melons.innocent.physics.existences.Movements;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The second figure: a walker of the core's own, stepped by the walking engine from the very same keys as the walk's
 * avatar, which is the old engine's. It is set down beside the avatar at the walk's first step and from then on goes
 * by the core alone: where the two part is where the new engine differs from the old. It is there to be looked at
 * until the new one is trusted, and is asked for by the run.
 *
 * <p>Keys are turned into what a walker is asked here, outside the core: W and S ahead and back, A and D aside,
 * at a run unless Shift is held, Space to jump; and it turns as the avatar turns.
 */
final class Second {

    /** What it is called among the world's things and walkers. */
    static final String NAME = "the second figure";
    /** How far to the avatar's right it is set down, in centimetres. */
    private static final double ASIDE = 150;
    /** How many marks the bar of a gathered jump has when it is full. */
    private static final int BAR = 20;

    private Walker walker = new Walker(NAME);
    private List<Leaf<?>> held = List.of();
    private boolean carrying;
    private List<Walker> beside = List.of();
    private List<Beside> places = List.of();
    private List<Standing> companions = List.of();
    private Leaf<?> gait = new Movements.GenericWalk();
    private final Walks walks = new Walks();
    private Optional<Standing> standing = Optional.empty();
    private Optional<Stride> why = Optional.empty();
    private Wish wish = new Wish();
    private double faced;
    private boolean boxed;

    /**
     * What it is asked at this step: the keys {@code held} and {@code pressed}, and the avatar, whose feet are at
     * {@code feet} and which faces {@code yaw} degrees. At the first asking it is set down beside the avatar.
     */
    void asked(final Set<String> held, final List<String> pressed, final Spot feet, final double yaw) {
        if (standing.isEmpty()) {
            final double way = Math.toRadians(yaw);
            standing = Optional.of(new Standing(feet.plus(new Spot(Math.cos(way), 0, -Math.sin(way)).times(ASIDE)),
                    yaw));
            faced = yaw;
        }
        wish = new Keyed(held, pressed).wish((yaw - faced + 540) % 360 - 180);
        faced = yaw;
        boxed = true;
    }

    /**
     * Set down at {@code feet} facing {@code yaw}, to be the walk's own figure: asked directly from then on
     * ({@link #wished}), and drawn by the walk as its figure and not as a box.
     */
    void set(final Spot feet, final double yaw) {
        standing = Optional.of(new Standing(feet, yaw));
        boxed = false;
        final double way = Math.toRadians(yaw);
        final Spot right = new Spot(Math.cos(way), 0, -Math.sin(way));
        final List<Standing> set = new ArrayList<>();
        final Spot ahead = new Spot(Math.sin(way), 0, Math.cos(way));
        for (final Beside other : places) {
            set.add(new Standing(feet.plus(right.times(other.right())).minus(ahead.times(other.behind())), yaw));
        }
        companions = List.copyOf(set);
    }

    /** What it is asked at the next tick. */
    void wished(final Wish asked) {
        wish = asked;
    }

    /** Whether it is to be drawn as a box: where it is a second figure beside the walk's own. */
    boolean boxed() {
        return boxed;
    }

    /** It is as big as {@code sizes} says, from now on: the sizes of the figure drawn for it. */
    void sized(final Biped sizes) {
        walker = walker.sized(sizes);
    }

    /** It is to leave the ground at so many centimetres a second when it jumps, from now on. */
    void jumping(final double speed) {
        walker = walker.jumping(speed);
    }

    /** It is to stretch its feet so many centimetres off the path of a jump, in the air, from now on. */
    void reaching(final double far) {
        walker = walker.reaching(far);
    }

    /**
     * The jump it is gathering, as a line to write over the picture: a bar of how much of all its legs can give it
     * has; nothing, where it gathers none.
     */
    Optional<String> hint() {
        final double share = standing.map(walks::gathered).orElse(0.0);
        final int marks = (int) Math.round(share * BAR);
        return share > 0 ? Optional.of("JUMP [" + "*".repeat(marks) + ".".repeat(BAR - marks) + "]  LET GO TO LEAP")
                : Optional.empty();
    }

    /** Whether it has been set down yet. */
    boolean set() {
        return standing.isPresent();
    }

    /** Its hands keep hold as {@code kinds} say, besides whatever it has taken up and carries. */
    void holding(final List<Leaf<?>> kinds) {
        held = List.copyOf(kinds);
    }

    /** Whether it carries something it has taken up, in both hands. */
    void carrying(final boolean something) {
        carrying = something;
    }

    /** These walk beside it, the first nearest it, each asked the same, from when it is next set down. */
    void beside(final List<Beside> others) {
        places = List.copyOf(others);
        beside = others.stream().map(other -> new Walker(other.name(), other.sizes()).holding(other.holds()))
                .toList();
    }

    /** How each one beside it stands, the nearest first. */
    List<Standing> companions() {
        return companions;
    }

    /** It and all beside it go by {@code kind} from now on: a walk, or one of the marches. */
    void marching(final Leaf<?> kind) {
        gait = kind;
    }

    /** What its hands keep hold of now, the earliest taken up first. */
    private List<Leaf<?>> holds() {
        final List<Leaf<?>> holds = new ArrayList<>(held);
        if (carrying) {
            holds.add(new Movements.GenericCarry());
        }
        return holds;
    }

    /** A tick of {@code world} with it and all beside it in it, what is {@code asked} of the things done first. */
    Given ticked(final World world, final Asked asked, final Facts facts) {
        Whole whole = new Whole(world.state()).walked(walker.holding(holds()).going(gait), standing.orElseThrow());
        final Map<String, Wish> wishes = new LinkedHashMap<>(Map.of(NAME, wish));
        final boolean accompanied = companions.size() == beside.size();
        for (int place = 0; accompanied && place < beside.size(); place++) {
            whole = whole.walked(beside.get(place).going(gait), companions.get(place));
            wishes.put(beside.get(place).name(), wish);
        }
        final Given given = new Dispatcher(world.core(), walks, facts).ticked(whole, new Asking(asked, wishes));
        if (accompanied) {
            companions = beside.stream().map(other -> given.whole().standings().get(other.name())).toList();
        }
        standing = Optional.of(given.whole().standings().get(NAME));
        why = Optional.ofNullable(given.strides().get(NAME));
        // a turn is asked once, at the step it was made; the rest stands until it is asked otherwise
        wish = new Wish(wish.ahead(), wish.aside(), 0, wish.run(), wish.jump());
        return given;
    }

    /** Taken away, to be set down again beside the avatar at the next step. */
    void again() {
        standing = Optional.empty();
    }

    /** How it stands and goes; nothing, before it is set down. */
    Optional<Standing> standing() {
        return standing;
    }

    /** The whole of it as a box, for drawing. */
    Bulk bulk() {
        return new Bulk(walker);
    }

    /** Where the whole of it stands; nowhere, before it is set down. */
    Optional<Placed> stands() {
        return standing.map(stood -> bulk().stands(stood.feet(), stood.yaw()));
    }

    /** In words, for the walk's window. */
    String said() {
        final String who = boxed ? "The second figure" : "The walker";
        return standing.map(stood -> who + ", by the core: " + (stood.flying()
                ? String.format("flying, gear %d of 5 (%.0f km/h), %.1f m up", stood.gear().ordinal() + 1,
                        stood.gear().hourly(), stood.feet().up() / 100)
                : stood.on().map(on -> "on " + on).orElse("in the air"))
                + String.format(", %.1f m/s", stood.going().length() / 100)
                + stood.hands().warned().stream().map(warned -> System.lineSeparator() + "  " + warned)
                        .collect(Collectors.joining())).orElse("");
    }
}
