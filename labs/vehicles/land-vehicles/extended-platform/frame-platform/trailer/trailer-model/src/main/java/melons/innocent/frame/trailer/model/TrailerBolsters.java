package melons.innocent.frame.trailer.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.trailer.spec.ContainerBolster;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a container sits on or against at a container trailer's ends, and what holds it there: at the front an open
 * trough, a pin through its back each side; at the rear a closed one, a lock standing on it each side.
 *
 * @param frame the frame they are of
 */
record TrailerBolsters(ContainerTrailerFrame frame) {

    static final String TOP = "rear bolster plate on top";
    static final String PIN = "container locking pin";
    static final String LOCK = "container twist lock";
    private static final int ROUND = 24;
    /** A locking pin: how thick round, its tip too; how far behind the bolster it reaches, and ahead of its back. */
    private static final double ROD = 2.2;
    private static final double TIP = 1.6;
    private static final double REACH = 7.5;
    private static final double TIP_LONG = 1.2;
    private static final double INTO = 14;
    private static final double ROOM = 0.03;
    /** The plate that guides its front end: how far ahead of the bolster's back, how far round the pin. */
    private static final double GUIDE = 9;
    private static final double GUIDE_WIDE = 5;
    /** Its handle: how thick round, how high, and where. */
    private static final double HANDLE = 0.8;
    private static final double HANDLE_HIGH = 13;
    private static final double HANDLE_AT = 12;
    /** A twist lock: its neck, half across and half along; its head turned across it, and how high both are. */
    private static final double NECK_WIDE = 2.8;
    private static final double NECK_LONG = 5;
    private static final double NECK_HIGH = 2.8;
    private static final double HEAD_WIDE = 5.4;
    private static final double HEAD_SIDE = 5.2;
    private static final double HEAD_HIGH = 8.5;
    private static final double HEAD_TIP = 1.5;

    List<TrailerPiece> pieces() {
        return List.of(front(), rear(), top(), pin(), lock());
    }

    /** How thick the plate on the rear one is. */
    double cover() {
        return frame.thick().of(new FrameParts.BolsterPlate());
    }

    private TrailerPiece front() {
        final ContainerBolster is = frame.front();
        final double thick = frame.thick().of(new FrameParts.FrontBolster());
        final Slabs slabs = new Slabs();
        final double low = is.bottom() + thick;
        final double cut = is.half() - is.cut();
        final double corner = is.front() - is.cut();
        final List<List<Spot>> holes = List.of(hole(is, 1), hole(is, -1));
        final List<Mesh> forms = new ArrayList<>(List.of(
                slabs.up(both(List.of(new Spot(is.half(), is.back()), new Spot(is.half(), corner),
                        new Spot(cut, is.front()))), List.of(), is.bottom(), low),
                slabs.up(ahead(is, thick), List.of(), low, is.top()),
                slabs.along(slabs.oblong(-is.half(), is.half(), low, is.low()), holes, is.back(), is.back() + thick)));
        final List<Spot> end = List.of(new Spot(corner, low), new Spot(corner, is.top()),
                new Spot(is.back() + thick, is.low()), new Spot(is.back() + thick, low));
        for (final int side : List.of(1, -1)) {
            forms.add(slabs.across(end, side > 0 ? is.half() - thick : -is.half(), side > 0 ? is.half()
                    : thick - is.half()));
            forms.add(slabs.along(slabs.oblong(side * is.locks() - GUIDE_WIDE, side * is.locks() + GUIDE_WIDE, low,
                    is.lockUp() + GUIDE_WIDE), List.of(hole(is, side)), is.back() + GUIDE, is.back() + GUIDE + thick));
        }
        return new TrailerPiece(is.name(), new FrameParts.FrontBolster(), Group.FRAME, false, forms);
    }

    /** The front one's front, its corners cut off, from above: its outer line, then back along its inner. */
    private List<Spot> ahead(final ContainerBolster is, final double thick) {
        final double cut = is.half() - is.cut();
        final double corner = is.front() - is.cut();
        final double in = thick * Math.tan(Math.PI / 8);
        return List.of(new Spot(is.half(), corner), new Spot(cut, is.front()), new Spot(-cut, is.front()),
                new Spot(-is.half(), corner), new Spot(thick * Math.sqrt(2) - is.half(), corner),
                new Spot(in - cut, is.front() - thick), new Spot(cut - in, is.front() - thick),
                new Spot(is.half() - thick * Math.sqrt(2), corner));
    }

