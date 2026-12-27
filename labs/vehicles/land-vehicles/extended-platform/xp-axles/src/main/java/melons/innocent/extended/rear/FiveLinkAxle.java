package melons.innocent.extended.rear;

import melons.innocent.extended.corner.Corner;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.corner.WheelJoined;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * An independent rear axle of five links a side, made to a platform's points and joined part to part from what holds
 * it out: the subframe, welded from its pieces, bushed to the platform at its four mounts; on each side, the spring's
 * link bushed to its clevis on the subframe and the wheel's carrier on the ball joint pressed into its outer end; the
 * other four links bushed to theirs and to the carrier; the wheel's end on the carrier; the spring, air or coil, on
 * its seat on the spring's link up to the platform; and the damper from the spring's link up to the platform.
 * Said as on the right, the left its mirror.
 *
 * @param points   its points
 * @param subframe its subframe
 * @param standing which spring it stands on
 * @param shapes   what it is shaped with
 */
public record FiveLinkAxle(FiveLinkPoints points, RearSubframe subframe, RearSpring standing, Shapes shapes) {

    /** How its parts are joined, to what {@code holds} it and to each other, in the order they are walked. */
    public List<Connection> joined(final Holds holds, final Corner corner, final Wheel wheel) {
        final Part carrier = corner.carrier();
        final RearLinks links = new RearLinks(points, shapes);
        final Part spring = links.spring();
        final List<Connection> joined = new ArrayList<>(subframe.joined(holds));
        joined.addAll(sprung(links, spring, carrier));
        joined.addAll(guided(links, carrier));
        joined.addAll(new WheelJoined(corner, wheel, points.called()).to(carrier));
        joined.addAll(standing(holds, spring));
        return joined;
    }

    /** The spring's link, from the subframe to the carrier by its ball joint. */
    private List<Connection> sprung(final RearLinks links, final Part spring, final Part carrier) {
        final Part ball = links.springBallJoint();
        return List.of(new Connection(spring.name() + ", inner", subframe.clevis("spring link"), "pivot", spring,
                        "inner", Joining.BUSHED),
                new Connection(spring.name() + ", ball joint", spring, "outer", ball, "ball", Joining.SEATED),
                new Connection(spring.name() + ", outer", ball, "ball", carrier, "spring link",
                        Joining.BALL_JOINT));
    }

    /** The other four, which hold the carrier's way. */
    private List<Connection> guided(final RearLinks links, final Part carrier) {
        final List<Part> others = List.of(links.upperFront(), links.upperRear(), links.lowerFront(), links.toe());
        final List<String> clevises = List.of("upper front link", "upper rear link", "lower front link", "toe link");
        final List<String> at = List.of("upper front", "upper rear", "lower front", "toe link");
        final List<Connection> joined = new ArrayList<>();
        for (int k = 0; k < others.size(); k++) {
            final Part link = others.get(k);
            joined.add(new Connection(link.name() + ", inner", subframe.clevis(clevises.get(k)), "pivot", link,
                    "inner", Joining.BUSHED));
            joined.add(new Connection(link.name() + ", outer", link, "outer", carrier, at.get(k), Joining.BUSHED));
        }
        return joined;
    }

    /** What stands on the spring's link: the spring and the damper. */
    private List<Connection> standing(final Holds holds, final Part spring) {
        final RearSprings springs = new RearSprings(points, standing, shapes);
        final Part stood = springs.spring();
        final Part damper = springs.damper();
        final Holds.Hold springTop = holds.at(Holds.SPRING_TOP);
        final Holds.Hold damperTop = holds.at(Holds.DAMPER_TOP);
        return List.of(new Connection(stood.name() + ", seat", spring, "spring seat", stood, "seat",
                        standing.held()),
                new Connection(stood.name() + ", top", springTop.part(), springTop.point(), stood, "top",
                        standing.held()),
                new Connection(damper.name() + ", foot", spring, "damper", damper, "foot", Joining.BUSHED),
                new Connection(damper.name() + ", top", damperTop.part(), damperTop.point(), damper, "top",
                        Joining.BUSHED));
    }
}
