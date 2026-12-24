package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.belts.OnTheFront;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The heavy pickup's one fan, that its engine turns: on the water pump's pulley a clutch of thick oil, ribbed to cool
 * it, that lets the fan slip until the air through the radiator is hot; and the fan bolted on its front. That there is
 * one such fan and one such clutch is from the parts sold for the engine; that they are on the water pump, and every
 * size, is chosen.
 *
 * @param front the belt that turns the water pump
 */
record EngineFan(OnTheFront front) {

    static final String CLUTCH = "fan clutch";
    /** How far the blades reach. */
    static final double TIP = 27;
    /** How far ahead the clutch begins, clear of the pulley's nut; its body, from where to where; and the fan. */
    private static final double FROM = 17.85;
    private static final double BODY = 22.5;
    private static final double FACE = 27.5;
    private static final double MIDDLE = 26;
    private static final double GAP = 0.03;
    /** The clutch: its neck, its body, and its ribs. */
    private static final double NECK = 2.6;
    private static final double ROUND = 7.4;
    private static final double RIBS = 8.6;
    private static final int RIBBED = 5;
    /** The fan: its hub, its blades. */
    private static final double HUB = 10;
    private static final double WALL = 0.5;
    private static final int BLADES = 9;
    private static final double TIPPED = Math.toRadians(28);
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    private Vec3 at(final double along) {
        return front.at(front.layout().pump().at(), along);
    }

    /** The middle of its blades, where the engine is. */
    Vec3 middle() {
        return front.ahead().at(at(MIDDLE));
    }

    Part clutch() {
        final Shapes shapes = new Shapes(48);
        final List<Mesh> made = new ArrayList<>(List.of(shapes.drum(at(FROM), at(BODY), NECK),
                shapes.drum(at(BODY), at(FACE), ROUND)));
        final double pitch = (FACE - BODY) / RIBBED;
        for (int k = 0; k < RIBBED; k++) {
            final double low = BODY + (k + 0.25) * pitch;
            made.add(shapes.drum(at(low), at(low + pitch / 2), RIBS));
        }
        return front.part(CLUTCH, Material.ALUMINIUM, true, front.named("pulley", at(front.layout().ahead()), "fan",
                at(FACE)), shapes.joined(made)).as(new ServiceParts.FanClutch());
    }

    Part fan() {
        final Shapes shapes = new Shapes(48);
        final Vec3 ahead = OnTheFront.AHEAD;
        final double back = BODY + 0.6;
        final double hub = FACE + GAP - back;
        final List<Mesh> made = new ArrayList<>(List.of(new Sleeve(at(back + hub / 2), ahead, hub, HUB, HUB - WALL, 48)
                        .mesh(), new Plate(new Outlines(48).circle(new Spot(0, 0), HUB), List.of(new Outlines(48)
                        .circle(new Spot(0, 0), 3)), at(FACE + GAP + WALL / 2), ACROSS, UP, WALL).mesh()));
        final double middle = (HUB - WALL / 2 + TIP) / 2;
        final double half = (TIP - HUB + WALL / 2) / 2;
        for (int k = 0; k < BLADES; k++) {
            final double turn = 2 * Math.PI * k / BLADES;
            final Vec3 out = ACROSS.times(Math.cos(turn)).plus(UP.times(Math.sin(turn)));
            final Vec3 round = ahead.cross(out).times(Math.cos(TIPPED)).plus(ahead.times(Math.sin(TIPPED)));
            made.add(new Plate(List.of(new Spot(-half, -2.6), new Spot(half, -4.4), new Spot(half, 4.4),
                    new Spot(-half, 2.6)), List.of(), at(MIDDLE).plus(out.times(middle)), out, round, 0.35).mesh());
        }
        return front.part(Fans.FAN, Material.PLASTIC, true, front.named("clutch", at(FACE)), shapes.joined(made))
                .as(new ServiceParts.CoolingFan());
    }
}
