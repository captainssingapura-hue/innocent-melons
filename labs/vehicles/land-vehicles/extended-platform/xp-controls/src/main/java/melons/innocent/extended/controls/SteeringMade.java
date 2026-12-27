package melons.innocent.extended.controls;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * What a vehicle is steered by, as pieces, said as if the driver sat on the right: the wheel's rim, its spokes on a
 * hub, and the pad over that; the shaft it turns, in a column; and a case round that with levers out of its sides.
 * What the column hangs by is beside it ({@link BracketMade}).
 *
 * @param of    whose it is, where there are several together; or nothing
 * @param lines its figures
 * @param walls how thick its sheet and its pipes are
 */
public record SteeringMade(String of, SteeringLines lines, ToDoubleFunction<Leaf<?>> walls) {

    public static final String RIM = "steering wheel rim";
    public static final String COLUMN = "steering column";
    public static final String SHAFT = "steering shaft";
    public static final String PAD = "horn pad";
    private static final String SPOKES = "steering wheel spokes";
    private static final String SHROUD = "column shroud";
    private static final int ROUND = 24;
    private static final double HAIR = 0.02;
    /** How long a bearing is; how round the case's edges are; how much nearer the wheel a lever ends than begins. */
    private static final double BEARING = 1.5;
    private static final double EDGE = 1.5;
    private static final double RISE = 3;
    private static final Vec3 OUT = new Vec3(1, 0, 0);

    /** That of the only one there. */
    public SteeringMade(final SteeringLines lines, final ToDoubleFunction<Leaf<?>> walls) {
        this("", lines, walls);
    }

    /** Its pieces. */
    public List<Piece> pieces() {
        final WheelMade wheel = new WheelMade(lines, spokes());
        final double foot = lines.wheel().dish() + spokes() / 2;
        final List<Piece> all = new ArrayList<>(List.of(
                piece(COLUMN, new ControlParts.SteeringColumn(), Material.STEEL, column()),
                piece(SHAFT, new ControlParts.SteeringShaft(), Material.STEEL, new Shapes(ROUND).drum(
                        lines.at(0, foot, 0), lines.at(0, is().shaft().to(), 0), is().shaft().round())),
                piece(SPOKES, new ControlParts.SteeringWheelSpokes(), Material.STEEL, wheel.spokes()),
                piece(RIM, new ControlParts.SteeringWheelRim(), Material.PLASTIC, wheel.rim()),
                piece(PAD, new ControlParts.HornPad(), Material.PLASTIC, wheel.pad()),
                piece(SHROUD, new ControlParts.ColumnShroud(), Material.PLASTIC, shroud())));
        is().stalks().forEach(s -> all.add(piece(s.name(), new ControlParts.ColumnStalk(), Material.PLASTIC,
                stalk(s))));
        return all;
    }

    /** How they are joined, the column the one that all else is on. */
    public List<Joint> joints() {
        final WheelLines wheel = lines.wheel();
        final double hub = wheel.dish() + 1;
        final double shaft = is().shaft().round();
        final List<Joint> all = new ArrayList<>(List.of(
                joint(COLUMN, SHAFT, lines.at(shaft, is().tube().from(), 0), Joining.HINGE),
                joint(SHAFT, SPOKES, lines.at(shaft, hub, 0), Joining.SPLINED),
                joint(SPOKES, RIM, rimmed(), Joining.BONDED),
                joint(SPOKES, PAD, lines.at(wheel.hub().round(), wheel.dish() - spokes() / 2, 0), Joining.BUSHED),
                joint(COLUMN, SHROUD, lines.at(is().tube().round(), is().shroud().to(), 0), Joining.BOLTED)));
        is().stalks().forEach(s -> all.add(joint(SHROUD, s.name(), lines.at(s.side() * is().shroud().round(),
                s.down(), 0), Joining.HINGE)));
        return all;
    }

    /** Where the first of its spokes meets the rim. */
    private Vec3 rimmed() {
        final double way = Math.toRadians(lines.wheel().spokes().turns().getFirst());
        return lines.at(lines.wheel().inner() * Math.cos(way), 0, lines.wheel().inner() * Math.sin(way));
    }

    /** A tube with a bearing for the shaft in either end. */
    private Mesh column() {
        final ColumnLines.Tube is = is().tube();
        final double in = is.round() - walls.applyAsDouble(new ControlParts.SteeringColumn());
        final double shaft = is().shaft().round() + HAIR;
        return new Blocks().joined(List.of(sleeve(is.from(), is.to(), is.round(), in),
                sleeve(is.from(), is.from() + BEARING, in, shaft), sleeve(is.to() - BEARING, is.to(), in, shaft)));
    }

    private Mesh sleeve(final double from, final double to, final double outer, final double inner) {
        return new Sleeve(lines.at(0, (from + to) / 2, 0), lines.at(0, 1, 0).minus(lines.at(0, 0, 0)), to - from,
                outer, inner, ROUND).mesh();
    }

    /** Four sides, and an end above and below with a hole for the column. */
    private Mesh shroud() {
        final ColumnLines.Tube is = is().shroud();
        final double thick = walls.applyAsDouble(new ControlParts.ColumnShroud());
        final List<Spot> outer = box(is.round());
        final List<Spot> inner = box(is.round() - thick);
        final List<List<Spot>> hole = List.of(new Outlines(ROUND).circle(new Spot(0, 0), is().tube().round()
                + HAIR));
        final Vec3 ahead = lines.at(0, 0, 1).minus(lines.at(0, 0, 0));
        return new Blocks().joined(List.of(
                new Plate(outer, List.of(inner), lines.at(0, (is.from() + is.to()) / 2, 0), OUT, ahead,
                        is.to() - is.from()).mesh(),
                new Plate(inner, hole, lines.at(0, is.from() + thick / 2, 0), OUT, ahead, thick).mesh(),
                new Plate(inner, hole, lines.at(0, is.to() - thick / 2, 0), OUT, ahead, thick).mesh()));
    }

    private List<Spot> box(final double half) {
        return new Outlines(ROUND).rounded(List.of(new Spot(-half, -half), new Spot(half, -half),
                new Spot(half, half), new Spot(-half, half)), EDGE);
    }

    /** Out from the case, and a little up toward the wheel. */
    private Mesh stalk(final ColumnLines.Stalk s) {
        return new Shapes(ROUND).capsule(lines.at(s.side() * (is().shroud().round() + s.round() + HAIR), s.down(), 0),
                lines.at(s.side() * (s.to() - s.round()), s.down() - RISE, 0), s.round());
    }

    private double spokes() {
        return walls.applyAsDouble(new ControlParts.SteeringWheelSpokes());
    }

    private ColumnLines is() {
        return lines.column();
    }

    private Piece piece(final String name, final Leaf<?> kind, final Material material, final Mesh form) {
        return new Piece(of + name, Group.STEERING, kind, false, material, form);
    }

    private Joint joint(final String carrier, final String carried, final Vec3 at, final Joining joining) {
        return new Joint(of + carrier, of + carried, at, joining);
    }
}
