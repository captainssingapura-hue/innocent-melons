package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Tipped;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.model.Slung;
import melons.innocent.frame.pickup.spec.BarBracket;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

import java.util.List;

/**
 * The light pickup's front anti-roll bar: across under the rails, turning in two rubbers ahead of the front
 * crossmember, an arm back from each end, and a link down from that to the lower wishbone. With both wheels up as far
 * it only turns; with one up it is twisted, and holds the frame from leaning.
 *
 * @param points the axle's points
 */
record AntiRollBar(FrontPoints points) {

    /** How long its links are, eye to eye. */
    private static final double LINK = 13;

    /** Where the link meets the arm's end, on the right, standing. */
    Vec3 end() {
        return points.antiRollLink().plus(new Vec3(0, LINK, 0));
    }

    /** It as it is made. */
    RollBar made() {
        final BarBracket held = points.frame().antiRollBar().orElseThrow();
        return new RollBar(new BarSize(), new Vec3(held.out(), held.up(), held.along()), held.round(),
                held.wide() + 0.6, end(), points.antiRollLink());
    }

    /** How it is joined to {@code frame} and to the {@code lower} wishbone. */
    List<Connection> joined(final InFrame frame, final Part lower) {
        final RollBar made = made();
        final Part rubbers = made.rubbers();
        final Part bar = made.bar();
        final Part link = made.link();
        final String held = points.frame().antiRollBar().orElseThrow().name();
        return List.of(new Connection("front anti-roll bar rubbers", frame.named(held), Slung.BAR, rubbers,
                        "bracket, right", Joining.SEATED),
                new Connection("front anti-roll bar in its rubbers", rubbers, "bracket, right", bar, "rubber, right",
                        Joining.BUSHED),
                new Connection("front anti-roll bar link, foot", lower, "anti-roll link", link, "foot",
                        Joining.BALL_JOINT),
                new Connection("front anti-roll bar link, top", link, "top", bar, "end, right", Joining.BALL_JOINT));
    }

    /** Where its right arm has got to with the lower wishbone gone {@code lower}, the link as long as it is. */
    Moved arm(final Moved lower) {
        final Hinge turning = made().turning();
        final double turn = turn(lower);
        return new Moved(p -> turning.turned(p, turn));
    }

    private double turn(final Moved lower) {
        return made().turning().reaching(end(), lower.of(points.antiRollLink()), LINK).orElseThrow(
                () -> new IllegalArgumentException("the link does not reach"));
    }

    /**
     * Its form with the left lower wishbone gone {@code left}, said as a right one, and the right one {@code right}.
     */
    Mesh twisted(final Moved left, final Moved right) {
        return made().twisted(turn(left), turn(right));
    }

    /** Where the right link has got to then. */
    Moved linked(final Moved lower) {
        final Vec3 foot = points.antiRollLink();
        final Vec3 on = lower.of(foot).minus(foot);
        final Moved tipped = new Tipped(foot, end(), arm(lower).of(end()).minus(on)).moved();
        return new Moved(p -> tipped.of(p).plus(on));
    }
}