    private List<Spot> hole(final ContainerBolster is, final int side) {
        return new Outlines(ROUND).circle(new Spot(side * is.locks(), is.lockUp()), ROD + ROOM);
    }

    private TrailerPiece rear() {
        final ContainerBolster is = frame.rear();
        final double thick = frame.thick().of(new FrameParts.RearBolster());
        final double low = is.bottom() + thick;
        final double high = is.top() - cover();
        final Slabs slabs = new Slabs();
        return new TrailerPiece(is.name(), new FrameParts.RearBolster(), false,
                slabs.across(List.of(new Spot(is.front(), is.bottom()), new Spot(is.front(), high),
                        new Spot(is.front() - thick, high), new Spot(is.front() - thick, low),
                        new Spot(is.back() + thick, low), new Spot(is.back() + thick, high),
                        new Spot(is.back(), high), new Spot(is.back(), is.bottom())), -is.half(), is.half()),
                slabs.box(new Vec3(is.half() - thick, low, is.back() + thick), new Vec3(is.half(), high,
                        is.front() - thick)),
                slabs.box(new Vec3(-is.half(), low, is.back() + thick), new Vec3(thick - is.half(), high,
                        is.front() - thick)));
    }

    private TrailerPiece top() {
        final ContainerBolster is = frame.rear();
        return new TrailerPiece(TOP, new FrameParts.BolsterPlate(), false, new Slabs().box(new Vec3(-is.half(),
                is.top() - cover(), is.back()), new Vec3(is.half(), is.top(), is.front())));
    }

    private TrailerPiece pin() {
        final ContainerBolster is = frame.front();
        final Vec3 at = new Vec3(is.locks(), is.lockUp(), is.back());
        final Shapes shapes = new Shapes(ROUND);
        return new TrailerPiece(PIN, new FrameParts.LockingPin(), Group.COUPLING, true, List.of(
                shapes.drum(on(at, 0, TIP_LONG - REACH), on(at, 0, INTO), ROD),
                shapes.drum(on(at, 0, -REACH), on(at, 0, TIP_LONG - REACH), TIP),
                shapes.drum(on(at, ROD, HANDLE_AT), on(at, HANDLE_HIGH, HANDLE_AT), HANDLE)));
    }

    /** One of the rear ones, turned shut: its neck along the trailer, its head across. */
    private TrailerPiece lock() {
        final ContainerBolster is = frame.rear();
        final double x = is.locks();
        final double foot = is.lockUp();
        final double neck = foot + NECK_HIGH;
        final double sides = foot + HEAD_SIDE;
        final double tip = foot + HEAD_HIGH;
        final Slabs slabs = new Slabs();
        return new TrailerPiece(LOCK, new FrameParts.TwistLock(), Group.COUPLING, true, List.of(
                slabs.box(new Vec3(x - NECK_WIDE, foot, is.middle() - NECK_LONG), new Vec3(x + NECK_WIDE, neck,
                        is.middle() + NECK_LONG)),
                slabs.along(List.of(new Spot(x - HEAD_WIDE, neck), new Spot(x + HEAD_WIDE, neck),
                        new Spot(x + HEAD_WIDE, sides), new Spot(x + HEAD_TIP, tip), new Spot(x - HEAD_TIP, tip),
                        new Spot(x - HEAD_WIDE, sides)), List.of(), is.middle() - NECK_WIDE,
                        is.middle() + NECK_WIDE)));
    }

    private Vec3 on(final Vec3 at, final double up, final double ahead) {
        return at.plus(new Vec3(0, up, ahead));
    }

    /** What is drawn on the {@code right}, and its mirror, round. */
    private List<Spot> both(final List<Spot> right) {
        final List<Spot> round = new ArrayList<>(right);
        right.reversed().forEach(s -> round.add(new Spot(-s.u(), s.v())));
        return round;
    }
}
