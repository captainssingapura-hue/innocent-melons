package melons.innocent.core.moves;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Hovering;
import melons.innocent.core.subworld.Quadcopter;
import melons.innocent.core.subworld.Room;
import melons.innocent.core.subworld.Rotors;

import java.util.Optional;

/**
 * What picks the engine for a robot dog with folding propellers, and nothing more: {@link FourFooted} on its feet and
 * falling, {@link Quadcopter} once its arms are out. Asked to, it spreads its arms if there is room, standing still
 * where it stands and falling on where it falls, and is then held up by them; asked again it stops them and falls.
 * Sunk onto a surface that would bear both its pairs of feet it lands, and folds them as it stands; onto any other it
 * does not sink.
 *
 * @param body what it is on its feet
 * @param size how big it is, of full size
 * @param pull how hard the place pulls, in centimetres a second each second
 */
public record FoldingDrone(Long body, double size, double pull) {

    /** How many gears it has, how much of its speed it goes at gently, and how fast it climbs and sinks. */
    private static final int GEARS = 3;
    private static final double GENTLY = 0.25;
    private static final double LIFTS = 400;
    /** How fast it comes down onto something, how much faster for each centimetre over it, and how far it looks. */
    private static final double SETTLES = 60;
    private static final double SOONER = 2;
    private static final double LOOKS = 200;
    /** How high it keeps over what is under it unless it is sinking, and how much lower its drawn-up legs may pass. */
    private static final double OVER = 40;
    private static final double LEGS = 25;
    /** How far under everything what bars it is counted from, for it to be barred by all it is in. */
    private static final double BELOW = 1e7;
    /** How fast it is to be going down to be coming down onto something. */
    private static final double DOWN = 1;

    /**
     * What it is asked in a tick.
     *
     * @param walks  how it is wanted to go on its feet, in centimetres a second
     * @param flies  the way it is wanted to fly over the ground, no more than one long
     * @param lifts  one to climb, less one to sink, nothing to keep its height
     * @param turn   by how many degrees it is turned
     * @param gently whether it flies gently
     * @param shifts one for a gear faster, less one for one slower, or nothing
     * @param flips  whether its propellers are asked on, where they are off, and off where they are on
     */
    public record Asked(Spot walks, Spot flies, double lifts, double turn, boolean gently, int shifts,
                        boolean flips) {
    }

    /** How fast it goes in gear {@code gear}, in centimetres a second. */
    public double speed(final int gear) {
        return switch (gear) {
            case 0 -> 10 / 0.036;
            case 1 -> 30 / 0.036;
            default -> 60 / 0.036;
        };
    }

    /** {@code now} a tick later, asked so, in {@code around}. */
    public Folding stepped(final Folding now, final Asked asked, final Surroundings around, final double seconds) {
        final int gear = Math.clamp(now.gear() + (now.flying() ? asked.shifts() : 0), 0, GEARS - 1);
        final Folding flipped = asked.flips() ? flipped(now, around) : now;
        final Arms arms = flipped.arms().stepped(seconds);
        final Folding is = new Folding(flipped.on(), flipped.air(), arms, gear, flipped.cramped());
        if (is.flying()) {
            return flown(is, asked, around, seconds);
        }
        if (arms.spread() && arms.out()) {
            final Hovering begins = begins(is.on());
            return rotors().fit(room(around), begins)
                    ? flown(new Folding(is.on(), Optional.of(begins), arms, gear, false), asked, around, seconds)
                    : new Folding(is.on(), Optional.empty(), arms.to(false), gear, true);
        }
        return walked(is, asked, around, seconds);
    }

    /** Set down in the air at {@code feet} facing {@code yaw} and going so, its arms folded: it falls. */
    public Folding dropped(final Spot feet, final double yaw, final Spot going, final Surroundings around) {
        return new Folding(new FourFooted(body, pull).dropped(feet, yaw, going, around));
    }

    /** {@code falling} taken up by its propellers as {@code air} has it, its arms out, if there is room for them. */
    public Folding taken(final Folding falling, final Hovering air, final Surroundings around) {
        return rotors().fit(room(around), air)
                ? new Folding(falling.on(), Optional.of(air), new Arms(1, true), falling.gear(), false) : falling;
    }

    /** Its propellers asked on, if there is room for them, or off. */
    private Folding flipped(final Folding now, final Surroundings around) {
        if (now.flying()) {
            final OnFours falls = new FourFooted(body, pull).dropped(now.feet(), now.yaw(), now.going(), around);
            return new Folding(falls, Optional.empty(), now.arms().to(false), now.gear(), false);
        }
        final boolean out = !now.arms().spread() && rotors().fit(room(around), begins(now.on()));
        return new Folding(now.on(), Optional.empty(), now.arms().to(out), now.gear(), !now.arms().spread() && !out);
    }

