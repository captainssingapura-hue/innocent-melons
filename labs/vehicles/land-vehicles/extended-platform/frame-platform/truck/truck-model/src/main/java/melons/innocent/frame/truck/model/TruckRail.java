package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.Channel;
import melons.innocent.frame.model.Places;
import melons.innocent.frame.model.Run;
import melons.innocent.frame.model.Section;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.truck.spec.ChannelSize;
import melons.innocent.frame.truck.spec.CouplingMounts;
import melons.innocent.frame.truck.spec.EndBar;
import melons.innocent.frame.truck.spec.EyeHanger;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
import melons.innocent.frame.truck.spec.Horn;
import melons.innocent.frame.truck.spec.HungMounts;
import melons.innocent.frame.truck.spec.SteerMounts;
import melons.innocent.frame.truck.spec.StepMounts;
import melons.innocent.frame.truck.spec.TandemMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's rail, one each side, said as the right one: an open channel from end to end, its web outside and its
 * flanges in, coming in a little behind the cab. Its own frame is over the front axle, down the frame's middle, halfway
 * up it. Its points: where each crossmember meets its web's inner side, where the front horn is on its outer, and where
 * what carries and steers the front axle, and what carries the rear ones, the exhaust, the tanks, the steps and the
 * trailer's coupling, is.
 *
 * @param frame the frame it is of
 */
public record TruckRail(TruckFrame frame) {

    private static final int ROUND = 24;
    /** How far apart the places along it is drawn between are, at most. */
    private static final double APART = 5;

    /** It. */
    public Part part() {
        final List<Point> points = new ArrayList<>();
        for (final GussetedCrossmember c : frame.crossmembers()) {
            points.add(new Point(c.name(), new Vec3(frame.inside(c.along()), c.up(), c.along())));
        }
        frame.dipped().forEach(bar -> points.add(new Point(bar.name(), new Vec3(frame.inside(bar.along()), 0,
                bar.along()))));
        frame.mounts().forEach(by -> points.add(new Point(by.name(), new Vec3(frame.inside(by.along()),
                by.up() - frame.middle(), by.along()))));
        points.add(new Point(EndBar.NAME, new Vec3(frame.inside(frame.back()), 0, frame.back())));
        points.add(new Point(Horn.NAME, new Vec3(frame.across().at(0).far(), 0, frame.front())));
        points.addAll(steer());
        frame.rear().forEach(by -> points.addAll(rear(by)));
        frame.exhaust().arms().forEach(by -> points.add(new Point(by.name(), beside(frame.middle(), by.along()))));
        frame.exhaust().pipes().forEach(by -> points.add(new Point(by.name(), beside(frame.middle(), by.along()))));
        points.addAll(hung(frame.hung()));
        new StepMounts().all().forEach(by -> points.add(new Point(by.name(), beside(frame.middle(), by.along()))));
        List.of(frame.cab().front(), frame.cab().rear().ledge())
                .forEach(by -> points.add(new Point(by.name(), new Vec3(by.in() ? frame.inside(by.along())
                        : frame.across().at(by.along()).far(), 0, by.along()))));
        frame.body().ifPresent(by -> {
            by.brackets().forEach(b -> points.add(new Point(b.name(), beside(frame.middle(), b.along()))));
            by.plates().forEach(p -> points.add(new Point(p.name(), beside(frame.middle(), p.along()))));
        });
        frame.coupling().ifPresent(by -> points.add(new Point(CouplingMounts.ANGLE, beside(frame.middle(),
                by.along()))));
        return new Part("rail", Group.FRAME, true, points, channel().mesh(), new Made(Material.STEEL, false))
                .as(new FrameParts.ChannelRail());
    }

    /** Where what carries and steers the front axle is on it: under it, and on its web's outer side. */
    private List<Point> steer() {
        final SteerMounts by = frame.steer();
        final List<Point> points = new ArrayList<>();
        for (final EyeHanger hanger : List.of(by.front(), by.back())) {
            points.add(new Point(hanger.name(), new Vec3(hanger.out(), -frame.rail().high() / 2, hanger.along())));
        }
        points.add(new Point(by.damper().name(), beside(by.damper().up(), by.damper().along())));
        points.add(new Point(SteerMounts.GEAR, beside(by.gearUp(), by.gear())));
        return points;
    }

    /** Where what carries the tanks is on it. */
    private List<Point> hung(final HungMounts by) {
        final List<Point> points = new ArrayList<>();
        by.cradles().forEach(c -> points.add(new Point(c.name(), new Vec3(
                frame.across().at(c.along() + c.wide() / 2).far(), 0, c.along()))));
        by.rings().forEach(r -> points.add(new Point(r.name(), beside(frame.middle(), r.along()))));
        by.trays().forEach(t -> points.add(new Point(t.name(), new Vec3(frame.across().at(t.along() + t.length() / 2)
                .far(), 0, t.along()))));
        return points;
    }

    /** Where what carries a rear axle is on it: under it, on its web's outer side, and inside that. */
    private List<Point> rear(final TandemMounts by) {
        final double under = -frame.rail().high() / 2;
        return List.of(new Point(by.hanger().name(), new Vec3(by.hanger().out(), under, by.hanger().along())),
                new Point(by.shelf().name(), new Vec3(by.shelf().out(), under, by.shelf().along())),
                new Point(by.damper().name(), beside(by.damper().up(), by.damper().along())),
                new Point(by.rod().name(), new Vec3(frame.inside(by.rod().along()), by.rod().up() - frame.middle(),
                        by.rod().along())));
    }

    private Vec3 beside(final double up, final double along) {
        return new Vec3(frame.across().at(along).far(), up - frame.middle(), along);
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(0, frame.middle(), 0);
    }

    /** What it is made as. */
    Channel channel() {
        final ChannelSize size = frame.rail();
        final List<Hole> holes = frame.holes();
        final Run run = new Run(along -> new Section(frame.across().at(along).near(), frame.across().at(along).far(),
                -size.high() / 2, size.high() / 2), frame.front(), frame.back());
        final List<Double> cuts = new Places(frame.back(), frame.front(), APART, holes.stream()
                .map(h -> new Places.Span(h.along(), h.length())).toList()).all().reversed();
        return new Channel(run, cuts, true, along -> size.flange(), frame.thick().of(new FrameParts.ChannelRail()),
                size.bend(), holes.stream().map(h -> new Outlines(ROUND).slot(new Spot(h.along(), h.up()), h.length(),
                h.high())).toList());
    }
}
