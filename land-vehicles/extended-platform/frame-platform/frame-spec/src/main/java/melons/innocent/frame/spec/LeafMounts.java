package melons.innocent.frame.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.List;

/**
 * What a live axle on leaf springs is carried by, each side: the hanger its spring's front eye is bolted in, the one
 * its shackle swings from behind, and the bracket its damper is hinged in. The spring runs straight along the frame
 * outside the rail, clear of it where the rail widens ahead. How far ahead and behind the hangers are is as a light
 * pickup's drawings have them, to a few centimetres; the rest chosen, so that the spring stands a little bent under
 * its load.
 *
 * @param axle   where the rear axle is along the frame, ahead of the front one: less than nought
 * @param ground how high the bottom of the rails' straight middle stands over the ground
 */
public record LeafMounts(double axle, double ground) implements RearMounts {

    /** The rubber stop under the rail, over the axle. */
    public static final String STOP = "rear bump stop";
    /** How far out the springs' middles are. */
    private static final double OUT = 63.6;

    /** What the front eye is bolted in. */
    public BoltHanger front() {
        return new BoltHanger("front spring hanger", new FrameParts.SpringHanger(), axle + 72.3, OUT, ground + 20.6,
                7.8, 3.3, 2.7, 7.4, true, 6, 1.6);
    }

    /** What the shackle swings from. */
    public BoltHanger back() {
        return new BoltHanger("rear spring hanger", new FrameParts.SpringHanger(), axle - 77.8, OUT, ground + 29.6,
                9.4, 3.4, 2.6, 7.4, true, 5.5, 1.6);
    }

    /** What the damper's top is hinged in, between the rail and the spring, far enough back to lay the damper over. */
    public BoltHanger damper() {
        return new BoltHanger("rear damper bracket", new FrameParts.DamperBracket(), axle - 38, 54.2, ground + 32.5, 4.8,
                3, 2.3, 6.4, false, 5, 1.5);
    }

    @Override
    public List<Mount> mounts() {
        return List.of(new Mount(front().name(), front().along(), true), new Mount(back().name(), back().along(), true),
                new Mount(damper().name(), damper().along(), true), new Mount(STOP, axle, false));
    }
}