    /** On its feet or falling: standing while its arms go out, and going nowhere its arms, folding, do not fit. */
    private Folding walked(final Folding now, final Asked asked, final Surroundings around, final double seconds) {
        final FourFooted feet = new FourFooted(body, pull);
        final Spot still = new Spot(0, 0, 0);
        final boolean stands = now.arms().spread();
        OnFours next = feet.stepped(now.on(), stands ? still : asked.walks(), stands ? 0 : asked.turn(), around,
                seconds);
        if (!stands && now.arms().far() > 0 && !next.falling() && !rotors().fit(room(around), begins(next))
                && rotors().fit(room(around), begins(now.on()))) {
            next = feet.stepped(now.on(), still, 0, around, seconds);
        }
        return new Folding(next, Optional.empty(), now.arms(), now.gear(), now.cramped());
    }

    /** It as its propellers take it up from its feet or a fall: leaning as its body was. */
    private Hovering begins(final OnFours on) {
        final Spot along = on.facing().times(body.span()).plus(new Spot(0, on.front().high() - on.rear().high(), 0));
        final double round = Math.toRadians(on.yaw());
        return new Hovering(on.middle(), on.yaw(), new Folding(on).going(),
                along.cross(new Spot(Math.cos(round), 0, -Math.sin(round))).unit());
    }

    /** A tick of flying, ended on its feet where it has come down onto what bears it. */
    private Folding flown(final Folding now, final Asked asked, final Surroundings around, final double seconds) {
        final Hovering was = now.air().orElseThrow();
        final double pace = speed(now.gear()) * (asked.gently() ? GENTLY : 1);
        final double over = under(was.feet(), was.yaw(), around, LOOKS).map(top -> was.feet().up() - top)
                .orElse(LOOKS);
        final Spot level = asked.flies().times(pace);
        final Hovering next = new Quadcopter(rotors()).flown(was, new Spot(level.across(),
                lifted(asked, over), level.along()), asked.turn(), room(around), pull, seconds);
        final double sunk = Math.max(0, was.feet().up() - next.feet().up());
        final Optional<Double> top = next.going().up() > -DOWN ? Optional.empty()
                : under(new Spot(next.feet().across(), was.feet().up(), next.feet().along()), next.yaw(), around, sunk);
        if (top.isEmpty()) {
            return new Folding(now.on(), Optional.of(next), now.arms(), now.gear(), false);
        }
        final Optional<OnFours> landed = landed(next, top.get(), around);
        if (landed.isPresent()) {
            return new Folding(landed.get(), Optional.empty(), now.arms().to(false), now.gear(), false);
        }
        // not a place to stand: it sinks no further
        final Spot feet = new Spot(next.feet().across(), Math.max(next.feet().up(), Math.min(top.get(),
                was.feet().up())), next.feet().along());
        return new Folding(now.on(), Optional.of(new Hovering(feet, next.yaw(), new Spot(next.going().across(), 0,
                next.going().along()), next.up())), now.arms(), now.gear(), false);
    }

    /** How fast it is wanted to go up, being so far {@code over} what is under it. */
    private double lifted(final Asked asked, final double over) {
        if (asked.lifts() < 0) {
            return over < LOOKS ? Math.max(-LIFTS, -SETTLES - SOONER * Math.max(0, over)) : -LIFTS;
        }
        final double keeps = Math.max(0, OVER * size - over) * SOONER;
        return Math.max(asked.lifts() * LIFTS, Math.min(LIFTS, keeps));
    }

    /** The highest thing to stand on under its middle or either end, no more than {@code reach} under its feet. */
    private Optional<Double> under(final Spot feet, final double yaw, final Surroundings around, final double reach) {
        final double legs = LEGS * size;
        Optional<Double> best = Optional.empty();
        for (final double far : new double[] {0, 0.5, -0.5}) {
            final Optional<Double> top = around.top(end(feet, yaw, far), feet.up() + legs, legs + reach)
                    .map(Found::high);
            best = top.isPresent() && (best.isEmpty() || top.get() > best.get()) ? top : best;
        }
        return best;
    }

    private Spot end(final Spot feet, final double yaw, final double far) {
        final double round = Math.toRadians(yaw);
        return feet.plus(new Spot(Math.sin(round), 0, Math.cos(round)).times(far * body.span()));
    }

    /** It on its feet, come down to {@code top}, if what is under it bears both its pairs and is not too steep. */
    private Optional<OnFours> landed(final Hovering next, final double top, final Surroundings around) {
        final double legs = LEGS * size;
        final Optional<Found> front = around.top(end(next.feet(), next.yaw(), 0.5), top, 2 * legs);
        final Optional<Found> rear = around.top(end(next.feet(), next.yaw(), -0.5), top, 2 * legs);
        if (front.isEmpty() || rear.isEmpty()
                || Math.abs(front.get().high() - rear.get().high()) > body.limits().steep() * body.span()) {
            return Optional.empty();
        }
        final Spot level = new Spot(next.going().across(), 0, next.going().along());
        final OnFours on = new OnFours(next.feet(), next.yaw(), level, new Pair(front.get().high(), 0),
                new Pair(rear.get().high(), 0));
        return new FourFooted(body, pull).placed(on, new Spot(next.feet().across(), top, next.feet().along()),
                next.yaw(), on.facing(), new Reading(around, body.limits()))
                .filter(there -> there.front().held() && there.rear().held());
    }

    private Rotors rotors() {
        return new Rotors(size);
    }

    private Room room(final Surroundings around) {
        return box -> around.clear(box, new Spot(0, -BELOW, 0), 0, 0);
    }
}
