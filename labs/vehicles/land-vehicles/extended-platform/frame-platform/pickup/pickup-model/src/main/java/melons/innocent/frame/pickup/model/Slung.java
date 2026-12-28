package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.BarBracket;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RodHook;
import melons.innocent.frame.pickup.spec.StrapHanger;
import melons.innocent.frame.pickup.spec.TankBracket;
import melons.innocent.frame.pickup.spec.Underslung;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What a frame carries for its fuel tank, its exhaust and its front anti-roll bar, on its crossmembers. The own frame
 * of each part is at its crossmember's middle.
 *
 * @param frame the frame it is of
 */
public record Slung(PickupFrame frame) {

    /** The point of each on its crossmember; a hook's pin. */
    static final String MEMBER = "crossmember";
    public static final String PIN = "pin";
    /** Where the front anti-roll bar is in its bracket on the right. */
    public static final String BAR = "bar, right";
    private static final double GAP = 0.05;
    private static final double WIDE = 7;
    private static final double ROD = 0.55;

    /** How each is joined to its crossmember, one of those {@code joined} already. */
    List<Connection> on(final List<Connection> joined) {
        final List<Connection> made = new ArrayList<>();
        final Underslung under = frame.underslung();
        under.tank().forEach(b -> made.add(welded(joined, b.crossmember(), bracket(b))));
        under.hangers().forEach(h -> made.add(welded(joined, h.crossmember(), hanger(h))));
        under.exhaust().forEach(h -> made.add(welded(joined, h.crossmember(), hook(h))));
        frame.antiRollBar().ifPresent(b -> made.add(welded(joined, b.crossmember(), saddles(b))));
        return made;
    }

    private Connection welded(final List<Connection> joined, final String crossmember, final Part part) {
        final Part on = joined.stream().flatMap(c -> Stream.of(c.carried(), c.carrier()))
                .filter(p -> p.name().equals(crossmember)).findFirst().orElseThrow();
        return new Connection(part.name() + " on the crossmember", on, Crossbar.MIDDLE, part, MEMBER, Joining.WELDED);
    }

    /**
     * What holds the tank at one end. Its points: under the end of each tongue, and on each plate where a strap is
     * bolted, each numbered from the left.
     */
    public Part bracket(final TankBracket is) {
        final Crossmember member = member(is.crossmember());
        final double thick = frame.thick().of(new FrameParts.FuelTankBracket());
        final double side = Math.signum(is.reach());
        final double plate = member.along() + side * (member.wide() / 2 + GAP + thick / 2);
        final Vec3 at = at(member);
        final Shapes shapes = new Shapes(12);
        final List<Point> points = new ArrayList<>(List.of(new Point(MEMBER, new Vec3(0, 0, 0))));
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < is.outs().size(); k++) {
            final double out = is.outs().get(k);
            made.add(shapes.box(new Vec3(out, (is.bottom() + is.top()) / 2, plate).minus(at), WIDE,
                    is.top() - is.bottom(), thick));
            final Vec3 tongue = new Vec3(out, is.tongue() + thick / 2, plate + side * thick / 2 + is.reach() / 2);
            made.add(shapes.box(tongue.minus(at), WIDE, thick, Math.abs(is.reach())));
            points.add(new Point("tongue " + (k + 1), new Vec3(out, is.tongue(), plate + is.reach()).minus(at)));
            points.add(new Point("strap " + (k + 1), new Vec3(out, is.strap(), plate + side * thick / 2).minus(at)));
        }
        return new Part(is.name(), Group.FRAME, false, points, shapes.joined(made), new Made(Material.STEEL, false))
                .as(new FrameParts.FuelTankBracket());
    }

    /** What a strap across under the tank hangs from. Its points: where that is bolted to each plate, from the left. */
    public Part hanger(final StrapHanger is) {
        final double thick = frame.thick().of(new FrameParts.FuelTankBracket());
        final Crossmember member = member(is.crossmember());
        final Vec3 at = at(member);
        final Shapes shapes = new Shapes(12);
        final List<Point> points = new ArrayList<>(List.of(new Point(MEMBER, new Vec3(0, 0, 0))));
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < is.plates().size(); k++) {
            final StrapHanger.Hung plate = is.plates().get(k);
            final double middle = plate.out() + (k == 0 ? -1 : 1) * thick / 2;
            made.add(shapes.box(new Vec3(middle, (is.bottom() + plate.top()) / 2, member.along()).minus(at), thick,
                    plate.top() - is.bottom(), is.wide()));
            points.add(new Point("strap " + (k + 1), new Vec3(plate.out(), is.strap(), member.along()).minus(at)));
        }
        return new Part(is.name(), Group.FRAME, false, points, shapes.joined(made), new Made(Material.STEEL, false))
                .as(new FrameParts.FuelTankBracket());
    }

    /** What the front anti-roll bar turns in, both sides; its point, the bar's middle in the right one. */
    Part saddles(final BarBracket is) {
        final Crossmember member = member(is.crossmember());
        final double thick = frame.thick().of(new FrameParts.AntiRollBarBracket());
        final Vec3 at = at(member);
        final double face = member.along() + member.wide() / 2 + GAP;
        final double shelf = is.up() + is.round() + thick;
        final double ends = is.along() + is.round() / 2;
        final Shapes shapes = new Shapes(24);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final Vec3 bar = new Vec3(side * is.out(), is.up(), is.along());
            made.add(new Sleeve(bar.minus(at), new Vec3(1, 0, 0), is.wide(), is.round() + thick, is.round() + 0.02, 24)
                    .mesh());
            made.add(shapes.box(new Vec3(bar.x(), shelf + thick / 2, (face + ends) / 2).minus(at), is.wide(), thick,
                    ends - face));
            made.add(shapes.box(new Vec3(bar.x(), shelf + 3.5, face + thick / 2).minus(at), is.wide(), 7, thick));
        }
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(MEMBER, new Vec3(0, 0, 0)),
                new Point(BAR, new Vec3(is.out(), is.up(), is.along()).minus(at))), shapes.joined(made),
                new Made(Material.STEEL, false)).as(new FrameParts.AntiRollBarBracket());
    }

    /** A hook the exhaust hangs from. */
    public Part hook(final RodHook is) {
        final Vec3 at = at(member(is.crossmember()));
        final List<Vec3> bends = is.bends().stream().map(b -> new Vec3(b.out(), b.up(), b.along()).minus(at)).toList();
        final Vec3 pin = bends.getLast().plus(bends.get(bends.size() - 2)).times(0.5);
        return new Part(is.name(), Group.FRAME, false, List.of(new Point(MEMBER, new Vec3(0, 0, 0)),
                new Point(PIN, new Vec3(bends.getLast().x() + 1.7, pin.y(), pin.z()))),
                new Shapes(16).pipe(bends, ROD), new Made(Material.STEEL, false)).as(new FrameParts.ExhaustHook());
    }

    /** Where the own frame of what is on {@code crossmember} stands in the frame's. */
    public Vec3 at(final String crossmember) {
        return at(member(crossmember));
    }

    private Crossmember member(final String name) {
        return frame.crossmembers().stream().filter(c -> c.name().equals(name)).findFirst().orElseThrow();
    }

    private Vec3 at(final Crossmember member) {
        final Crossbar bar = new Crossbar(frame, member);
        return bar.at().plus(bar.part().point(Crossbar.MIDDLE).at());
    }
}
