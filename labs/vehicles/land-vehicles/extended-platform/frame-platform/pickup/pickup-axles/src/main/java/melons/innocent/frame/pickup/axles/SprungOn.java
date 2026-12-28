package melons.innocent.frame.pickup.axles;

import melons.innocent.extended.rear.AirSpring;
import melons.innocent.extended.rear.CoilSpring;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;

/** What a ladder frame's rear stands on: each kind of spring, and with it the rear axle it comes with. */
public enum SprungOn {

    /** An independent rear axle on steel coils. */
    COILS("Coil springs", RearKind.INDEPENDENT),

    /** The same on air springs. */
    AIR("Air springs", RearKind.INDEPENDENT),

    /** A live axle on leaf springs, which hold it in its place too. */
    LEAVES("Leaf springs", RearKind.LEAF);

    private final String title;
    private final RearKind axle;

    SprungOn(final String title, final RearKind axle) {
        this.title = title;
        this.axle = axle;
    }

    /** What they are called. */
    public String title() {
        return title;
    }

    /** The rear axle they come with. */
    public RearKind axle() {
        return axle;
    }

    /** {@code frame} on its axles, made for this rear axle and standing on these springs. */
    public RollingFrame under(final PickupFrame frame) {
        final PickupFrame made = frame.on(axle);
        return switch (this) {
            case COILS -> new RollingFrame(made, new CoilSpring());
            case AIR -> new RollingFrame(made, new AirSpring());
            case LEAVES -> new RollingFrame(made);
        };
    }
}
