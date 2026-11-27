package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.Leg;

/**
 * The stride: where each of a walker's feet is as it goes on them. It is the posture's to say and is worked out
 * here by itself, so how a walker steps can be made finer without touching how it moves or anything else it does.
 *
 * <p>A turn of the gait takes each foot once round: set down ahead of the walker's middle, the way it goes; borne
 * on as the body passes over it, until it is as far behind; then lifted and swung forward again. The two feet are
 * half a turn apart. How far ahead and behind a foot goes, and how high it is lifted, are shares of how long the
 * walker's legs are, more at a run; and going slower than a stroll its steps shorten, to nothing standing, when
 * its feet are abreast. Each foot is then asked what is under it where it is: how much higher its own ground is
 * and how that faces. A foot bears while it is on the ground and stops bearing as it is lifted.
 */
record Footwork() {

    /** How far ahead of its middle a foot is set down, of its hips' height: strolling, and so much more at a run. */
    private static final double REACH = 0.23;
    private static final double REACH_RUNNING = 0.36;
    /** How high a foot is lifted as it swings, of its hips' height: strolling, and so much more at a run. */
    private static final double LIFT = 0.07;
    private static final double LIFT_RUNNING = 0.13;
    /** Going slower than this share of its walking pace, its steps shorten. */
    private static final double SHORTENS = 0.5;
    /** How much of its lift a foot has left when it bears nothing any more, as one over it. */
    private static final double CLEAR = 3;

    /**
     * The foot of {@code leg}, the walker of {@code before} standing as {@code next} says in {@code frame}, going
     * over what it stands on as {@code own} says in that frame, {@code strode} turns into its gait, at so much of
     * its running {@code pace}.
     */
    Foot foot(final Walking before, final Standing next, final Frame frame, final Leg leg, final Spot own,
              final double strode, final double pace) {
        final Walker walker = before.walker();
        final Biped sizes = walker.sizes();
        final Spot level = new Level().of(own);
        final double steps = Math.min(1, level.length() / (SHORTENS * walker.walks()));
        final double turn = 2 * Math.PI * (strode + (leg == Leg.RIGHT ? 0.5 : 0));
        final double reach = sizes.hips() * (REACH + REACH_RUNNING * pace) * steps * Math.cos(turn);
        final double most = sizes.hips() * (LIFT + LIFT_RUNNING * pace) * steps;
        final double lifted = most * Math.max(0, -Math.sin(turn));
        // the way it goes, in its own frame: ahead, where it goes nowhere
        final Spot way = level.length() > 1e-6 ? level.unit() : new Spot(0, 0, 1);
        final double ahead = way.along() * reach;
        final double aside = sizes.stance() / 2 * (leg == Leg.LEFT ? -1 : 1) + way.across() * reach;
        final double bears = most > 0 ? Math.max(0, 1 - CLEAR * lifted / most) : 1;
        return before.under().under(new Level().at(frame.at(next.feet(), ahead, aside),
                        next.feet().up() + walker.steps()), 2 * walker.steps())
                .map(stood -> new Foot(bears, ahead, aside, stood.high() - next.feet().up(), lifted,
                        frame.own(stood.faces())))
                .orElse(new Foot(0, ahead, aside, 0, lifted, new Spot(0, 1, 0)));
    }
}
