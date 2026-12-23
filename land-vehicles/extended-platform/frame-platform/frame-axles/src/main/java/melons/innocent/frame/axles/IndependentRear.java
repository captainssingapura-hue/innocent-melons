package melons.innocent.frame.axles;

import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Hub;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.rear.FinalDrive;
import melons.innocent.extended.rear.FiveLinkAxle;
import melons.innocent.extended.rear.Holds;
import melons.innocent.extended.rear.RearSpring;
import melons.innocent.extended.rear.RearSubframe;
import melons.innocent.frame.spec.IndependentMounts;
import melons.innocent.frame.spec.SpringShelf;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.RimDesign;

import java.util.ArrayList;
import java.util.List;

/**
 * The light pickup's independent rear axle, joined to its frame part to part: the GLM's own subframe, five links a
 * side, springs, air or coil, dampers and wheel ends, made to this axle's points and bolted up to the frame's
 * brackets; and the differential in the subframe, a half shaft from it to each hub. It has no anti-roll bar, and no
 * brake for parking.
 *
 * @param points its points
 * @param spring which spring it stands on
 */
public record IndependentRear(IndependentPoints points, RearSpring spring) {

    private static final int ROUND = 24;

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    public List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final Rim rim = RimDesign.SPOKED.rim(shapes);
        final Corner corner = new Corner(points, shapes, rim.inside(points.wheelSize()),
                new VentedBrake(16.8, 2, 4.5), new Hub(7.8, 6, 13.5, 4));
        final RearSubframe subframe = new RearSubframe(points, points.run());
        final List<Connection> joined = new ArrayList<>(new FiveLinkAxle(points, subframe, spring, shapes).joined(
                what -> held(new InFrame(frame), what), corner, new Wheel(points.wheelSize(), points, shapes, rim)));
        final Part hub = joined.stream().map(Connection::carried).filter(p -> p.name().equals("rear hub")).findFirst()
                .orElseThrow();
        joined.addAll(new FinalDrive(points, points.run(), shapes).joined(subframe, hub));
        return joined;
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
}
