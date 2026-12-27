package melons.innocent.glm.model;

import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.rear.AirSpring;
import melons.innocent.extended.rear.FiveLinkAxle;
import melons.innocent.extended.rear.Holds;
import melons.innocent.extended.rear.RearSubframe;
import melons.innocent.extended.rear.SubframeRun;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.wheels.Rim;
import melons.innocent.vehiclelab.wheels.RimDesign;

import java.util.List;

/**
 * The GLM platform's rear axle, a five-link axle, made to a car's figures and joined part to part from the underbody
 * out: the subframe, welded from its pieces, bushed to the underbody at its four mounts; on each side, the spring's
 * link bushed to its clevis on the subframe and the wheel's carrier on the ball joint pressed into its outer end; the
 * other four links bushed to theirs and to the carrier; the hub turning in
 * the carrier, the disc bolted to the hub and the caliper to the carrier; the wheel bolted to the hub and the tyre
 * seated on it; the air spring on its seat on the spring's link up to the underbody; and the damper from the spring's
 * link up to the underbody. Said as on the right, the left its mirror.
 *
 * @param proportions the car's figures
 * @param rim         its wheels' rims' design
 */
public record RearAxle(Proportions proportions, RimDesign rim) {

    /** How many flat sides its round parts are round in. */
    private static final int ROUND = 24;

    /** A large SUV's. */
    public RearAxle() {
        this(new Proportions());
    }

    /** Made to {@code proportions}, on spoked rims. */
    public RearAxle(final Proportions proportions) {
        this(proportions, RimDesign.SPOKED);
    }

    /** It, as a platform to be put together, the underbody's rear its root. */
    public Platform platform() {
        final Part body = new RearBody(new RearPoints(proportions), new Shapes(ROUND)).part();
        return new Platform("the GLM platform's rear axle", body, joined(body));
    }

    /** How its parts are joined to {@code body}, in the order they are walked. */
    List<Connection> joined(final Part body) {
        final RearPoints points = new RearPoints(proportions);
        final Shapes shapes = new Shapes(ROUND);
        final Rim made = rim.rim(shapes);
        final Corner corner = new Corner(points, shapes, made.inside(proportions.wheel()));
        return new FiveLinkAxle(points, new RearSubframe(points, new SubframeRun()), new AirSpring(), shapes).joined(
                what -> new Holds.Hold(body, what + ", right"), corner,
                new Wheel(proportions.wheel(), points, shapes, made));
    }
}
