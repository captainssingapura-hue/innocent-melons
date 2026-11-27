package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.Step;
import melons.innocent.core.posture.Tread;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.step.Explaining;

import java.util.Optional;

/**
 * The walk of something on two legs, with its feet kept where they are put: the engine that says where each foot
 * is, by itself, so that how a walker walks can be made finer without touching what moves it.
 *
 * <p>A foot that is down stays on its spot of whatever it stands on, carried as that goes, while the body goes on
 * over it. It is down for a share of each turn of the gait, most of it walking and less than half of it running,
 * so that at a run both feet are off the ground between strides. Then it is lifted and brought forward to where
 * it will next be down: ahead of the body by half of what the body goes while it bears, so that it comes down
 * ahead and is left behind by as much. The two feet are half a turn apart.
 *
 * <p>Where a foot is through its phases is read from how far the body has gone, the turns of its gait, and never
 * from a clock: a walker stopped part way through a step stays part way. Only a walker that has come to a stand
 * with a foot in the air, or left where it does not belong, is carried on by time, a foot at a time, until both
 * are down abreast; so does one that turns where it stands. A foot left further behind than a leg will reach is
 * brought on at once.
 */
record Footwork() {

    /** How much of a turn a foot is down, walking and running; between these speeds a walk turns to a run. */
    private static final double DOWN_WALKING = 0.62;
    private static final double DOWN_RUNNING = 0.30;
    private static final double RUNS_FROM = 210;
    private static final double RUNS_BY = 300;

    /** How high a foot is lifted, of the hips' height: strolling, and so much more at a run. */
    private static final double LIFT = 0.07;
    private static final double LIFT_RUNNING = 0.13;

    /** Under this share of its walking pace its steps shorten; a foot lifted a third of the way bears nothing. */
    private static final double SHORTENS = 0.5;
    private static final double CLEAR = 3;

    /** Slower than this it stands; standing, how fast its gait is carried on, and how much of a turn a foot is up. */
    private static final double STILL = 8;
    private static final double SETTLES = 1.6;
    private static final double SETTLING = 0.5;

    /** How far from its place a standing foot may be, and how far before it is brought on at once; of the hips. */
    private static final double LOOSE = 0.08;
    private static final double FAR = 0.9;

    /** The least of a turn a swing may take, and how much one brought on at once takes. */
    private static final double LEAST = 0.12;
    private static final double QUICK = 0.25;

    /** The hips' height all these speeds are for. */
    private static final double OWN = 95;

    /** How it walks at a moment: what both feet go by. */
    private record Gait(Biped sizes, Frame frame, Spot middle, Spot way, boolean moving, double down, double reach,
                        double lift, double strode, double kick, double peak) {

        /** How far through its rise a foot is, so far through its swing: half at its highest. */
        double risen(final double share) {
            return share < peak ? 0.5 * share / peak : 0.5 + 0.5 * (share - peak) / (1 - peak);
        }


        /** Where {@code leg}'s foot belongs, the walker standing: beside its middle. */
        Spot home(final Leg leg) {
            return frame.at(middle, 0, sizes.stance() / 2 * (leg == Leg.LEFT ? -1 : 1));
        }

        /** How far through a turn {@code leg} is: nothing as its foot comes down. */
        double phase(final Leg leg) {
            final double turns = strode + (leg == Leg.RIGHT ? 0.5 : 0);
            return turns - Math.floor(turns);
        }
    }

