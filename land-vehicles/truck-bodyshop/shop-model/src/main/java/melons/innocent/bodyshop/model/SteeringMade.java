package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SteeringLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Material;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck is steered by, as pieces, said as if it were on the right: the wheel's rim, its spokes on a hub, and the
 * pad over that; the shaft it turns, in a column; a case round that with a lever out of either side; and what the
 * column hangs from the cowl beam by.
 *
 * @param inside the figures of the inside it is in
 */
record SteeringMade(CabInside inside) {

    static final String RIM = "steering wheel rim";
    static final String BRACKET = "column bracket";
    static final String COLUMN = "steering column";
    static final String SHAFT = "steering shaft";
    private static final String SPOKES = "steering wheel spokes";
    private static final String PAD = "horn pad";
    private static final String SHROUD = "column shroud";
    private static final String SIGNALS = "signal stalk";
    private static final String GEARS = "gear stalk";
    private static final String BEAM = "cowl beam";
    private static final int ROUND = 24;
    private static final double HAIR = 0.02;
    /** Which way its spokes go, in degrees round from outward. */
    private static final List<Double> SPOKE = List.of(12.0, 168.0, 228.0, 312.0);
    /** The pad: how far round it is, to one, by how much of its height, to one. */
    private static final List<Spot> PADDED = List.of(new Spot(0, 1), new Spot(0.4, 1), new Spot(0.8, 0.86),
            new Spot(1, 0.55));
    /** How long a bearing is; how round the case's edges are; how far down between its ends a lever is. */
    private static final double BEARING = 1.5;
    private static final double EDGE = 1.5;
    private static final double LEVER = 9;
    /** The bracket's plate on the beam: how far either way of the column, how high; how high its cheeks begin there. */
    private static final double PLATE = 8;
    private static final double HIGH = 7.6;
    /** How far under the column and how far over it its cheeks go. */
    private static final double BELOW = -1.5;
    private static final double ABOVE = 3;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    List<Piece> pieces() {
        return List.of(
                piece(BRACKET, new InsideParts.ColumnBracket(), Material.STEEL, bracket()),
                piece(COLUMN, new InsideParts.SteeringColumn(), Material.STEEL, column()),
                piece(SHAFT, new InsideParts.SteeringShaft(), Material.STEEL, new Shapes(ROUND).drum(at(0, plate(), 0),
                        at(0, is().shaft().to(), 0), is().shaft().round())),
                piece(SPOKES, new InsideParts.SteeringWheelSpokes(), Material.STEEL, spokes()),
                piece(RIM, new InsideParts.SteeringWheelRim(), Material.PLASTIC, new Lathed(at(0, 0, 0), down(),
                        new Outlines(ROUND).circle(new Spot(0, is().round() - is().grip()), is().grip()), 4 * ROUND)
                        .mesh()),
                piece(PAD, new InsideParts.HornPad(), Material.PLASTIC, pad()),
                piece(SHROUD, new InsideParts.ColumnShroud(), Material.PLASTIC, shroud()),
                piece(SIGNALS, new InsideParts.ColumnStalk(), Material.PLASTIC, stalk(1)),
                piece(GEARS, new InsideParts.ColumnStalk(), Material.PLASTIC, stalk(-1)));
    }

    List<Joint> joints() {
        final double out = is().middle().across();
        final double low = (is().clamp().from() + is().clamp().to()) / 2;
        final double beside = is().shroud().round();
        return List.of(new Joint(BEAM, BRACKET, new Vec3(out, up(), back(out)), Joining.BOLTED),
                new Joint(BRACKET, COLUMN, at(is().column().round(), low, 0), Joining.BOLTED),
                new Joint(COLUMN, SHAFT, at(is().shaft().round(), is().column().from(), 0), Joining.HINGE),
                new Joint(SHAFT, SPOKES, at(is().shaft().round(), 1, 0), Joining.SPLINED),
                new Joint(SPOKES, RIM, at(is().round() - 2 * is().grip(), 0, 0), Joining.BONDED),
                new Joint(SPOKES, PAD, at(is().hub().round(), -plate(), 0), Joining.BUSHED),
                new Joint(COLUMN, SHROUD, at(is().column().round(), is().shroud().to(), 0), Joining.BOLTED),
                new Joint(SHROUD, SIGNALS, at(beside, LEVER, 0), Joining.HINGE),
                new Joint(SHROUD, GEARS, at(-beside, LEVER, 0), Joining.HINGE));
    }

    /** Flat bars out to the rim, and the hub under them. */
    private Mesh spokes() {
        final double thick = 2 * plate();
        final double to = is().round() - 2 * is().grip();
        final double wide = is().spoke() / 2;
        final double hub = is().hub().to() - plate();
        final List<Mesh> all = new ArrayList<>(List.of(new Sleeve(at(0, plate() + hub / 2, 0), down(), hub,
                is().hub().round(), is().shaft().round() + HAIR, ROUND).mesh()));
        for (final double turn : SPOKE) {
            final double way = Math.toRadians(turn);
            final Vec3 along = OUT.times(Math.cos(way)).plus(ahead().times(Math.sin(way)));
            all.add(new Plate(List.of(new Spot(2, -wide), new Spot(to, -wide), new Spot(to, wide), new Spot(2, wide)),
                    List.of(), at(0, 0, 0), along, down().cross(along), thick).mesh());
        }
        return new Blocks().joined(all);
    }

