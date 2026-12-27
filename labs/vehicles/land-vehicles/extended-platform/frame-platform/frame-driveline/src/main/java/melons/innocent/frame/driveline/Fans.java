package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.DeepShroud;
import melons.innocent.extended.cooling.EngineFan;
import melons.innocent.extended.cooling.Radiator;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What draws air through the radiator when the pickup does not go fast enough for that: two electric fans side by side
 * behind it, in a plastic shroud that covers all of its core, each fan's motor held in the middle of its ring by four
 * arms. As a light pickup's are, but for every size, chosen.
 *
 * @param radiator what they are behind
 */
record Fans(Radiator radiator) {

    static final String SHROUD = DeepShroud.SHROUD;
    static final String FAN = EngineFan.FAN;
    private static final Making PLASTIC = new Making(new Made(Material.PLASTIC, true));
    private static final int ROUND = 48;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double OUT = 21.5;
    /** The rings: how far round inside, how thick, how deep; the shroud's sheet, how far behind the core. */
    private static final double RING = 19.6;
    private static final double WALL = 0.3;
    private static final double DEEP = 4.5;
    private static final double BEHIND = 0.8;
    /** The motors, and what holds them. */
    private static final double MOTOR = 4.8;
    private static final double HELD = 5;
    private static final double ARMS = 0.6;
    /** The blades: how many, how far they reach, how long they are along the way they turn, how far tipped. */
    private static final int BLADES = 7;
    private static final double TIP = 18.9;
    private static final double HUB = 5.6;
    private static final double TIPPED = Math.toRadians(25);

    /** Where the shroud's sheet is: its middle, behind the core's. */
    private Vec3 sheet() {
        return radiator.middle().minus(AHEAD.times(radiator.size().deep() / 2 + BEHIND));
    }

    Part shroud() {
        final Outlines outlines = new Outlines(ROUND);
        final Shapes shapes = new Shapes(ROUND);
        final double half = radiator.size().half() - 0.3;
        final double high = radiator.size().high() / 2;
        final List<Mesh> made = new ArrayList<>(List.of(new Plate(List.of(new Spot(-half, -high), new Spot(half, -high),
                new Spot(half, high), new Spot(-half, high)), List.of(outlines.circle(new Spot(-OUT, 0), RING),
                outlines.circle(new Spot(OUT, 0), RING)), sheet(), ACROSS, UP, WALL).mesh()));
        for (final int side : List.of(1, -1)) {
            final Vec3 at = sheet().plus(ACROSS.times(side * OUT));
            made.add(new Sleeve(at.minus(AHEAD.times(DEEP / 2)), AHEAD, DEEP, RING + WALL, RING, ROUND).mesh());
            final Vec3 back = at.minus(AHEAD.times(DEEP - ARMS / 2));
            made.add(new Sleeve(back, AHEAD, ARMS, HELD + 0.6, HELD, ROUND).mesh());
            for (int k = 0; k < 4; k++) {
                final double turn = Math.PI / 4 + k * Math.PI / 2;
                final Vec3 way = ACROSS.times(Math.cos(turn)).plus(UP.times(Math.sin(turn)));
                made.add(new Plate(List.of(new Spot(HELD + 0.4, -0.7), new Spot(RING + 0.1, -0.7),
                        new Spot(RING + 0.1, 0.7), new Spot(HELD + 0.4, 0.7)), List.of(), back, way, AHEAD.cross(way),
                        ARMS).mesh());
            }
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("radiator", radiator.middle());
        named.put("fan, right", motor());
        named.put("fan, left", new Vec3(-motor().x(), motor().y(), motor().z()));
        return PLASTIC.part(SHROUD, Group.COOLING, false, named, shapes.joined(made)).as(new ServiceParts.FanShroud());
    }

    /** Where the right fan's motor is held. */
    Vec3 motor() {
        return sheet().plus(ACROSS.times(OUT)).minus(AHEAD.times(DEEP));
    }

    /** A fan and its motor, said as the right one. */
    Part fan() {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 back = motor();
        final Vec3 blades = back.plus(AHEAD.times(2.6));
        final List<Mesh> made = new ArrayList<>(List.of(
                shapes.drum(back.minus(AHEAD.times(2.8)), back.plus(AHEAD.times(1)), MOTOR),
                shapes.drum(back.plus(AHEAD.times(1)), blades.plus(AHEAD.times(1.4)), HUB)));
        final double middle = (HUB - 0.3 + TIP) / 2;
        final double half = (TIP - HUB + 0.3) / 2;
        for (int k = 0; k < BLADES; k++) {
            final double turn = 2 * Math.PI * k / BLADES;
            final Vec3 out = ACROSS.times(Math.cos(turn)).plus(UP.times(Math.sin(turn)));
            final Vec3 round = AHEAD.cross(out).times(Math.cos(TIPPED)).plus(AHEAD.times(Math.sin(TIPPED)));
            made.add(new Plate(List.of(new Spot(-half, -1.8), new Spot(half, -3), new Spot(half, 3),
                    new Spot(-half, 1.8)), List.of(), blades.plus(out.times(middle)), out, round, WALL).mesh());
        }
        return PLASTIC.part(FAN, Group.COOLING, true, Map.of("shroud", back), shapes.joined(made))
                .as(new ServiceParts.CoolingFan());
    }
}
