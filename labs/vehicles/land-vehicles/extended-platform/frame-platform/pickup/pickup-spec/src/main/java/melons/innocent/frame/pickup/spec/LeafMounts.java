package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Mount;

import java.util.List;

/**
 * What a live axle on leaf springs is carried by, each side: the hanger its spring's front eye is bolted in, the one
 * its shackle swings from behind, and the bracket its damper is hinged in. The spring runs straight along the frame,
 * outside the rail over the axle, and where the rail widens ahead clear of it or under it.
 *
 * @param axle   where the rear axle is along the frame, ahead of the front one: less than nought
 * @param front  what the front eye is bolted in
 * @param back   what the shackle swings from
 * @param damper what the damper's top is hinged in
 */
public record LeafMounts(double axle, BoltHanger front, BoltHanger back, BoltHanger damper) implements RearMounts {

    /** The rubber stop under the rail, over the axle. */
    public static final String STOP = "rear bump stop";
    /** How far out the middles of the light pickup's springs are. */
    private static final double OUT = 63.6;

    /**
     * The light pickup's, the bottom of its rails' straight middle {@code ground} over the ground. How far ahead and
     * behind the hangers are is as its drawings have them, to a few centimetres; the rest chosen, so that the spring
     * stands a little bent under its load, and the damper, between the rail and the spring, is laid over.
     */
    public LeafMounts(final double axle, final double ground) {
        this(axle, new BoltHanger("front spring hanger", new FrameParts.SpringHanger(), axle + 72.3, OUT,
                        ground + 20.6, 7.8, 3.3, 2.7, 7.4, true, 6, 1.6, BoltHanger.On.OUTSIDE),
                new BoltHanger("rear spring hanger", new FrameParts.SpringHanger(), axle - 77.8, OUT, ground + 29.6,
                        9.4, 3.4, 2.6, 7.4, true, 5.5, 1.6, BoltHanger.On.OUTSIDE),
                new BoltHanger("rear damper bracket", new FrameParts.DamperBracket(), axle - 38, 54.2, ground + 32.5,
                        4.8, 3, 2.3, 6.4, false, 5, 1.5, BoltHanger.On.OUTSIDE));
    }

    @Override
    public LeafMounts leaves() {
        return this;
    }

    @Override
    public List<Mount> mounts() {
        return List.of(mount(front), mount(back), mount(damper), new Mount(STOP, axle, false));
    }

    private Mount mount(final BoltHanger hanger) {
        return new Mount(hanger.name(), hanger.along(), hanger.on() != BoltHanger.On.INSIDE);
    }
}
