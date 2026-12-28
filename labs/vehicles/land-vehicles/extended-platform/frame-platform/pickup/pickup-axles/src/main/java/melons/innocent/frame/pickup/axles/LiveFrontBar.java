package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Swung;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.spec.BoltHanger;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Section;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Swept;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

import java.util.ArrayList;
import java.util.List;

/**
 * A live front axle's anti-roll bar. It goes up and down with the axle, turning in two rubbers on that, and its links
 * go up from its arms' ends to the rails: the other way round from one on wishbones, whose bar the frame carries.
 *
 * @param points the axle's points
 */
record LiveFrontBar(LiveFrontPoints points) {

    /** What the axle calls where it turns. */
    static final String HELD = "anti-roll bar, right";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    private static final double THICK = 0.6;

    private BarOnAxle on() {
        return points.axle().bar();
    }

    /** It as it is made. */
    RollBar made() {
        return new RollBar(on().size(), held(), on().rubber(), on().wide() + 0.6, end(), top());
    }

    /** The middle of its right rubber. */
    Vec3 held() {
        return points.end().at(on().out(), -on().under(), -on().behind());
    }

    /** Where its right link is bolted to the frame. */
    Vec3 top() {
        final BoltHanger hanger = points.mounts().link();
        return new Vec3(hanger.out(), hanger.up(), hanger.along());
    }

    /** Where its right arm meets that. */
    private Vec3 end() {
        return new Vec3(top().x(), points.middle().y() - on().ends(), top().z());
    }

    /** What the axle holds it in: on each side a saddle round its rubber and an arm to that from the tube. */
    List<Mesh> brackets() {
        final List<Mesh> all = new ArrayList<>();
        final Section section = new Section(on().wide(), 3, 4);
        for (final int side : List.of(1, -1)) {
            final Vec3 at = side > 0 ? held() : points.mirrored(held());
            final Vec3 tube = new Vec3(at.x(), points.middle().y(), points.middle().z());
            final Vec3 way = at.minus(tube).unit();
            all.add(new Swept(new Course(List.of(tube.plus(way.times(points.axle().housing().tube() - 0.5)),
                    at.minus(way.times(on().rubber() + THICK / 2))), 2), List.of(section, section), ROUND).mesh());
            all.add(new Sleeve(at, ACROSS, on().wide(), on().rubber() + THICK, on().rubber() + 0.02, ROUND).mesh());
        }
        return all;
    }

    /** How it is joined to the {@code axle} and to {@code frame}. */
    List<Connection> joined(final InFrame frame, final Part axle) {
        final Part rubbers = made().rubbers();
        final Part bar = made().bar();
        final Part link = made().link();
        return List.of(new Connection(rubbers.name(), axle, HELD, rubbers, "bracket, right", Joining.SEATED),
                new Connection("front anti-roll bar in its rubbers", rubbers, "bracket, right", bar, "rubber, right",
                        Joining.BUSHED),
                new Connection("front anti-roll bar link, foot", bar, "end, right", link, "foot", Joining.BUSHED),
                new Connection("front anti-roll bar link, top", frame.named(points.mounts().link().name()), "bolt",
                        link, "top", Joining.BUSHED));
    }

    /** How far its right arm is turned in its rubbers with the {@code axle} there, its link as long as it is. */
    double turn(final Moved axle) {
        final Hinge turning = new Hinge(axle.of(made().turning().at()), axle.turned(ACROSS));
        return turning.reaching(axle.of(end()), top(), made().reach()).orElseThrow(
                () -> new IllegalArgumentException("the link does not reach"));
    }

    /** Its form then, still to be moved as the axle is. */
    Mesh twisted(final Moved axle) {
        return made().twisted(turn(axle.mirrored()), turn(axle));
    }

    /** Where its right arm's end has got to. */
    Vec3 end(final Moved axle) {
        return axle.of(made().turning().turned(end(), turn(axle)));
    }

    /** Where its right link has. */
    Moved linked(final Moved axle) {
        return new Swung(top(), end(), top(), end(axle)).moved();
    }
}
