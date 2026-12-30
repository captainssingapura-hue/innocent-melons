package melons.innocent.core.offroad;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Disc;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Rotary;

import java.util.List;
import java.util.Optional;

/**
 * A gyroplane flown, while a tick of it is worked out: what its rotor, its propeller and its tail push it with, and
 * whoever flies it, who leans the rotor to keep it level and to turn it. What is asked is the same as of anything on
 * wheels. The throttle takes it along the ground and up; let go in the air, it is held as high as it is; the brake
 * brings it down gently, and brakes it once it is on its wheels; steered, it banks into the bend asked.
 *
 * <p>Before it rolls its engine turns its rotor, held by its brakes: slower than that its rotor would not lift it.
 *
 * <p>It is a body as free as any, held up by nothing but what is worked out here. For one tick only, by one thread.
 */
final class Flying {

    /** How much of its power holds it level, about, and how much more for each metre a second it sinks. */
    private static final double LEVEL = 0.6;
    private static final double CATCHES = 0.35;
    /** How fast it is let come down, and how much slower than its best it climbs and comes down, in metres a second. */
    private static final double DOWN = 2.5;
    private static final double SLOWER = 3;
    /** How far its nose is up as it gathers speed on the ground; and in the air, for each metre a second too fast. */
    private static final double NOSE = 0.08;
    private static final double FASTER = 0.03;
    private static final double PITCHES = 0.2;
    private static final double BANKS = 0.55;
    /** How quickly it is brought to what is wanted, and how fast its rotor is leant for it, a second. */
    private static final double QUICK = 2.5;
    private static final double LEANS = 1.5;
    /** How hard its engine turns its rotor before it rolls, and its brake stops that, in newton metres. */
    private static final double READIES = 1_000;
    private static final double STOPS = 250;
    /** From how much of that speed it is let roll. */
    private static final double ROLLS = 0.75;
    /** How hard it is let be pushed across on its wheels, as a share of its weight. */
    private static final double GENTLE = 0.15;
    /** How much the tail is pushed for each radian it is askew, how far that is before it is no more, and turned. */
    private static final double TAIL = 3;
    private static final double ASKEW = 0.35;
    private static final double RUDDER = 0.3;
    /** How fast what the propeller blows goes by the tail, for each newton at the square of it. */
    private static final double BLOWN = 0.36;
    /** How fast it goes when a propeller with no engine told of pushes no more. */
    private static final double SCREWS = 70;
    /** How much slower than its engine its propeller turns. */
    private static final double GEARED = 0.41;
    /** Leaning over further than this, nobody flies it any more. */
    private static final double LOST = 0.5;
    private final Build build;
    private final Rotary by;
    private final Disc disc;
    private final double pull;
    private Rotor rotor;

    /** How it is turned in the air: the ways it goes by, how far its nose is up and it banks to its right. */
    private record Lie(Spot ahead, Spot over, Spot right, double nose, double banks, double fast) {
    }

    Flying(final Build build, final Rotary by, final Rotor rotor, final double pull) {
        this.build = build;
        this.by = by;
        this.disc = new Disc(new Blades(by.reach(), by.blade(), by.pitch()), Build.AIR);
        this.rotor = rotor;
        this.pull = pull;
    }

    Rotor rotor() {
        return rotor;
    }

    private Lie lie(final Body body) {
        final Spot ahead = body.way(new Spot(0, 0, 1));
        final Spot over = body.way(new Spot(0, 1, 0));
        final Spot right = body.way(new Spot(1, 0, 0));
        return new Lie(ahead, over, right, Math.asin(Math.clamp(ahead.up(), -1, 1)), Math.atan2(-right.up(), over
                .up()), body.goes().dot(ahead));
    }

    private boolean aloft(final List<Rolling> wheels) {
        return wheels.stream().noneMatch(wheel -> wheel.wheel().stands());
    }

    private boolean waits(final Asked asked) {
        return asked.drive() > 0 && rotor.turns() < ROLLS * by.readied();
    }

