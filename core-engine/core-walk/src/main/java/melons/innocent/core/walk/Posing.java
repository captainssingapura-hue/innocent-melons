package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.step.Explaining;

/**
 * The posture: the engine under the walking engine that says what a walker's body is doing, once the engines that
 * move it have said where it stands and how it goes. It moves nothing, and none of those engines knows of it, so
 * what a body does can be made finer by itself. All that a posture is comes from here.
 *
 * <p>A walker is on its feet, in the air or on its jets, and its posture is of that kind. On its feet, its feet
 * are where its stride has them ({@link Footwork}), and it is crouched by as much of a jump as it has gathered;
 * how it goes is said against what it stands on, so on a wagon it stands still. However it is, its posture says
 * how it goes in its own frame, and how many turns of its gait it has gone, a turn being as long as its sizes say
 * for its pace.
 *
 * <p>What a posture remembers goes from one tick's posture to the next: the turns of its gait, and which leg
 * leads in the air, which is the other one each time it leaves the ground.
 */
record Posing() {

    /** How hard its jets work holding it up, how much harder for each centimetre a second it climbs, and least. */
    private static final double HOLDING = 0.6;
    private static final double CLIMBING = 2_000;
    private static final double LEAST = 0.3;

    /** What the body of {@code before}'s walker is doing, come to stand and go as {@code next} says. */
    Upright of(final Walking before, final Standing next) {
        final Upright was = before.standing().posture();
        final Walker walker = before.walker();
        final Frame frame = new Frame(next.yaw());
        final Spot going = frame.own(next.going());
        if (next.flying()) {
            return new OnJets(going, Math.max(LEAST, Math.min(1, HOLDING + going.up() / CLIMBING)), was.strode(),
                    was.leads());
        }
        if (!next.afoot()) {
            // each time it leaves the ground the other leg leads
            return new InTheAir(going, frame.own(next.reached()), was.strode(),
                    was instanceof InTheAir ? was.leads() : was.leads().other());
        }
        // how it goes over what it stands on, which may itself be going
        final Spot own = frame.own(next.going().minus(before.under()
                .under(new Level().at(next.feet(), next.feet().up() + walker.steps()), 2 * walker.steps())
                .map(Stood::going).orElse(new Spot(0, 0, 0))));
        final double pace = Math.min(1, new Level().of(own).length() / walker.runs());
        final double strode = was.strode()
                + Math.max(0, next.stride() - before.standing().stride()) / walker.sizes().stride(pace);
        final Footwork footwork = new Footwork();
        return new OnFeet(footwork.foot(before, next, frame, Leg.LEFT, own, strode, pace),
                footwork.foot(before, next, frame, Leg.RIGHT, own, strode, pace), own, strode, pace,
                new Leap(new Saying(new Explaining())).crouched(next.gathered()), was.leads());
    }
}
