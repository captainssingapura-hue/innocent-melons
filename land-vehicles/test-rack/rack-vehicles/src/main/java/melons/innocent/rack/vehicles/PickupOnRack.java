package melons.innocent.rack.vehicles;

import melons.innocent.extended.travel.Posture;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.frame.axles.SprungOn;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.DrivenFrame;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.Station;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Platform;
import melons.innocent.rack.loads.Axle;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stance;

import java.util.List;

/**
 * The light pickup's chassis on the rack: on its four wheels, and held by its rails where they are level, under the
 * cab and between the crossmembers the spare wheel hangs from.
 *
 * @param made the chassis, made
 */
public record PickupOnRack(Chassis.Made made) implements Moving {

    /** Where the front stands hold, clear of where the rail's pieces lap; and the rear ones, behind the rear axle. */
    private static final double FRONT = -145;
    private static final double REAR = -57;
    /**
     * What each wheel carries, the whole truck empty: a comparable pickup's, as its maker's layout book has it, with a
     * cab for five, a 6.5 ft bed and both axles driven: 2,945 lb in front and 1,969 lb behind.
     */
    private static final double FRONT_CARRIES = 668;
    private static final double REAR_CARRIES = 447;
    /** What goes up and down with a wheel, or with half a live axle; a tyre's stiffness; how high the body's middle. */
    private static final double FRONT_WHEEL = 60;
    private static final double REAR_WHEEL = 60;
    private static final double LIVE = 100;
    private static final double TYRE = 2_600;
    private static final double HIGH = 80;

    @Override
    public Stance stance() {
        final PickupFrame frame = made.chassis().frame();
        return new Stance("The light pickup", made.chassis().driven().rolling().wheels().stream()
                .map(this::foot).toList(),
                List.of(hold("front", frame, FRONT), hold("rear", frame, REAR - frame.wheelbase())));
    }

    @Override
    public Platform platform() {
        return made.platform();
    }

    @Override
    public Assembled assembled() {
        return made.assembled();
    }

    @Override
    public Posture posed(final Resting resting) {
        return made.chassis().driven().posed(wheels(resting, 0), wheels(resting, 1));
    }

    private DrivenFrame.Wheels wheels(final Resting resting, final int axle) {
        return new DrivenFrame.Wheels(resting.left().get(axle).travel(), resting.right().get(axle).travel());
    }

    /** Each wheel's load is a real pickup's, so its springs are as they would be under one; the rest are estimates. */
    @Override
    public Weighed weighed() {
        final RollingFrame rolling = made.chassis().driven().rolling();
        final List<Foot> feet = stance().feet();
        final double rear = made.chassis().springs() == SprungOn.LEAVES ? LIVE : REAR_WHEEL;
        return new Weighed(List.of(new Axle(feet.getFirst().out(), feet.getFirst().along(), FRONT_CARRIES, FRONT_WHEEL,
                TYRE, rolling::frontSprings), new Axle(feet.getLast().out(), feet.getLast().along(), REAR_CARRIES, rear,
                TYRE, rolling.rear()::springing)), HIGH);
    }

    private Foot foot(final Stood wheel) {
        return new Foot(wheel.name(), wheel.middle().x(), wheel.middle().z(), wheel.middle().y(), wheel.size().wide());
    }

    /** Under the rail {@code along}. */
    private Hold hold(final String name, final PickupFrame frame, final double along) {
        final Station across = frame.across().at(along);
        return new Hold(name, (across.near() + across.far()) / 2, along, frame.upright().at(along).near(),
                across.far() - across.near());
    }
}
