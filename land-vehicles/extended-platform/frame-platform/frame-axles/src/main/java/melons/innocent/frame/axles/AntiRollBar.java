package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.BentPipe;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Tipped;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.BarBracket;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The front anti-roll bar: a hollow steel bar across under the rails, turning in two rubbers ahead of the front
 * crossmember, an arm back from each end, and a link down from that to the lower wishbone. With both wheels up as far
 * it only turns; with one up it is twisted, and holds the frame from leaning. As thick as some light pickups' is, 36
 * mm; the rest chosen.
 *
 * @param points the axle's points
 */
record AntiRollBar(FrontPoints points) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    private static final double BAR = 1.8;
    private static final double WALL = 0.45;
    private static final double BENT = 5;
    /** How long its links are, eye to eye; how far inboard of them its arms are; the pins and the eyes on them. */
    private static final double LINK = 13;
    private static final double IN = 3.3;
    private static final double PIN = 0.75;
    private static final double EYE = 1.5;
    private static final double EYE_LONG = 1.8;
    /** How stiff steel is in twisting, in newtons to the square millimetre. */
    private static final double TWISTING = 79_000;

    /** Where the link meets the arm's end, on the right, standing. */
    Vec3 end() {
        return points.antiRollLink().plus(new Vec3(0, LINK, 0));
    }

    /** The bar, both arms on it. */
    Part bar() {
        final Shapes shapes = new Shapes(ROUND);
        final BarBracket held = points.frame().antiRollBar();
        final Vec3 arm = end().minus(ACROSS.times(IN));
        final Vec3 knee = new Vec3(arm.x(), held.up(), held.along());
        final List<Mesh> made = new ArrayList<>(List.of(new BentPipe(new Bends(List.of(arm, knee, mirrored(knee),
                mirrored(arm)), BENT).course(), BAR, WALL, ROUND).mesh()));
        for (final int side : List.of(1, -1)) {
            final Vec3 at = side > 0 ? arm : mirrored(arm);
            made.add(shapes.body(at, 2 * BAR + 0.2, 2 * BAR + 0.2, 2 * BAR + 0.2));
            made.add(shapes.drum(at, at.plus(ACROSS.times(side * (IN + EYE_LONG / 2 + 0.6))), PIN));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rubber, right", new Vec3(held.out(), held.up(), held.along()));
        named.put("end, right", end());
        named.put("end, left", mirrored(end()));
        return STEEL.part("front anti-roll bar", Group.LINKS, false, named, shapes.joined(made))
                .as(new AxleParts.AntiRollBar());
    }

    /** How stiff it is, in newtons at each link to the millimetre between them: its twist alone, not its arms. */
    double stiffness() {
        final double in = BAR - WALL;
        final double round = Math.PI / 2 * (BAR * BAR * BAR * BAR - in * in * in * in);
        final double arm = points.frame().antiRollBar().along() - end().z();
        final double across = 2 * (end().x() - IN);
        // newtons to the square millimetre, on centimetres: ten times as many newtons to the millimetre
        return 10 * TWISTING * round / (across * arm * arm);
    }

    /** The two rubbers it turns in, said together. */
    Part rubbers() {
        final BarBracket held = points.frame().antiRollBar();
        final Vec3 right = new Vec3(held.out(), held.up(), held.along());
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("bracket, right", right);
        return SOFT.part("front anti-roll bar rubbers", Group.LINKS, false, named, new Shapes(ROUND).joined(List.of(
                rubber(right, held), rubber(mirrored(right), held)))).as(new AxleParts.AntiRollBarRubbers());
    }

    private Mesh rubber(final Vec3 at, final BarBracket held) {
        return new Sleeve(at, ACROSS, held.wide() + 0.6, held.round(), BAR + 0.02, ROUND).mesh();
    }

    /** A link, said as the right one. */
    Part link() {
        final Vec3 foot = points.antiRollLink();
        final Vec3 up = new Vec3(0, 1, 0);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("top", end());
        return STEEL.part("front anti-roll bar link", Group.LINKS, true, named, new Shapes(ROUND).joined(List.of(
                new Sleeve(foot, ACROSS, EYE_LONG, EYE, PIN + 0.03, ROUND).mesh(),
                new Sleeve(end(), ACROSS, EYE_LONG, EYE, PIN + 0.03, ROUND).mesh(),
                new Shapes(ROUND).drum(foot.plus(up.times(EYE - 0.2)), end().minus(up.times(EYE - 0.2)), 0.7))))
                .as(new AxleParts.AntiRollBarLink());
    }

    /** How it is joined to {@code frame} and to the {@code lower} wishbone. */
    List<Connection> joined(final InFrame frame, final Part lower) {
        final Part rubbers = rubbers();
        final Part bar = bar();
        final Part link = link();
        return List.of(new Connection("front anti-roll bar rubbers", frame.named(points.frame().antiRollBar().name()),
                        Slung.BAR, rubbers, "bracket, right", Joining.SEATED),
                new Connection("front anti-roll bar in its rubbers", rubbers, "bracket, right", bar, "rubber, right",
                        Joining.BUSHED),
                new Connection("front anti-roll bar link, foot", lower, "anti-roll link", link, "foot",
                        Joining.BALL_JOINT),
                new Connection("front anti-roll bar link, top", link, "top", bar, "end, right", Joining.BALL_JOINT));
    }

    /** Where its right arm has got to with the lower wishbone gone {@code lower}, the link as long as it is. */
    Moved arm(final Moved lower) {
        final Hinge turning = turning();
        final double turn = turn(lower);
        return new Moved(p -> turning.turned(p, turn));
    }

    private Hinge turning() {
        final BarBracket held = points.frame().antiRollBar();
        return new Hinge(new Vec3(0, held.up(), held.along()), ACROSS);
    }

    private double turn(final Moved lower) {
        return turning().reaching(end(), lower.of(points.antiRollLink()), LINK).orElseThrow(
                () -> new IllegalArgumentException("the link does not reach"));
    }

    /**
     * Its form with the left lower wishbone gone {@code left}, said as a right one, and the right one {@code right}.
     */
    Mesh twisted(final Moved left, final Moved right) {
        final double from = turn(left);
        final double to = turn(right);
        final Vec3 knee = end().minus(ACROSS.times(IN));
        final Hinge turning = turning();
        final Hinge about = new Hinge(new Vec3(0, 0, 0), ACROSS);
        final Part bar = bar();
        final Mesh form = bar.form();
        // made in its own frame, which stands at its first point
        final Vec3 stands = new Vec3(points.frame().antiRollBar().out(), points.frame().antiRollBar().up(),
                points.frame().antiRollBar().along());
        final List<Vec3> at = new ArrayList<>();
        final List<Vec3> facing = new ArrayList<>();
        for (int k = 0; k < form.points().size(); k++) {
            final Vec3 p = form.points().get(k).plus(stands);
            final double across = Math.clamp((p.x() / knee.x() + 1) / 2, 0, 1);
            final double turn = from + (to - from) * across;
            at.add(turning.turned(p, turn));
            facing.add(about.turned(form.facings().get(k), turn));
        }
        return new Mesh(at, facing, form.corners(), form.ons());
    }

    /** Where the right link has got to then. */
    Moved linked(final Moved lower) {
        final Vec3 foot = points.antiRollLink();
        final Vec3 on = lower.of(foot).minus(foot);
        final Moved tipped = new Tipped(foot, end(), arm(lower).of(end()).minus(on)).moved();
        return new Moved(p -> tipped.of(p).plus(on));
    }

    private Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }
}
