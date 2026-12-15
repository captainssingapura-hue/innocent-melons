package melons.innocent.core.posture;

import melons.innocent.physics.existences.BodyPlans;

/**
 * How big a humanoid is, as the engine that walks it needs to know, in centimetres.
 *
 * @param tall    how tall it stands
 * @param wide    how wide it is: the room it takes, across and along alike
 * @param hips    how high its hips are: how long its legs are
 * @param stance  how far apart its feet stand
 * @param foot    how long its foot is
 * @param stride  how far it goes for one turn of its gait, two steps, at a stroll
 * @param strides how far it goes for one turn of its gait at a run
 * @param eyes    how high its eyes are
 */
public record Biped(double tall, double wide, double hips, double stance, double foot, double stride,
                    double strides, double eyes) implements Sizes<BodyPlans.TwoLegged> {

    /** A man of 1.88 m. */
    public Biped() {
        this(188, 64, 95, 19, 26, 150, 260, 160);
    }

    /** The same body, so many times as big every way. */
    public Biped scaled(final double times) {
        return new Biped(tall * times, wide * times, hips * times, stance * times, foot * times, stride * times,
                strides * times, eyes * times);
    }

    /** How far it goes for one turn of its gait, going so much of its running pace, of one. */
    public double stride(final double pace) {
        return stride + (strides - stride) * Math.max(0, Math.min(1, pace));
    }
}
