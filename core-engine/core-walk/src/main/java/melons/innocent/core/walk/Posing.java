package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;
import melons.innocent.core.step.Explaining;

/**
 * The posture: the engine under the walking engine that says what a walker's body is doing, once the engines that
 * move it have said where it stands and how it goes. It moves nothing, and none of those engines knows of it, so
 * what a body does can be made finer by itself. All that a posture is comes from here.
 *
 * <p>A walker is on its feet, in the air or on its jets, and its posture is of that kind. On its feet, each foot
 * is where the walker's sizes put it, to either side of its middle, and is asked what is under it: how much higher
 * or lower its own ground is, and how that ground faces; a foot with no ground within a step bears nothing. It is
 * crouched by as much of a jump as it has gathered. However it is, its posture says how it goes in its own frame,
 * and how many turns of its gait it has gone, a turn being as long as its sizes say for its pace.
 *
 * <p>What a posture remembers goes from one tick's posture to the next: the turns of its gait, and which leg
 * leads in the air, which is the other one each time it leaves the ground.
 */
record Posing() {

    /** How hard its jets work holding it up, how much harder for each centimetre a second it climbs, and least. */
    private static final double HOLDING = 0.6;
    private static final double CLIMBING = 2_000;
    private static final double LEAST = 0.3;

    /** The walker's own frame, in the world: which way is ahead of it, and which to its right. */
    private record Frame(Spot ahead, Spot right) {

        /** A way of the world, as it lies in the walker's frame: across to its right, up, along ahead. */
        Spot own(final Spot way) {
            return new Spot(way.dot(right), way.up(), way.dot(ahead));
        }
    }

    /** What the body of {@code before}'s walker is doing, come to stand and go as {@code next} says. */
    Upright of(final Walking before, final Standing next) {
        final Upright was = before.standing().posture();
        final Walker walker = before.walker();
        final double way = Math.toRadians(next.yaw());
        final Frame frame = new Frame(new Spot(Math.sin(way), 0, Math.cos(way)),
                new Spot(Math.cos(way), 0, -Math.sin(way)));
        final Spot going = frame.own(next.going());
        final double pace = new Level().of(next.going()).length() / walker.runs();
        final double strode = was.strode()
                + Math.max(0, next.stride() - before.standing().stride()) / walker.sizes().stride(pace);
        if (next.flying()) {
            return new OnJets(going, Math.max(LEAST, Math.min(1, HOLDING + going.up() / CLIMBING)), strode,
                    was.leads());
        }
        if (!next.afoot()) {
            // each time it leaves the ground the other leg leads
            return new InTheAir(going, frame.own(next.reached()), strode,
                    was instanceof InTheAir ? was.leads() : was.leads().other());
        }
        final double half = walker.sizes().stance() / 2;
        return new OnFeet(foot(before, next, frame, -half), foot(before, next, frame, half), going, strode,
                new Leap(new Saying(new Explaining())).crouched(next.gathered()), was.leads());
    }

    /** A foot so far to the walker's right, on whatever is under it there within a step. */
    private Foot foot(final Walking before, final Standing next, final Frame frame, final double aside) {
        final double steps = before.walker().steps();
        final Spot at = next.feet().plus(frame.right().times(aside));
        return before.under().under(new Level().at(at, next.feet().up() + steps), 2 * steps)
                .map(stood -> new Foot(1, 0, aside, stood.high() - next.feet().up(), frame.own(stood.faces())))
                .orElse(new Foot(aside));
    }
}
