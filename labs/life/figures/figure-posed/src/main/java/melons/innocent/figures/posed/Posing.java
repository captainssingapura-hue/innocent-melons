package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;

/**
 * A Life figure holding a posture the core's walking engine says: any figure the walks' bot is walked as, so
 * anything that walks the bot walks it. Its rig as the posture, the hands and the way of going have it, in the
 * figure's own frame, the middle of its feet on the ground at the frame's middle, facing along the frame, up the
 * way the second number grows. Nothing is kept from one asking to the next: the same posture gives the same rig.
 *
 * <p>On its feet its legs reach for where the posture puts its feet ({@link Legged}); in the air and on its jets it
 * carries them as the walks' bot does ({@link Aloft}). What else it does, its pelvis, chest, head and free arms, is
 * the body shop's gait read where the feet are in their stride ({@link Gaited}); a hand that is held is brought to
 * where it is held ({@link Armed}).
 *
 * @param built what is measured of the figure
 */
public record Posing(Built built) {

    /** {@code posture} held with the arms as {@code hands} say, going on foot as {@code going} does. */
    public Rig of(final Upright posture, final Hands hands, final Leaf<?> going) {
        final boolean holding = hands.left().at().isPresent() && hands.right().at().isPresent();
        final Pose carried = switch (posture) {
            case OnFeet on -> new Gaited(going).of(on, holding);
            case InTheAir in -> new Aloft().air(in);
            case OnJets jets -> new Aloft().jets(jets);
        };
        final Rig still = new Rig(built.proportions(), carried.rooted(V3.ZERO), false);
        final Pose armed = new Armed(built).of(carried, still, hands);
        final Legged legged = new Legged(built);
        final Pose stood = posture instanceof OnFeet on ? legged.of(armed, on, still)
                : armed.rooted(new V3(0, legged.standing(), 0));
        return new Rig(built.proportions(), stood, false);
    }

    /** Where {@code posture} puts the ankle of its {@code right} or left foot, in the figure's own frame. */
    public V3 ankle(final OnFeet posture, final boolean right) {
        return new Legged(built).ankle(right ? posture.right() : posture.left());
    }
}