    /**
     * What its wheels are told of what is {@code asked}: held, till its rotor turns fast enough; and steered no harder
     * than what stands so high on them stays up for, its rotor taking the weight off them.
     */
    Asked eased(final Asked asked, final Body body, final List<Rolling> wheels) {
        final double fast = Math.max(1, body.goes().length());
        final double most = Math.min(1, Math.atan(GENTLE * pull * build.wheelbase() / (fast * fast)) / build.lock());
        return new Asked(0, waits(asked) && !aloft(wheels) ? 1 : asked.brake(), Math.clamp(asked.steer(), -most, most),
                asked.handbrake());
    }

    /**
     * Pushed for a step of {@code seconds} by all it flies by, as {@code asked}; its engine then, which is
     * {@code through}.
     */
    Optional<Drivetrain> flown(final Body body, final List<Rolling> wheels, final Asked asked,
                               final Optional<Drivetrain> through, final double seconds) {
        final Lie lie = lie(body);
        final boolean aloft = aloft(wheels);
        final boolean held = lie.over().up() > LOST;
        final double open = held ? throttle(body, asked, aloft) : 0;
        final Optional<Drivetrain.Given> given = through.map(engine -> engine.turned(new Drivetrain.Rims(lie.fast(), 0,
                0, 0, build.mass(), 0), open, seconds));
        final double pushes = given.map(Drivetrain.Given::pushes).orElseGet(() -> open * build.power().most() * build
                .mass() * Math.max(0, 1 - lie.fast() / SCREWS));
        final Spot from = by.pushed().minus(build.middle());
        body.pushed(lie.ahead().times(pushes), body.out(from));
        final double bends = lie.fast() * Math.abs(lie.fast()) * Math.tan(asked.steer() * build.lock()) / build
                .wheelbase();
        final double banks = aloft ? Math.clamp(Math.atan(bends / pull), -BANKS, BANKS) : 0;
        final double lifted = tail(body, lie, pushes, aloft ? pull * Math.tan(lie.banks()) / Math.max(10, lie.fast())
                : Double.NaN);
        final double nose = nose(lie, asked, aloft);
        final Disc.Lift was = disc.lift(body.goes(hub(body)), faces(lie), rotor.turns());
        if (held) {
            leant(body, lie, new double[] {nose, banks}, was.lifts(), pushes * from.up() + lifted, seconds);
        }
        final Disc.Lift lift = disc.lift(body.goes(hub(body)), faces(lie), rotor.turns());
        rotored(body, lie, lift);
        turned(lift, asked, aloft, lie, given.map(one -> one.next().rpm()).orElse(0.0), seconds);
        return given.map(Drivetrain.Given::next);
    }

    private double throttle(final Body body, final Asked asked, final boolean aloft) {
        final double open = Math.max(0, asked.drive());
        if (!aloft) {
            return waits(asked) ? 0 : open;
        }
        final double level = Math.clamp(LEVEL - CATCHES * (body.goes().up() + DOWN * asked.brake()), 0, 1);
        return Math.max(level, open);
    }

    /** How far its nose is to be up: on the ground a little, to gather speed; in the air by how fast it goes. */
    private double nose(final Lie lie, final Asked asked, final boolean aloft) {
        if (!aloft) {
            return asked.drive() > 0 ? NOSE : 0;
        }
        final double best = by.cruise() - SLOWER * Math.max(Math.max(0, asked.drive()), asked.brake());
        return Math.clamp(FASTER * (lie.fast() - best), -PITCHES, PITCHES);
    }

    private Spot hub(final Body body) {
        return body.out(by.hub().minus(build.middle()));
    }

    /** Which way its rotor faces, leant as it is. */
    private Spot faces(final Lie lie) {
        return lie.over().times(Math.cos(rotor.back()) * Math.cos(rotor.aside())).minus(lie.ahead().times(Math.sin(
                rotor.back()))).plus(lie.right().times(Math.sin(rotor.aside()))).unit();
    }

