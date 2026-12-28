package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AirChamber;
import melons.innocent.frame.axles.Bent;
import melons.innocent.frame.axles.DiscWheel;
import melons.innocent.frame.axles.RibTyre;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.frame.axles.TwinWheels;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.SideCorner;
import melons.innocent.frame.trailer.spec.SlideHanger;
import melons.innocent.frame.trailer.spec.SlidingAxleFrame;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.vehiclelab.wheels.WheelSize;

/**
 * Where a container trailer's axles, springs, lever and rods are, on the right, standing: under the frame its axles
 * hang in, wherever that is slid to. Its axles' tubes 5 inches round, how far apart its wheels are and its tyres' and
 * brakes' sizes as published, its tyres as big as that size is listed; how high its springs' seats are over its axles
 * chosen, as makers offer them, so that its springs are bent
 * up as they stand empty and about half as much laden.
 *
 * @param frame  the trailer's frame
 * @param spring its springs
 */
record TrailerPoints(ContainerTrailerFrame frame, SlipperSpring spring) {

    /** How far round an axle's tube is, and how far a spring's seat is over its top. */
    static final double TUBE = 6.35;
    static final double SEAT = 9.5;
    /** Its tyres, an 11R22.5's 41.4 inches across; and how far apart the middles of its twin wheels are. */
    static final WheelSize TYRE = new WheelSize(279, 86, 22.5);
    private static final double TRACK = 181.61;
    /** How far out of the inner wheel's middle its disc lies on the drum; how thick that is; the disc, as listed. */
    private static final double MOUNT = 15.66;
    private static final double DRUM = 1.3;
    private static final double DISC = 1.1;
    /** How far in of the inner wheel's middle that of the brake's linings is. */
    private static final double LINED = 1.5;
    /** Where a radius rod's hind eye is, ahead of its axle's middle and over it. */
    static final double ROD_AHEAD = 13;
    static final double ROD_UP = 5.5;

    TrailerPoints(final ContainerTrailerFrame frame) {
        this(frame, new SlipperSpring());
    }

    /** The middle of the axle {@code which}, the first nought. */
    Vec3 axle(final int which) {
        return new Vec3(0, TYRE.radius(), slide().axles().get(which));
    }

    /** The middle of its right inner wheel, and of its outer one; and of its brake's linings. */
    Vec3 inner(final int which) {
        return axle(which).plus(new Vec3(TRACK / 2 - MOUNT - DISC, 0, 0));
    }

    Vec3 outer(final int which) {
        return axle(which).plus(new Vec3(TRACK / 2 + MOUNT + DISC, 0, 0));
    }

    Vec3 lined(final int which) {
        return inner(which).minus(new Vec3(LINED, 0, 0));
    }

    /** Its hubs, its brakes and the air chambers that work them. */
    IdleHub hub() {
        return new IdleHub(new TruckHub(MOUNT - DRUM, 16.8, 10, 28.575, 10.9, 0, 0, 0, DRUM + 2 * DISC), MOUNT, 11.1);
    }

    DrumBrake brake() {
        return new DrumBrake();
    }

    AirChamber air() {
        return new AirChamber(8.3, 22);
    }

    /** Its wheels, pressed steel with five holes for the hand, and their tyres; what is {@code called} so. */
    TwinWheels wheels(final String called) {
        return new TwinWheels(called, new DiscWheel(new Shapes(48), 0.5, DISC, 11, 10, 28.575, 1.3,
                new DiscWheel.Cast(5, 2.8, 0.7)), MOUNT, Material.STEEL, TYRE, new RibTyre(TYRE, 10.1, 11, 4, 1, 1));
    }

    /** The middle of its right spring's seat, and where its right rod is bolted to it. */
    Vec3 seat(final int which) {
        return axle(which).plus(new Vec3(frame.out(), TUBE + SEAT, 0));
    }

    Vec3 rodFoot(final int which) {
        return axle(which).plus(new Vec3(frame.out(), ROD_UP, ROD_AHEAD));
    }

    /** What the hanger {@code which} has that is called {@code named}. */
    Vec3 held(final int which, final String named) {
        final SideCorner at = slide().hangers().get(which).at(named);
        return new Vec3(frame.out(), at.high(), at.along());
    }

    /** What the lever turns on; and the shoe at an end of it, the front one if {@code ahead}. */
    Vec3 pivot() {
        return held(1, SlideHanger.PIVOT);
    }

    Vec3 leverShoe(final boolean ahead) {
        return new Vec3(frame.out(), held(0, SlideHanger.CAM).y(), pivot().z()
                + (ahead ? 1 : -1) * slide().leverCam());
    }

    /** The shoes the axle {@code which}'s right spring is under, ahead of it and behind. */
    Vec3 shoeAhead(final int which) {
        return which == 0 ? held(0, SlideHanger.CAM) : leverShoe(false);
    }

    Vec3 shoeBehind(final int which) {
        return which == 0 ? leverShoe(true) : held(2, SlideHanger.CAM);
    }

    /** How the axle {@code which}'s springs lie. */
    Bent lying(final int which) {
        final Vec3 off = shoeAhead(which).minus(seat(which));
        return spring.under(seat(which), off.z(), off.y(), round());
    }

    /** How far round a shoe is. */
    double round() {
        return slide().hangers().getFirst().across().stream().filter(a -> a.name().equals(SlideHanger.CAM)).findFirst()
                .orElseThrow().round();
    }

    private SlidingAxleFrame slide() {
        return frame.axleFrame();
    }
}