    /**
     * {@code before}'s walker on its feet, come to stand as {@code next} says, going {@code own} in its own frame
     * over what it stands on, which itself goes {@code carried}; after {@code seconds}.
     */
    OnFeet trod(final Walking before, final Standing next, final Frame frame, final Spot own, final Spot carried,
                final double seconds, final Optional<Drill> drill) {
        final Walker walker = before.walker();
        final Biped sizes = walker.sizes();
        final Spot level = new Level().of(own);
        final double scale = sizes.hips() / OWN;
        final double pace = Math.min(1, level.length() / walker.runs());
        final boolean moving = level.length() > STILL * scale;
        final double run = Math.max(0, Math.min(1, (level.length() / scale - RUNS_FROM) / (RUNS_BY - RUNS_FROM)));
        final double turn = drill.map(march -> 2 * march.pace() * scale).orElse(sizes.stride(pace));
        final double shortened = Math.min(1, level.length()
                / (SHORTENS * drill.map(march -> march.speed() * scale).orElse(walker.walks())));
        final Spot way = moving ? frame.ahead().times(level.unit().along())
                .plus(frame.right().times(level.unit().across())) : new Spot(0, 0, 0);
        final Upright was = before.standing().posture();
        final Gait still = new Gait(sizes, frame, new Level().at(next.feet(), 0), way, moving,
                !moving ? SETTLING : drill.map(Drill::down).orElse(DOWN_WALKING + (DOWN_RUNNING - DOWN_WALKING) * run),
                shortened * turn, sizes.hips() * drill.map(Drill::lift).orElse(LIFT + LIFT_RUNNING * pace),
                was.strode(), moving ? sizes.hips() * drill.map(Drill::kick).orElse(0.0) : 0,
                drill.map(Drill::peak).orElse(0.5));
        final Tread prior = was instanceof OnFeet on && on.tread().isPresent()
                ? new Tread(on.tread().get().left().carried(carried.times(seconds)),
                        on.tread().get().right().carried(carried.times(seconds)))
                : new Tread(new Step(still.home(Leg.LEFT)), new Step(still.home(Leg.RIGHT)));
        final boolean unsettled = !moving && (astray(prior.left(), still, Leg.LEFT)
                || astray(prior.right(), still, Leg.RIGHT));
        final double strode = was.strode() + (unsettled ? seconds * SETTLES : 0)
                + Math.max(0, next.stride() - before.standing().stride()) / turn;
        final Gait gait = new Gait(sizes, frame, still.middle(), way, moving, still.down(), still.reach(),
                still.lift(), strode, still.kick(), still.peak());
        final Tread tread = new Tread(stepped(prior, Leg.LEFT, gait), stepped(prior, Leg.RIGHT, gait));
        return new OnFeet(foot(before, next, tread.left(), gait), foot(before, next, tread.right(), gait), own,
                strode, pace, new Leap(new Saying(new Explaining())).crouched(next.gathered()), was.leads(),
                Optional.of(tread));
    }

    /** Whether a standing walker's foot is in the air, or down further from its place than it may be. */
    private boolean astray(final Step step, final Gait gait, final Leg leg) {
        return !step.down() || step.at().minus(gait.home(leg)).length() > LOOSE * gait.sizes().hips();
    }

    /** Where {@code leg}'s foot is now: left down where it was, lifted, further through its swing, or put down. */
    private Step stepped(final Tread prior, final Leg leg, final Gait gait) {
        final Step step = prior.of(leg);
        final double phase = gait.phase(leg);
        final double off = step.at().minus(gait.home(leg)).length();
        if (step.down()) {
            if (off > FAR * gait.sizes().hips()) {
                return new Step(step.at(), step.at(), gait.strode(), gait.strode() + QUICK, false);
            }
            final boolean wanted = gait.moving() || off > LOOSE * gait.sizes().hips();
            final boolean free = gait.moving() || prior.of(leg.other()).down();
            return wanted && free && phase >= gait.down() && 1 - phase >= LEAST
                    ? new Step(step.at(), step.at(), gait.strode(), gait.strode() + 1 - phase, false) : step;
        }
        final double share = step.swung(gait.strode());
        // it comes down ahead by half of what the body goes while it bears, and the body is still to go on
        final Spot target = gait.home(leg).plus(gait.way().times(gait.kick() * Math.sin(Math.PI * gait.risen(share))
                + gait.reach()
                * ((1 - share) * (1 - gait.down()) + gait.down() / 2)));
        return share >= 1 ? new Step(target)
                : new Step(step.from().plus(target.minus(step.from()).times((1 - Math.cos(Math.PI * share)) / 2)),
                        step.from(), step.since(), step.until(), false);
    }

    /** A foot as whoever holds the posture is told it: in the walker's own frame, on the ground under it. */
    private Foot foot(final Walking before, final Standing next, final Step step, final Gait gait) {
        final Walker walker = before.walker();
        final Spot own = gait.frame().own(step.at().minus(gait.middle()));
        final double lifted = step.down() ? 0
                : gait.lift() * Math.sin(Math.PI * gait.risen(step.swung(gait.strode())));
        final double bears = step.down() ? 1 : Math.max(0, 1 - CLEAR * lifted / gait.lift());
        // each foot on the surface of what the walker stands on; only a foot off that asks what else is there
        final Spot over = new Level().at(step.at(), next.feet().up() + walker.steps());
        return next.on().flatMap(provider -> before.under().on(provider, over, 2 * walker.steps()))
                .or(() -> before.under().under(over, 2 * walker.steps()))
                .map(stood -> new Foot(bears, own.along(), own.across(), stood.high() - next.feet().up(), lifted,
                        gait.frame().own(stood.faces())))
                .orElse(new Foot(0, own.along(), own.across(), 0, lifted, new Spot(0, 1, 0)));
    }
}
