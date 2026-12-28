package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Hub;
import melons.innocent.extended.corner.SteeringGear;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.corner.WheelJoined;
import melons.innocent.extended.travel.Springing;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.model.Crossbar;
import melons.innocent.frame.pickup.spec.SpringTower;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Posture;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.RimDesign;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.ArrayList;
import java.util.List;

/**
 * The light pickup's front axle, joined to its frame part to part: on each side two wishbones bolted in the frame's
 * brackets and to the wheel's carrier by a ball joint each; the damper in the lower one's fork, up to the tower, the
 * coil round it; the steering gear bolted behind the front crossmember, a tie rod from each end of its rack; and the
 * GLM's own wheel end, made to this axle's points and its brake's and hub's sizes. Said as on the right, the left its
 * mirror. An anti-roll bar goes across ahead of it, linked to
 * both lower wishbones.
 *
 * @param points its points
 */
public record FrontAxle(FrontPoints points) implements FrontEnd {

    private static final int ROUND = 24;
    private static final String CALLED = "front ";

    @Override
    public List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final Rim rim = RimDesign.SPOKED.rim(shapes);
        final Corner corner = new Corner(points, shapes, rim.inside(points.wheelSize()), new VentedBrake(),
                new Hub(7.8, 6, 13.5, 4));
        final Part carrier = corner.carrier();
        final List<Connection> joined = new ArrayList<>(arms(frame, shapes, carrier));
        joined.addAll(new AntiRollBar(points).joined(new InFrame(frame), joined.getFirst().carried()));
        joined.addAll(steering(frame, shapes, carrier));
        joined.addAll(new WheelJoined(corner, new Wheel(points.wheelSize(), points, shapes, rim), CALLED).to(carrier));
        return joined;
    }

    @Override
    public Vec3 wheel() {
        return points.wheel();
    }

    @Override
    public WheelSize size() {
        return points.wheelSize();
    }

    @Override
    public Springing springing(final double standing) {
        return new FrontSpringing(points, standing);
    }

    @Override
    public Posture posed(final double left, final double right) {
        return new FrontPosed(points).at(left, right);
    }

    private List<Connection> arms(final Platform frame, final Shapes shapes, final Part carrier) {
        final Wishbones wishbones = new Wishbones(points, shapes);
        final Part lower = wishbones.lower();
        final Part upper = wishbones.upper();
        final List<Connection> joined = new ArrayList<>();
        for (final Part hinged : List.of(lower, wishbones.lowerBolts(), upper, wishbones.upperBolts())) {
            final String arm = hinged.name().startsWith(CALLED + "lower") ? "lower" : "upper";
            for (final String end : List.of("front", "rear")) {
                joined.add(new Connection(hinged.name() + ", " + end,
                        new InFrame(frame).named(end + " " + arm + " arm bracket"), "arm", hinged,
                        end + " bush", Joining.BUSHED));
            }
        }
        joined.add(new Connection("front lower ball joint", lower, "ball", carrier, "lower arm", Joining.BALL_JOINT));
        joined.add(new Connection("front upper ball joint", upper, "ball", carrier, "upper arm", Joining.BALL_JOINT));
        final CoilOver over = new CoilOver(points, shapes);
        final Part damper = over.damper();
        final Part spring = over.spring();
        joined.add(new Connection("front damper, foot", lower, "damper", damper, "foot", Joining.BUSHED));
        joined.add(new Connection("front damper bolt", lower, "damper", over.bolt(), "foot", Joining.BOLTED));
        joined.add(new Connection("front damper, top", new InFrame(frame).named(SpringTower.NAME), "damper", damper,
                "top", Joining.BOLTED));
        joined.add(new Connection("front bump stop", damper, "spring top", over.stop(), "top", Joining.SEATED));
        joined.add(new Connection("front coil spring, seat", damper, "spring seat", spring, "seat", Joining.SEATED));
        joined.add(new Connection("front coil spring, top", damper, "spring top", spring, "top", Joining.SEATED));
        return joined;
    }

    private List<Connection> steering(final Platform frame, final Shapes shapes, final Part carrier) {
        final Part gear = new SteeringGear(points.rackEnd(), points.steeringMount(), shapes).part();
        final Part tie = new TieRod(points, shapes).part();
        return List.of(new Connection("steering gear", new InFrame(frame).named("front crossmember"), Crossbar.GEAR,
                        gear, "node mount, right", Joining.BOLTED),
                new Connection("front tie rod, inner", gear, "rack end, right", tie, "inner", Joining.BALL_JOINT),
                new Connection("front tie rod, outer", tie, "outer", carrier, "tie rod", Joining.BALL_JOINT));
    }
}
