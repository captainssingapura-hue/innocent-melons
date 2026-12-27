package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What an engine's water is gathered in along the side of its head: a long box with a foot on the head for each
 * cylinder, and on its far side blocks for what it carries to be held against.
 *
 * @param inside its box inside, away from the head and up
 * @param wall   how thick its wall is
 * @param off    how far its middle is from the head, and how far over its feet
 * @param foot   its feet
 * @param block  how far a block stands out, how high it is, and how far along: across, up and ahead
 * @param round  how many points round it is drawn in
 * @param made   what it is made of
 */
public record WaterGallery(Section inside, double wall, Spot off, Foot foot, Vec3 block, int round, Made made) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /**
     * What it stands on the head by.
     *
     * @param inside what the water comes through
     * @param flange its flange: half as long along the head, and half as high
     * @param thick  how thick that is
     * @param bolt   how far along from its middle a bolt is, and how far round
     */
    public record Foot(Section inside, Spot flange, double thick, Spot bolt) {
    }

    /** What it is outside, cut across. */
    public Section outside() {
        return new Section(inside.wide() + 2 * wall, inside.high() + 2 * wall, inside.round());
    }

    /** How far from the head its far side is, and the far side of its blocks. */
    public Spot side() {
        final double out = off.u() + inside.wide() / 2 + wall;
        return new Spot(out, out + block.x());
    }

    /**
     * It, called {@code name}, on the head at {@code feet}, {@code way} from that, from {@code ends}' first along the
     * engine to its second, that open, a block at each of {@code blocks}, their middles {@code over} its feet. Its
     * points: each foot; its open end, "front"; each block's face; and on its far side, as far over its feet as the
     * blocks, each of {@code tubes}.
     */
    public Part part(final String name, final List<Vec3> feet, final Vec3 way, final Spot ends,
                     final List<Double> blocks, final double over, final List<Double> tubes) {
        final Vec3 base = new Vec3(feet.getFirst().x(), feet.getFirst().y(), 0);
        final Vec3 line = base.plus(way.times(off.u())).plus(UP.times(off.v()));
        final Shapes shapes = new Shapes(round);
        final List<Mesh> forms = new ArrayList<>(List.of(new Duct(List.of(
                new Duct.Station(line.plus(AHEAD.times(ends.u())), new Vec3(1, 0, 0), UP, inside, wall),
                new Duct.Station(line.plus(AHEAD.times(ends.v())), new Vec3(1, 0, 0), UP, inside, wall)), round)
                .mesh()));
        forms.add(new Plate(inside.outline(round, 0), List.of(), line.plus(AHEAD.times(ends.u() + wall / 2)),
                new Vec3(1, 0, 0), UP, wall).mesh());
        final List<Point> points = new ArrayList<>();
        for (int k = 0; k < feet.size(); k++) {
            forms.addAll(footed(feet.get(k), way));
            points.add(new Point("foot " + (k + 1), feet.get(k)));
        }
        points.add(new Point("front", line.plus(AHEAD.times(ends.v()))));
        final Vec3 face = base.plus(UP.times(over));
        for (int k = 0; k < blocks.size(); k++) {
            final Vec3 at = face.plus(AHEAD.times(blocks.get(k)));
            forms.add(shapes.box(at.plus(way.times(side().u() + block.x() / 2)), block.x(), block.y(), block.z()));
            points.add(new Point("block " + (k + 1), at.plus(way.times(side().v()))));
        }
        for (int k = 0; k < tubes.size(); k++) {
            points.add(new Point("water " + (k + 1), face.plus(AHEAD.times(tubes.get(k)))
                    .plus(way.times(side().u()))));
        }
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made)
                .as(new AirAndFuel.WaterManifold());
    }

    /** A foot at {@code at}: its flange, two bolts' holes in it, and what the water comes through to the box. */
    private List<Mesh> footed(final Vec3 at, final Vec3 way) {
        final Vec3 along = UP.cross(way);
        final Outlines outlines = new Outlines(round);
        final Spot half = foot.flange();
        final List<Spot> flat = List.of(new Spot(-half.u(), -half.v()), new Spot(half.u(), -half.v()),
                new Spot(half.u(), half.v()), new Spot(-half.u(), half.v()));
        final List<List<Spot>> holes = List.of(foot.inside().outline(round, 0),
                outlines.circle(new Spot(foot.bolt().u(), 0), foot.bolt().v()),
                outlines.circle(new Spot(-foot.bolt().u(), 0), foot.bolt().v()));
        final double to = off.u() - inside.wide() / 2 - wall / 2;
        return List.of(new Plate(flat, holes, at.plus(way.times(foot.thick() / 2)), along, UP, foot.thick()).mesh(),
                new Duct(List.of(new Duct.Station(at.plus(way.times(foot.thick())), along, UP, foot.inside(), wall),
                        new Duct.Station(at.plus(way.times(to)), along, UP, foot.inside(), wall)), round).mesh());
    }
}
