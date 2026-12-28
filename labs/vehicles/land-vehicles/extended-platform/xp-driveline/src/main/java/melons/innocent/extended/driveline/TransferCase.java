package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Casing;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A two-speed transfer case, bolted behind a gearbox: the housing round its low gears, a flat case behind for the chain
 * across to its front output, down to the left, and a tail to its rear one, a flange on each. The gears, the chain and
 * the motor that shifts it are not drawn.
 *
 * @param gearbox where it is bolted to the gearbox, on its shaft's line
 * @param size    how big it is
 * @param shapes  what it is shaped with
 */
public record TransferCase(Vec3 gearbox, CaseSize size, Shapes shapes) {

    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Vec3 BEHIND = new Vec3(0, 0, -1);
    private static final int ROUND = 32;
    private static final double WALL = 0.6;

    /** What the rear propeller shaft is bolted to. */
    public Flange rear() {
        return new Flange(at(size.rear()), BEHIND);
    }

    /** What the front one is. */
    public Flange front() {
        return new Flange(across(size.front()), BEHIND.times(-1));
    }

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("gearbox", gearbox);
        named.put("rear output", rear().at());
        named.put("front output", front().at());
        return CAST.part("transfer case", Group.DRIVELINE, false, named, form()).as(new DriveParts.TransferCase());
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>();
        made.add(ring(at(0.6), 1.2, size.bolted(), size.bolted() - 1.1));
        made.add(new Casing(List.of(new Spot(0, size.bolted() - 0.5), new Spot(3, size.main() - 0.5),
                new Spot(size.from() + 0.2, size.main() - 0.5)), WALL).mesh(gearbox, BEHIND));
        made.addAll(chain());
        made.add(new Casing(List.of(new Spot(0, 8), new Spot(5, 6), new Spot(11, 4.2)), WALL)
                .mesh(at(size.to() - 0.1), BEHIND));
        made.add(ring(at(size.to() + 10.4), 1, 4, size.shaft() + 0.1));
        made.add(shapes.drum(at(size.to()), at(size.rear()), size.shaft()));
        made.add(shapes.drum(at(size.rear() - 1.2), at(size.rear()), size.rearPlate()));
        made.add(new Casing(List.of(new Spot(0, 6.2), new Spot(7, 4.4)), WALL).mesh(across(size.from() + 0.1),
                BEHIND.times(-1)));
        made.add(ring(across(size.from() - 6.4), 1, 4.2, size.shaft() + 0.1));
        made.add(shapes.drum(across(size.front()), across(size.to() - 1), size.shaft()));
        made.add(shapes.drum(across(size.front()), across(size.front() + 1.2), size.frontPlate()));
        return shapes.joined(made);
    }

    /** The flat case the chain runs in: its wall round, and its front and its back, open for the shafts. */
    private List<Mesh> chain() {
        final List<Spot> outside = round(0);
        final Vec3 across = new Vec3(1, 0, 0);
        final Vec3 up = new Vec3(0, 1, 0);
        final Outlines outlines = new Outlines(ROUND);
        final Spot front = new Spot(-size.left(), -size.down());
        return List.of(new Plate(outside, List.of(round(WALL)), at((size.from() + size.to()) / 2), across, up,
                        size.to() - size.from()).mesh(),
                new Plate(outside, List.of(outlines.circle(new Spot(0, 0), size.main() - 1.5),
                        outlines.circle(front, 3)),
                        at(size.from() + WALL / 2), across, up, WALL).mesh(),
                new Plate(outside, List.of(outlines.circle(new Spot(0, 0), 3)), at(size.to() - WALL / 2), across, up,
                        WALL).mesh());
    }

    /** Round both shafts and straight between, {@code in} from the outside. */
    private List<Spot> round(final double in) {
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k < 2 * ROUND; k++) {
            final double turn = Math.PI * (k + 0.5) / ROUND;
            final double u = Math.cos(turn);
            final double v = Math.sin(turn);
            final boolean main = size.main() > -size.left() * u - size.down() * v + size.round();
            final double out = (main ? size.main() : size.round()) - in;
            spots.add(new Spot((main ? 0 : -size.left()) + out * u, (main ? 0 : -size.down()) + out * v));
        }
        return spots;
    }

    private Mesh ring(final Vec3 middle, final double length, final double outer, final double inner) {
        return new Sleeve(middle, BEHIND, length, outer, inner, ROUND).mesh();
    }

    /** The place {@code along} behind the gearbox on its shaft's line; and on the front output's. */
    private Vec3 at(final double along) {
        return gearbox.plus(BEHIND.times(along));
    }

    private Vec3 across(final double along) {
        return at(along).plus(new Vec3(-size.left(), -size.down(), 0));
    }
}
