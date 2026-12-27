package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A front anti-roll bar as it is made: a bar across, turning in two rubbers, an arm from each end of it, and a link
 * from that to what the bar is to be held against. As it is where the axle stands; said as on the right.
 *
 * @param size   how big it is
 * @param held   the middle of its right rubber
 * @param rubber how far round that is
 * @param wide   how long it is across
 * @param end    where its link meets its arm
 * @param other  where the link's other end is
 */
record RollBar(BarSize size, Vec3 held, double rubber, double wide, Vec3 end, Vec3 other) {

    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    /** How stiff steel is in twisting, in newtons to the square millimetre. */
    private static final double TWISTING = 79_000;

    /** The bar, both arms on it. */
    Part bar() {
        final Shapes shapes = new Shapes(ROUND);
        final double most = 2 * size.round() + 0.2;
        final Vec3 arm = end.minus(ACROSS.times(size.in()));
        final List<Mesh> made = new ArrayList<>(List.of(run(arm, shapes)));
        for (final int side : List.of(1, -1)) {
            final Vec3 at = side > 0 ? arm : mirrored(arm);
            made.add(shapes.body(at, most, most, most));
            made.add(shapes.drum(at, at.plus(ACROSS.times(side * (size.in() + size.wide() / 2 + 0.6))), size.pin()));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("rubber, right", held);
        named.put("end, right", end);
        named.put("end, left", mirrored(end));
        return STEEL.part("front anti-roll bar", Group.LINKS, false, named, shapes.joined(made))
                .as(new AxleParts.AntiRollBar());
    }

    private Mesh run(final Vec3 arm, final Shapes shapes) {
        final Vec3 knee = new Vec3(arm.x(), held.y(), held.z());
        final Bends bends = new Bends(List.of(arm, knee, mirrored(knee), mirrored(arm)), size.bent());
        return size.solid() ? shapes.pipe(bends.course().through(), size.round())
                : new BentPipe(bends.course(), size.round(), size.wall(), ROUND).mesh();
    }

    /** How stiff it is, in newtons at each link to the millimetre between them: its twist alone, not its arms. */
    double stiffness() {
        final double out = size.round();
        final double in = out - size.wall();
        final double round = Math.PI / 2 * (out * out * out * out - in * in * in * in);
        final double arm = held.z() - end.z();
        final double across = 2 * (end.x() - size.in());
        // newtons to the square millimetre, on centimetres: ten times as many newtons to the millimetre
        return 10 * TWISTING * round / (across * arm * arm);
    }

    /** The two rubbers it turns in, said together. */
    Part rubbers() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("bracket, right", held);
        return SOFT.part("front anti-roll bar rubbers", Group.LINKS, false, named, new Shapes(ROUND).joined(List.of(
                rubber(held), rubber(mirrored(held))))).as(new AxleParts.AntiRollBarRubbers());
    }

    private Mesh rubber(final Vec3 at) {
        return new Sleeve(at, ACROSS, wide, rubber, size.round() + 0.02, ROUND).mesh();
    }

    /** A link, its foot the lower of its ends. */
    Part link() {
        final Vec3 foot = other.y() < end.y() ? other : end;
        final Vec3 top = other.y() < end.y() ? end : other;
        final Vec3 way = top.minus(foot).unit().times(size.eye() - 0.2);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("top", top);
        return STEEL.part("front anti-roll bar link", Group.LINKS, true, named, new Shapes(ROUND).joined(List.of(
                eye(foot), eye(top), new Shapes(ROUND).drum(foot.plus(way), top.minus(way), size.rod()))))
                .as(new AxleParts.AntiRollBarLink());
    }

    private Mesh eye(final Vec3 at) {
        return new Sleeve(at, ACROSS, size.wide(), size.eye(), size.pin() + 0.03, ROUND).mesh();
    }

    /** How long its links are. */
    double reach() {
        return end.minus(other).length();
    }

    /** What it turns about. */
    Hinge turning() {
        return new Hinge(new Vec3(0, held.y(), held.z()), ACROSS);
    }

    /** Its form with its left arm turned {@code left} radians and its right one {@code right}, twisted between them. */
    Mesh twisted(final double left, final double right) {
        final double knee = end.x() - size.in();
        final Hinge turning = turning();
        final Hinge about = new Hinge(new Vec3(0, 0, 0), ACROSS);
        final Mesh form = bar().form();
        final List<Vec3> at = new ArrayList<>();
        final List<Vec3> facing = new ArrayList<>();
        for (int k = 0; k < form.points().size(); k++) {
            // made in its own frame, which stands at its first point
            final Vec3 p = form.points().get(k).plus(held);
            final double turn = left + (right - left) * Math.clamp((p.x() / knee + 1) / 2, 0, 1);
            at.add(turning.turned(p, turn));
            facing.add(about.turned(form.facings().get(k), turn));
        }
        return new Mesh(at, facing, form.corners(), form.ons());
    }

    private Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }
}