    /**
     * Its rotor leant so that what it {@code lifts} with, going by its middle of mass to one side or the other, brings
     * its nose and its bank to {@code wants}; what else noses it down is so much more to lean back for.
     */
    private void leant(final Body body, final Lie lie, final double[] wants, final double lifts, final double noses,
                       final double seconds) {
        final Spot arm = by.hub().minus(build.middle());
        final double level = Math.atan2(-arm.along(), arm.up());
        final double hard = Math.max(lifts, 0.1 * build.mass() * pull) * Math.hypot(arm.up(), arm.along());
        final double up = -body.spins().dot(lie.right());
        final double over = -body.spins().dot(lie.ahead());
        final double back = level + Math.asin(Math.clamp((build.turning().across() * gathers(wants[0] - lie.nose(), up)
                + noses) / hard, -Math.sin(by.tilts()), Math.sin(by.tilts())));
        final double aside = Math.asin(Math.clamp(build.turning().along() * gathers(wants[1] - lie.banks(), over)
                / hard, -Math.sin(by.tilts()), Math.sin(by.tilts())));
        final double most = LEANS * seconds;
        rotor = new Rotor(rotor.turns(), rotor.round(), rotor.back() + Math.clamp(back - rotor.back(), -most, most),
                rotor.aside() + Math.clamp(aside - rotor.aside(), -most, most), rotor.pushed());
    }

    /** How fast its turning is to gather, off so far from what is wanted and turning so fast to it. */
    private double gathers(final double off, final double turning) {
        return QUICK * QUICK * off - 2 * QUICK * turning;
    }

    private void rotored(final Body body, final Lie lie, final Disc.Lift lift) {
        final Spot faces = faces(lie);
        final Spot goes = body.goes(hub(body));
        final Spot across = goes.minus(faces.times(goes.dot(faces)));
        final Spot holds = across.length() < 0.1 ? new Spot(0, 0, 0) : across.unit().times(-lift.holds());
        body.pushed(faces.times(lift.lifts()).plus(holds), hub(body));
    }

    /**
     * What goes by its tail pushes it straight again; its rudder has it turn as fast as {@code turns} says, if that
     * says anything. How hard it is nosed down by it.
     */
    private double tail(final Body body, final Lie lie, final double pushes, final double turns) {
        final Spot from = by.tail().minus(build.middle());
        final Spot at = body.out(from);
        final Spot goes = body.goes(at);
        final double fast = Math.max(0, goes.dot(lie.ahead())) + BLOWN * Math.sqrt(Math.max(0, pushes));
        if (fast < 1) {
            return 0;
        }
        final double hard = 0.5 * Build.AIR * fast * fast * TAIL;
        final double rudder = Double.isNaN(turns) ? 0 : Math.clamp(turns - body.spins().up(), -RUDDER, RUDDER);
        final double aside = -Math.clamp(goes.dot(lie.right()) / fast, -ASKEW, ASKEW) - rudder;
        final double up = -Math.clamp(goes.dot(lie.over()) / fast, -ASKEW, ASKEW);
        body.pushed(lie.right().times(hard * by.fin() * aside).plus(lie.over().times(hard * by.plane() * up)),
                at);
        return -from.along() * hard * by.plane() * up;
    }

    /** Its rotor turned on by the air, or before it rolls by its engine; and stopped, as it stands and is let be. */
    private void turned(final Disc.Lift lift, final Asked asked, final boolean aloft, final Lie lie, final double rpm,
                        final double seconds) {
        final double readies = !aloft && asked.drive() > 0 && rotor.turns() < by.readied() ? READIES : 0;
        final double stops = !aloft && asked.drive() <= 0 && Math.abs(lie.fast()) < 2 ? STOPS : 0;
        final double turns = Math.max(0, rotor.turns() + (lift.wrung() + readies - stops) / by.heavy() * seconds);
        rotor = new Rotor(turns, rotor.round() + turns * seconds, rotor.back(), rotor.aside(), rotor.pushed() + GEARED
                * rpm * Math.PI / 30 * seconds);
    }
}
