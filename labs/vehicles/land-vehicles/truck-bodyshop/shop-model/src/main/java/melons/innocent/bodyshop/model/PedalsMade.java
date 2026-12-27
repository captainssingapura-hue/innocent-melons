package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.PedalLines;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's driver has their feet on, as pieces, said as if it were on the right: a bracket under the cowl beam
 * with a rod across it, two pedals on that, and a slope on the floor for the other foot.
 *
 * @param inside the figures of the inside it is in
 */
record PedalsMade(CabInside inside) {

    static final String BRACKET = "pedal bracket";
    static final String ACCELERATOR = "accelerator";
    static final String BRAKE = "brake pedal";
    static final String REST = "foot rest";
    private static final String BEAM = "cowl beam";
    private static final int ROUND = 24;
    private static final double HAIR = 0.02;
    /** The bracket: how far ahead of the pivot its plate's front is, how long that is, how broad a cheek's end. */
    private static final double FRONT = 6.8;
    private static final double LONG = 5;
    private static final double END = 1.8;
    /** A pedal's hub: how far round, and half as long as it is. */
    private static final double HUB = 1.7;
    private static final double HALF = 1.5;
    /** Its arm's hinder and front edges from the pivot down, along and up from that; how far in from its pad's ends. */
    private static final List<Spot> HIND = List.of(new Spot(-1, -1.5), new Spot(-0.4, -15), new Spot(-1.4, -23));
    private static final List<Spot> FORE = List.of(new Spot(1.6, -25), new Spot(2.4, -15), new Spot(1.2, -1.5));
    private static final double IN = 2;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    List<Piece> pieces() {
        return List.of(piece(BRACKET, new InsideParts.PedalBracket(), Material.STEEL, bracket()),
                piece(ACCELERATOR, new InsideParts.Accelerator(), Material.ALUMINIUM, pedal(is().accelerator(),
                        inside.thick(new InsideParts.Accelerator()))),
                piece(BRAKE, new InsideParts.BrakePedal(), Material.STEEL, pedal(is().brake(),
                        inside.thick(new InsideParts.BrakePedal()))),
                piece(REST, new InsideParts.FootRest(), Material.ALUMINIUM, rest()));
    }

    List<Joint> joints() {
        final double middle = (is().cheek() + is().pivot().across()) / 2;
        final PedalLines.Rest rest = is().rest();
        return List.of(
                new Joint(BEAM, BRACKET, new Vec3(middle, under(), is().pivot().along() + FRONT - LONG / 2),
                        Joining.BOLTED),
                new Joint(BRACKET, ACCELERATOR, turned(is().accelerator()), Joining.HINGE),
                new Joint(BRACKET, BRAKE, turned(is().brake()), Joining.HINGE),
                new Joint(SkinMade.FLOOR, REST, new Vec3((rest.in() + rest.out()) / 2, inside.floor(), rest.from()),
                        Joining.BOLTED));
    }

    /** Its plate, a cheek down from either side of that, and the rod in three lengths: beside, between and through. */
    private Mesh bracket() {
        final double thick = inside.thick(new InsideParts.PedalBracket());
        final Place pivot = is().pivot();
        final double front = pivot.along() + FRONT;
        final double in = is().cheek();
        final double out = pivot.across();
        final List<Spot> cheek = List.of(new Spot(pivot.along() - END, pivot.up() - END), new Spot(pivot.along() + END,
                pivot.up() - END), new Spot(front, under() - 8), new Spot(front, under() - thick), new Spot(front
                - LONG, under() - thick), new Spot(pivot.along() - END, pivot.up() + END));
        final Shapes shapes = new Shapes(ROUND);
        return new Blocks().joined(List.of(
                new Blocks().box(in, out, under() - thick, under(), front - LONG, front),
                new Plate(cheek, List.of(), new Vec3(in + thick / 2, 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(cheek, List.of(), new Vec3(out - thick / 2, 0, 0), AHEAD, UP, thick).mesh(),
                shapes.drum(rod(is().in()), rod(in), is().rod()),
                shapes.drum(rod(in + thick), rod(out - thick), is().rod())));
    }

    /** Its hub on the rod, its arm down from that, and its pad under the foot. */
    private Mesh pedal(final PedalLines.Pedal pedal, final double thick) {
        final Place pivot = is().pivot();
        final double below = thick - pedal.nearer();
        final Place top = is().at(pedal.to() - IN, below);
        final Place low = is().at(pedal.from() + IN, below);
        final List<Spot> arm = new ArrayList<>(HIND.stream().map(s -> from(pivot, s)).toList());
        arm.addAll(List.of(new Spot(top.along(), top.up()), new Spot(low.along(), low.up())));
        arm.addAll(FORE.stream().map(s -> from(pivot, s)).toList());
        final Place middle = is().at((pedal.from() + pedal.to()) / 2, thick / 2 - pedal.nearer());
        final double wide = pedal.wide() / 2;
        final double high = (pedal.to() - pedal.from()) / 2;
        final Vec3 slope = at(is().at(1, 0)).minus(at(is().at(0, 0)));
        return new Blocks().joined(List.of(
                new Sleeve(rod(pedal.out()), OUT, 2 * HALF, HUB, is().rod() + HAIR, ROUND).mesh(),
                new Plate(arm, List.of(), new Vec3(pedal.out(), 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(List.of(new Spot(-wide, -high), new Spot(wide, -high), new Spot(wide, high),
                        new Spot(-wide, high)), List.of(), new Vec3(pedal.out(), middle.up(), middle.along()), OUT,
                        slope, thick).mesh()));
    }

    private Spot from(final Place pivot, final Spot off) {
        return new Spot(pivot.along() + off.u(), pivot.up() + off.v());
    }

    /** A sheet up from the floor at half a right angle, and a web under either side of it. */
    private Mesh rest() {
        final PedalLines.Rest rest = is().rest();
        final double thick = inside.thick(new InsideParts.FootRest());
        final double across = thick * Math.sqrt(2);
        final double floor = inside.floor();
        final double high = rest.to() - rest.from();
        final List<Spot> sheet = List.of(new Spot(rest.from(), floor), new Spot(rest.from() + across, floor),
                new Spot(rest.to() + across, floor + high), new Spot(rest.to(), floor + high));
        final List<Spot> web = List.of(new Spot(rest.from() + across + HAIR, floor), new Spot(rest.to(), floor),
                new Spot(rest.to(), floor + high - across - HAIR));
        return new Blocks().joined(List.of(
                new Plate(sheet, List.of(), new Vec3((rest.in() + rest.out()) / 2, 0, 0), AHEAD, UP, rest.out()
                        - rest.in()).mesh(),
                new Plate(web, List.of(), new Vec3(rest.in() + thick / 2, 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(web, List.of(), new Vec3(rest.out() - thick / 2, 0, 0), AHEAD, UP, thick).mesh()));
    }

    /** How high the cowl beam's underside is. */
    private double under() {
        return inside.cell().across().cowl().up() - inside.cell().sections().beam().deep() / 2;
    }

    /** Where {@code pedal} is on the rod, on top of that. */
    private Vec3 turned(final PedalLines.Pedal pedal) {
        return rod(pedal.out()).plus(UP.times(is().rod()));
    }

    /** The place in the rod's middle {@code out}. */
    private Vec3 rod(final double out) {
        return new Vec3(out, is().pivot().up(), is().pivot().along());
    }

    private PedalLines is() {
        return inside.pedals();
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }

    private Piece piece(final String name, final Leaf<?> kind, final Material of, final Mesh form) {
        return new Piece(name, kind, false, of, form);
    }
}
