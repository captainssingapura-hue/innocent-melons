package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a steering column hangs by: a plate bolted to what is ahead of it, and a cheek back from that on either side of
 * the column.
 *
 * @param lines  its figures
 * @param column the column's
 * @param thick  how thick its sheet is
 */
public record BracketMade(BracketLines lines, SteeringLines column, double thick) {

    /** What it is called. */
    public static final String BRACKET = "column bracket";
    private static final double HAIR = 0.02;
    /** How far off the column a cheek is; how far under the column and how far over it that goes. */
    private static final double OFF = 0.05;
    private static final double BELOW = -1.5;
    private static final double ABOVE = 3;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** It. */
    public Piece piece() {
        final double half = lines.high() / 2;
        final Vec3 way = lines.outer().minus(lines.inner());
        final double wide = way.length();
        final List<Mesh> all = new ArrayList<>(List.of(new Plate(List.of(new Spot(0, -half), new Spot(wide, -half),
                new Spot(wide, half), new Spot(0, half)), List.of(), lines.inner().minus(way.unit().cross(UP)
                .times(thick / 2)), way, UP, thick).mesh()));
        for (final int side : List.of(-1, 1)) {
            all.add(cheek(column.middle().x() + side * (column.column().tube().round() + OFF + thick / 2)));
        }
        return new Piece(BRACKET, Group.STEERING, new ControlParts.ColumnBracket(), false, Material.STEEL,
                new Blocks().joined(all));
    }

    /** The one whose middle is {@code across}. */
    private Mesh cheek(final double across) {
        final double half = lines.high() / 2;
        final double up = lines.middle().y();
        final double end = Math.min(lines.face(across - thick / 2), lines.face(across + thick / 2)) - thick
                - 2 * HAIR;
        return new Plate(List.of(flat(lines.from(), BELOW), flat(lines.to(), BELOW), flat(lines.to(), ABOVE),
                new Spot(end, up - half), new Spot(end, up + half), flat(lines.from(), ABOVE)), List.of(),
                new Vec3(across, 0, 0), AHEAD, UP, thick).mesh();
    }

    /** How the column is joined to it. */
    public Joint joint() {
        return new Joint(BRACKET, SteeringMade.COLUMN, column.at(column.column().tube().round(),
                (lines.from() + lines.to()) / 2, 0), Joining.BOLTED);
    }

    private Spot flat(final double down, final double ahead) {
        final Vec3 at = column.at(0, down, ahead);
        return new Spot(at.z(), at.y());
    }
}
