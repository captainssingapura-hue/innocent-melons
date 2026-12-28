package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.Squeezed;

/**
 * One of a pushrod engine's valves and the line of parts that works it, where they are and how each has moved with the
 * valve lifted so far ({@link RockerLine}); what each is made as is {@link RockerParts}.
 *
 * @param head  how the head is laid out
 * @param bank  its bank, from nought
 * @param k     its cylinder in its bank, from nought at the front
 * @param inlet an inlet valve, or an exhaust
 */
record PushrodValve(PushrodHead head, int bank, int k, boolean inlet) {
    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    /** What {@code what} of its is called, after its cylinder: inlet lifter 1.2. */
    String called(final String what) {
        return (inlet ? "inlet " : "exhaust ") + what + " " + (bank + 1) + "." + (k + 1);
    }

    /** How it is worked. */
    RockerLine line() {
        return new RockerLine(head, inlet);
    }

    /** Where {@code p}, across and up in its own plane, is in the block's frame. */
    Vec3 at(final Spot p) {
        return head.at(bank, k, new Vec3(p.u(), p.v(), head.along(bank, inlet)));
    }

    /** Where its pushrod passes {@code high} over the deck, its valve shut. */
    Vec3 passing(final double high) {
        final Spot foot = line().foot(0);
        final Spot top = line().top(0);
        final double t = (high - foot.v()) / (top.v() - foot.v());
        return at(new Spot(foot.u() + t * (top.u() - foot.u()), high));
    }

    /** The point {@code s} up its stem from its seat. */
    Vec3 up(final double s) {
        return head.at(bank, k, head.seat(bank, inlet).plus(head.axis().times(s)));
    }

    /** The way up its stem. */
    Vec3 way() {
        return head.way(bank, head.axis()).unit();
    }

    /** How far the valve has moved, lifted {@code lift}. */
    Mat4 lifted(final double lift) {
        return new Mat4(way().times(-lift));
    }

    /** How far its spring has been squeezed, its seat {@code foot} up the stem and it {@code fitted} long before. */
    Mat4 squeezed(final double lift, final double foot, final double fitted) {
        return new Squeezed(up(foot), way(), fitted).by(lift);
    }

    /** How far the lifter has. */
    Mat4 raised(final double lift) {
        return new Mat4(at(line().foot(lift)).minus(at(line().foot(0))));
    }

    /** How far the pushrod has: its foot with the lifter, its top with the rocker. */
    Mat4 pushed(final double lift) {
        return carried(line().foot(0), line().top(0), line().foot(lift), line().top(lift));
    }

    /** How far the rocker has, about its pivot. */
    Mat4 rocked(final double lift) {
        return carried(line().pivot(), line().nose(0), line().pivot(), line().nose(lift));
    }

    /** What carries the line from {@code a} to {@code b} to the one from {@code c} to {@code d}, as long. */
    private Mat4 carried(final Spot a, final Spot b, final Spot c, final Spot d) {
        final Vec3 from = at(b).minus(at(a));
        final Vec3 to = at(d).minus(at(c));
        final double turned = Math.toDegrees(Math.atan2(to.y(), to.x()) - Math.atan2(from.y(), from.x()));
        return new Mat4(at(c)).times(new Turned(ALONG, turned).matrix()).times(new Mat4(at(a).times(-1)));
    }
}
