package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.rear.FinalDrive;
import melons.innocent.extended.rear.FiveLinkAxle;
import melons.innocent.extended.rear.Holds;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.rear.RearSprings;
import melons.innocent.extended.rear.RearSubframe;
import melons.innocent.extended.travel.FiveLinkTravel;
import melons.innocent.extended.travel.Springing;
import melons.innocent.extended.travel.SprungWheel;
import melons.innocent.extended.travel.Stops;
import melons.innocent.extended.travel.Tabled;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.spec.IndependentMounts;
import melons.innocent.frame.pickup.spec.SpringShelf;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Posture;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.List;

/**
 * The light pickup's independent rear axle, joined to its frame part to part: the GLM's own subframe, five links a
 * side, springs, air or coil, dampers and wheel ends, made to this axle's points and bolted up to the frame's
 * brackets; and the differential in the subframe, a half shaft from it to each hub. A rubber stop is round each
 * damper's rod, and a motor on each caliper for parking. It has no anti-roll bar.
 *
 * @param points its points
 * @param spring which spring it stands on
 */
record IndependentRear(IndependentPoints points, RearSpring spring) implements RearEnd {

    private static final int ROUND = 24;
    /** How far each way its travel is followed; where its stops are met. */
    private static final int REACH = 12;
    private static final Stops STOPS = new Stops(8, 11);

    @Override
    public List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final Rim rim = points.end().rim(shapes);
        final Corner corner = points.end().corner(points, rim, shapes);
        final RearSubframe subframe = new RearSubframe(points, points.run());
        final List<Connection> joined = new ArrayList<>(new FiveLinkAxle(points, subframe, spring, shapes).joined(
                what -> held(new InFrame(frame), what), corner, new Wheel(points.end().size(), points, shapes, rim)));
        joined.addAll(new FinalDrive(points, points.run(), shapes).joined(subframe, carried(joined, "rear hub")));
        joined.add(new Connection(DamperStop.NAME, carried(joined, "rear damper"), "top",
                new DamperStop(points, new RearSprings(points, spring, shapes)).part(), "top", Joining.SEATED));
        joined.add(new ParkingBrake(points.end(), shapes).joined(carried(joined, "rear brake caliper")));
        return joined;
    }

    private Part carried(final List<Connection> joined, final String name) {
        return joined.stream().map(Connection::carried).filter(p -> p.name().equals(name)).findFirst().orElseThrow();
    }

    /** What of the frame's holds {@code what}. */
    private Holds.Hold held(final InFrame frame, final String what) {
        return switch (what) {
            case Holds.FRONT_MOUNT -> new Holds.Hold(frame.named(IndependentMounts.FRONT), "sleeve");
            case Holds.BACK_MOUNT -> new Holds.Hold(frame.named(IndependentMounts.BACK), "sleeve");
            case Holds.SPRING_TOP -> new Holds.Hold(frame.named(SpringShelf.NAME), "spring");
            case Holds.DAMPER_TOP -> new Holds.Hold(frame.named(IndependentMounts.DAMPER), "arm");
            default -> throw new IllegalArgumentException("nothing on the frame for " + what);
        };
    }

    /** The differential's, which stays where it is as the wheels go up and down. */
    @Override
    public Flange flange(final double up) {
        return new FinalDrive(points, points.run(), new Shapes(ROUND)).flange();
    }

    @Override
    public Posture posed(final double left, final double right) {
        return new IndependentPosed(points, spring).at(left, right);
    }

    @Override
    public Vec3 wheel() {
        return points.wheel();
    }

    @Override
    public WheelSize size() {
        return points.end().size();
    }

    /** Each wheel on its own: it has no anti-roll bar. */
    @Override
    public Springing springing(final double standing) {
        final FiveLinkTravel travel = new FiveLinkTravel(points);
        final Tabled length = new Tabled(up -> travel.at(up).spring(), REACH);
        final SprungWheel wheel = new SprungWheel(length, (own, shorter) -> spring.pushes(own, length.of(0), shorter),
                standing, STOPS);
        return (left, right) -> new Springing.Pushed(wheel.push(left), wheel.push(right));
    }

    @Override
    public String driven() {
        return "rear differential";
    }
}
