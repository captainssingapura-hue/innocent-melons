package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The water pump on the engine's front, over the crank: a foot that one of what presses on the belt is bolted to as
 * well, the pump's round case, a neck that the water leaves by for the radiator, and one that it comes back by. What
 * is inside, and the thermostat, are not drawn.
 *
 * @param ahead  what carries it to the engine's front
 * @param layout where the belt runs
 * @param size   how it is made
 */
public record WaterPump(Carrying ahead, BeltLayout layout, PumpSize size) {

    /** What it is called. */
    public static final String NAME = "water pump";
    private static final double WALL = 0.4;
    private static final int ROUND = 32;

    /** Where the water leaves for the radiator, in the vehicle's frame, and where it comes back. */
    public Flange outlet() {
        return end(size.out());
    }

    public Flange inlet() {
        return end(size.in());
    }

    private Flange end(final List<Vec3> neck) {
        return new Flange(ahead.at(neck.getLast()), ahead.way(neck.getLast().minus(neck.get(neck.size() - 2)).unit()));
    }

    /** It, but for its pulley. */
    public Part part() {
        final OnTheFront front = new OnTheFront(ahead, layout);
        final Spot at = layout.pump().at();
        final Spot idler = size.held();
        final Shapes shapes = new Shapes(ROUND);
        final Outlines outlines = new Outlines(ROUND);
        final List<Spot> foot = new ArrayList<>(outlines.circle(at, 5.8));
        foot.addAll(outlines.circle(idler, 1.9));
        size.feet().forEach(f -> foot.addAll(outlines.circle(f, 1.7)));
        final List<Mesh> made = new ArrayList<>(List.of(
                new Plate(new Hull(foot).outline(), List.of(), new Vec3(0, 0, (size.back() + size.foot()) / 2),
                        new Vec3(1, 0, 0), new Vec3(0, 1, 0), size.foot() - size.back()).mesh(),
                shapes.drum(front.at(at, size.foot()), front.at(at, size.ahead()), 5.4),
                neck(size.out()), neck(size.in())));
        size.body().ifPresent(body -> made.add(shapes.drum(front.at(at, body.from()), front.at(at, size.back()),
                body.round())));
        size.legs().forEach(leg -> made.add(shapes.drum(front.at(leg.at(), leg.from() + 0.03),
                front.at(leg.at(), size.back()), 1.5)));
        return front.part(NAME, Material.ALUMINIUM, true, front.named("cover", new Vec3(0, 0, 0), "shaft",
                front.at(at, size.ahead()), "idler", front.at(idler, size.foot()), "out", size.out().getLast(), "in",
                size.in().getLast()), shapes.joined(made)).as(new EngineParts.WaterPump());
    }

    private Mesh neck(final List<Vec3> through) {
        return new BentPipe(new Bends(through, size.bent()).course(), size.neck(), WALL, ROUND).mesh();
    }
}
