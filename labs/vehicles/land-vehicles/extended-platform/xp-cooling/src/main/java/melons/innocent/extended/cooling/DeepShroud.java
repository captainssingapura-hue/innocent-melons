package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What leads the air from all of a radiator to one fan that an engine turns: a plastic box as wide and as high as the
 * core, a sheet across its back, and a ring through that round the fan, far enough from the blades for the engine to
 * rock. Where the fan is so high that its ring goes over the core's top, the box has a hood there, behind the
 * radiator's tank.
 *
 * @param radiator what it is on
 * @param fan      the middle of the fan's blades
 * @param ring     how far round the inside of its ring is
 * @param deep     how deep its box is
 */
public record DeepShroud(Radiator radiator, Vec3 fan, double ring, double deep) {

    public static final String SHROUD = "fan shroud";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double WALL = 0.3;
    /** How far from the core it begins. */
    private static final double GAP = 0.05;
    private static final int ROUND = 64;
    /** How far past its ring a hood goes, and how far behind the core the hood's front is, clear of the tank. */
    private static final double PAST = 0.6;
    private static final double BEHIND = 1.3;

    public Part part() {
        final double half = radiator.out() - 0.3;
        final double high = radiator.up();
        final Vec3 core = radiator.middle();
        final double open = core.z() - radiator.size().deep() / 2 - GAP;
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        final Spot hole = new Spot(fan.x(), fan.y() - core.y());
        final boolean hooded = hole.v() + ring + PAST > high;
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(new Vec3(side * (half - WALL / 2), core.y(), open - deep / 2), WALL, 2 * high, deep));
            if (side < 0 || !hooded) {
                made.add(shapes.box(new Vec3(0, core.y() + side * (high - WALL / 2), open - deep / 2),
                        2 * (half - WALL), WALL, deep));
            }
        }
        if (hooded) {
            made.addAll(hood(half, high, hole, open));
        }
        final double back = open - deep;
        final List<Spot> sheet = new ArrayList<>(List.of(new Spot(-half, -high), new Spot(half, -high),
                new Spot(half, high)));
        if (hooded) {
            sheet.addAll(over(hole, ring + PAST, high));
        }
        sheet.add(new Spot(-half, high));
        made.add(new Plate(sheet, List.of(new Outlines(ROUND).circle(hole, ring)),
                new Vec3(0, core.y(), back - WALL / 2), ACROSS, UP, WALL).mesh());
        final double end = fan.z();
        made.add(new Sleeve(new Vec3(fan.x(), fan.y(), (back - WALL + end) / 2), AHEAD, back - WALL - end,
                ring + WALL, ring, ROUND).mesh());
        return new Making(new Made(Material.PLASTIC, true)).part(SHROUD, Group.COOLING, false,
                Collections.singletonMap("radiator", core), shapes.joined(made)).as(new ServiceParts.FanShroud());
    }

    /** The part of a circle about {@code hole} that is over {@code high}, from the right round to the left. */
    private List<Spot> over(final Spot hole, final double round, final double high) {
        final double from = Math.asin((high - hole.v()) / round);
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k <= ROUND / 2; k++) {
            final double turn = from + (Math.PI - 2 * from) * 2 * k / ROUND;
            all.add(new Spot(hole.u() + round * Math.cos(turn), hole.v() + round * Math.sin(turn)));
        }
        return all;
    }

    /**
     * Its top where its ring goes over it: a wall round that, a sheet ahead of it, and the box's top on either side.
     */
    private List<Mesh> hood(final double half, final double high, final Spot hole, final double open) {
        final Shapes shapes = new Shapes(ROUND);
        final double up = radiator.middle().y();
        final double front = open - BEHIND;
        final double back = open - deep;
        final List<Spot> outer = over(hole, ring + PAST, high);
        final List<Spot> wall = new ArrayList<>(outer);
        wall.addAll(over(hole, ring + PAST - WALL, high).reversed());
        final double out = outer.getFirst().u();
        final List<Mesh> made = new ArrayList<>(List.of(
                new Plate(wall, List.of(), new Vec3(0, up, (front - WALL + back) / 2), ACROSS, UP, front - WALL - back)
                        .mesh(),
                new Plate(outer, List.of(), new Vec3(0, up, front - WALL / 2), ACROSS, UP, WALL).mesh(),
                shapes.box(new Vec3(0, up + high - WALL / 2, open - (BEHIND + WALL) / 2), 2 * out, WALL,
                        BEHIND + WALL)));
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(new Vec3(side * (out + half - WALL) / 2, up + high - WALL / 2, open - deep / 2),
                    half - WALL - out, WALL, deep));
        }
        return made;
    }
}
