package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A two-speed transfer case, bolted behind a gearbox: the housing round its low gears, a flat case behind for the chain
 * across to its front output, down to the left, and a tail to its rear one, a flange on each. The gears, the chain and
 * the motor that shifts it are not drawn. Every size chosen, about a light pickup's.
 *
 * @param gearbox where it is bolted to the gearbox, on its shaft's line
 * @param shapes  what it is shaped with
 */
public record TransferCase(Vec3 gearbox, Shapes shapes) {

    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Vec3 BEHIND = new Vec3(0, 0, -1);
    private static final int ROUND = 32;
    private static final double WALL = 0.6;
    /** Its front output: how far to the left of its rear one and how far under. */
    private static final double LEFT = 20.5;
    private static final double DOWN = 15.5;
    /** The chain's case: from where to where, and how round about each shaft. */
    private static final double CHAIN_FROM = 14;
    private static final double CHAIN_TO = 23;
    private static final double ROUND_MAIN = 11.5;
    private static final double ROUND_FRONT = 8.5;
    /** Where its rear flange's face is, and its front one's. */
    private static final double REAR = 37;
    private static final double FRONT = 3;
    private static final double FLANGE = 4.8;
    private static final double SHAFT = 2;

    /** What the rear propeller shaft is bolted to. */
    public Flange rear() {
        return new Flange(at(REAR), BEHIND);
    }

    /** What the front one is. */
    public Flange front() {
        return new Flange(across(FRONT), BEHIND.times(-1));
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
        made.add(ring(at(0.6), 1.2, Gearbox.BACK, 9.4));
        made.add(new Casing(List.of(new Spot(0, 10), new Spot(3, 11), new Spot(CHAIN_FROM + 0.2, 11)), WALL)
                .mesh(gearbox, BEHIND));
        made.addAll(chain());
        made.add(new Casing(List.of(new Spot(0, 8), new Spot(5, 6), new Spot(11, 4.2)), WALL)
                .mesh(at(CHAIN_TO - 0.1), BEHIND));
        made.add(ring(at(CHAIN_TO + 10.4), 1, 4, SHAFT + 0.1));
        made.add(shapes.drum(at(CHAIN_TO), at(REAR), SHAFT));
        made.add(shapes.drum(at(REAR - 1.2), at(REAR), FLANGE));
        made.add(new Casing(List.of(new Spot(0, 6.2), new Spot(7, 4.4)), WALL).mesh(across(CHAIN_FROM + 0.1),
                BEHIND.times(-1)));
        made.add(ring(across(CHAIN_FROM - 6.4), 1, 4.2, SHAFT + 0.1));
        made.add(shapes.drum(across(FRONT), across(CHAIN_TO - 1), SHAFT));
        made.add(shapes.drum(across(FRONT), across(FRONT + 1.2), FLANGE));
        return shapes.joined(made);
    }

    /** The flat case the chain runs in: its wall round, and its front and its back, open for the shafts. */
    private List<Mesh> chain() {
        final List<Spot> outside = round(0);
        final Vec3 across = new Vec3(1, 0, 0);
        final Vec3 up = new Vec3(0, 1, 0);
        final Outlines outlines = new Outlines(ROUND);
        final Spot front = new Spot(-LEFT, -DOWN);
        return List.of(new Plate(outside, List.of(round(WALL)), at((CHAIN_FROM + CHAIN_TO) / 2), across, up,
                        CHAIN_TO - CHAIN_FROM).mesh(),
                new Plate(outside, List.of(outlines.circle(new Spot(0, 0), 10), outlines.circle(front, 3)),
                        at(CHAIN_FROM + WALL / 2), across, up, WALL).mesh(),
                new Plate(outside, List.of(outlines.circle(new Spot(0, 0), 3)), at(CHAIN_TO - WALL / 2), across, up,
                        WALL).mesh());
    }

    /** Round both shafts and straight between, {@code in} from the outside. */
    private List<Spot> round(final double in) {
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k < 2 * ROUND; k++) {
            final double turn = Math.PI * (k + 0.5) / ROUND;
            final double u = Math.cos(turn);
            final double v = Math.sin(turn);
            final boolean main = ROUND_MAIN > -LEFT * u - DOWN * v + ROUND_FRONT;
            final double out = (main ? ROUND_MAIN : ROUND_FRONT) - in;
            spots.add(new Spot((main ? 0 : -LEFT) + out * u, (main ? 0 : -DOWN) + out * v));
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
        return at(along).plus(new Vec3(-LEFT, -DOWN, 0));
    }
}