    /** Flat where it is on the spokes, and round over that. */
    private Mesh pad() {
        final List<List<Vec3>> rings = PADDED.stream().map(p -> new Outlines(2 * ROUND).circle(new Spot(0, 0),
                p.v() * is().pad().round()).stream().map(s -> at(s.u(), -plate() - p.u() * is().pad().to(), s.v()))
                .toList()).toList();
        return new Shapes(ROUND).lofted(rings, at(0, -plate() - is().pad().to() / 3, 0));
    }

    /** A tube with a bearing for the shaft in either end. */
    private Mesh column() {
        final SteeringLines.Tube is = is().column();
        final double in = is.round() - inside.thick(new InsideParts.SteeringColumn());
        final double shaft = is().shaft().round() + HAIR;
        return new Blocks().joined(List.of(sleeve(is.from(), is.to(), is.round(), in),
                sleeve(is.from(), is.from() + BEARING, in, shaft), sleeve(is.to() - BEARING, is.to(), in, shaft)));
    }

    private Mesh sleeve(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(at(0, (from + to) / 2, 0), down(), to - from, outer, inner, ROUND).mesh();
    }

    /** Four sides, and an end above and below with a hole for the column. */
    private Mesh shroud() {
        final SteeringLines.Tube is = is().shroud();
        final double thick = inside.thick(new InsideParts.ColumnShroud());
        final List<Spot> outer = box(is.round());
        final List<Spot> inner = box(is.round() - thick);
        final List<List<Spot>> hole = List.of(new Outlines(ROUND).circle(new Spot(0, 0), is().column().round()
                + HAIR));
        final Vec3 middle = at(0, (is.from() + is.to()) / 2, 0);
        return new Blocks().joined(List.of(
                new Plate(outer, List.of(inner), middle, OUT, ahead(), is.to() - is.from()).mesh(),
                new Plate(inner, hole, at(0, is.from() + thick / 2, 0), OUT, ahead(), thick).mesh(),
                new Plate(inner, hole, at(0, is.to() - thick / 2, 0), OUT, ahead(), thick).mesh()));
    }

    private List<Spot> box(final double half) {
        final Traced drawn = new Traced(List.of(-half, half, half, -half), List.of(-half, -half, half, half))
                .rounded(EDGE);
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < drawn.on().size(); k++) {
            all.add(new Spot(drawn.on().get(k), drawn.up().get(k)));
        }
        return all;
    }

    /** The one on the outer side, 1, or the inner, -1: out from the case, and a little up toward the wheel. */
    private Mesh stalk(final int side) {
        final double round = is().stalk().round();
        return new Shapes(ROUND).capsule(at(side * (is().shroud().round() + round + HAIR), LEVER, 0),
                at(side * (is().stalk().to() - round), LEVER - 3, 0), round);
    }

    /** A plate on the beam's back, and a cheek on either side of the column ahead to that. */
    private Mesh bracket() {
        final double thick = inside.thick(new InsideParts.ColumnBracket());
        final double out = is().middle().across();
        final double half = HIGH / 2;
        final SteeringLines.Tube clamp = is().clamp();
        final Vec3 from = new Vec3(out - PLATE, up(), back(out - PLATE));
        final Vec3 way = new Vec3(out + PLATE, up(), back(out + PLATE)).minus(from);
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(List.of(new Spot(0, -half), new Spot(way.length(),
                -half), new Spot(way.length(), half), new Spot(0, half)), List.of(), from.minus(way.unit().cross(UP)
                .times(thick / 2)), way, UP, thick).mesh()));
        for (final int side : List.of(-1, 1)) {
            final double middle = side * (clamp.round() + thick / 2);
            final double end = Math.min(back(out + middle - thick / 2), back(out + middle + thick / 2)) - thick
                    - 2 * HAIR;
            final List<Spot> cheek = new ArrayList<>(List.of(flat(clamp.from(), BELOW), flat(clamp.to(), BELOW),
                    flat(clamp.to(), ABOVE)));
            cheek.addAll(List.of(new Spot(end, up() - half), new Spot(end, up() + half), flat(clamp.from(), ABOVE)));
            all.add(new Plate(cheek, List.of(), new Vec3(out + middle, 0, 0), AHEAD, UP, thick).mesh());
        }
        return new Blocks().joined(all);
    }

    private Spot flat(final double down, final double ahead) {
        final Vec3 at = at(0, down, ahead);
        return new Spot(at.z(), at.y());
    }

    /** How high the beam's middle is, and how far along its back, {@code out}. */
    private double up() {
        return inside.cell().across().cowl().up();
    }

    private double back(final double out) {
        final double slope = inside.beam(out) - inside.beam(out + 1);
        return inside.beam(out) - inside.cell().sections().beam().wide() / 2 * Math.hypot(1, slope);
    }

    /** Half as thick as its spokes are, about the wheel's middle. */
    private double plate() {
        return inside.thick(new InsideParts.SteeringWheelSpokes()) / 2;
    }

    private SteeringLines is() {
        return inside.steering();
    }

    /** Down the shaft, and ahead square to it. */
    private Vec3 down() {
        return at(0, 1, 0).minus(at(0, 0, 0));
    }

    private Vec3 ahead() {
        return at(0, 0, 1).minus(at(0, 0, 0));
    }

    private Vec3 at(final double out, final double down, final double ahead) {
        final Place at = is().at(out, down, ahead);
        return new Vec3(at.across(), at.up(), at.along());
    }

    private Piece piece(final String name, final Leaf<?> kind, final Material of, final Mesh form) {
        return new Piece(name, Group.STEERING, kind, false, of, form);
    }
}
