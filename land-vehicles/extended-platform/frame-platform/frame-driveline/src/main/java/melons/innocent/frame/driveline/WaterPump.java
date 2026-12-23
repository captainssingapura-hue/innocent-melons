package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.BentPipe;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Carrying;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The water pump on the timing cover, over the crank: a foot across the V that the upper idler is bolted to as well,
 * the pump's round case, a neck up and ahead that the water leaves by for the radiator, and one to the left that it
 * comes back by. What is inside, and the thermostat, are not drawn.
 *
 * @param ahead  what carries it to the engine's front
 * @param layout where the belt runs
 */
record WaterPump(Carrying ahead, BeltLayout layout) {

    static final String NAME = "water pump";
    /** How far round a neck is, for a hose of an inch and a half; its wall. */
    static final double NECK = 1.905;
    private static final double WALL = 0.4;
    private static final int ROUND = 32;
    private static final double BACK = 3.25;
    /** How far ahead its foot's face is, its case's, its necks' middles and their ends. */
    static final double FOOT = 4.25;
    private static final double CASE = 6.3;
    private static final double MIDDLE = 5.2;
    private static final double END = 14;
    private static final double BORE = 0.8;
    private static final Vec3 OUT = new Vec3(0, 27.9, END);
    private static final Vec3 IN = new Vec3(-11.5, 26, END);

    /** Where the water leaves for the radiator, in the vehicle's frame, and where it comes back. */
    Flange outlet() {
        return new Flange(ahead.at(OUT), ahead.way(OnTheFront.AHEAD));
    }

    Flange inlet() {
        return new Flange(ahead.at(IN), ahead.way(OnTheFront.AHEAD));
    }

    /** It, its pulley on it. */
    Part part() {
        final OnTheFront front = new OnTheFront(ahead);
        final Spot at = layout.pump().at();
        final Spot idler = layout.upperIdler().at();
        final Shapes shapes = new Shapes(ROUND);
        final Outlines outlines = new Outlines(ROUND);
        final Spot left = new Spot(-12.5, 21);
        final List<Spot> foot = new ArrayList<>(outlines.circle(at, 5.8));
        foot.addAll(outlines.circle(idler, 1.9));
        foot.addAll(outlines.circle(left, 1.7));
        final List<Mesh> made = new ArrayList<>(List.of(
                new Plate(new Around(foot).outline(), List.of(), new Vec3(0, 0, (BACK + FOOT) / 2),
                        new Vec3(1, 0, 0), new Vec3(0, 1, 0), FOOT - BACK).mesh(),
                shapes.drum(front.at(at, FOOT), front.at(at, CASE), 5.4),
                shapes.drum(front.at(at, CASE), front.at(at, BeltLayout.AHEAD + 1.9), BORE),
                front.pulley(layout.pump(), BORE),
                neck(new Vec3(0, 23, MIDDLE), OUT), neck(new Vec3(-4.2, 21, MIDDLE), IN)));
        return front.part(NAME, Material.ALUMINIUM, true, front.named("cover", new Vec3(0, 0, 0), "belt",
                front.at(at, BeltLayout.AHEAD), "idler", front.at(idler, FOOT), "out", OUT, "in", IN),
                shapes.joined(made));
    }

    /** A neck from its case, along the cover and then ahead. */
    private Mesh neck(final Vec3 from, final Vec3 to) {
        return new BentPipe(new Bends(List.of(from, new Vec3(to.x(), to.y(), MIDDLE), to), 2.3).course(), NECK, WALL,
                ROUND).mesh();
    }
}
