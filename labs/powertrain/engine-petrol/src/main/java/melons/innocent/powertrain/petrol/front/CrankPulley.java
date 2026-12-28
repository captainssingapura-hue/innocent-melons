package melons.innocent.powertrain.petrol.front;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The pulley on a crank's nose, with a groove for each belt that is turned from it.
 *
 * @param ahead what carries it to the engine's front
 * @param belts where they run, the one furthest ahead first
 */
record CrankPulley(Carrying ahead, List<BeltLayout> belts) {

    static final String NAME = "crank pulley";
    private static final double NOSE = 5;

    /** It, held where the first of the crank's bearings is, at {@code main}. */
    Part part(final Vec3 main) {
        final double back = main.minus(ahead.at(new Vec3(0, 0, 0))).dot(ahead.way(OnTheFront.AHEAD));
        final BeltLayout first = belts.getFirst();
        final OnTheFront front = new OnTheFront(ahead, first);
        final Vec3 middle = front.at(first.crank().at(), first.ahead());
        final Vec3 nose = new Vec3(0, 0, NOSE + 0.03);
        final Shapes shapes = new Shapes(32);
        final List<Mesh> made = new ArrayList<>(List.of(shapes.drum(nose, middle.plus(new Vec3(0, 0, 0.8)), 3.6),
                new Shapes(6).drum(middle.plus(new Vec3(0, 0, 0.8)), middle.plus(new Vec3(0, 0, 2.2)), 2.2)));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("crank", new Vec3(0, 0, back));
        for (int k = 0; k < belts.size(); k++) {
            final BeltLayout belt = belts.get(k);
            made.add(new OnTheFront(ahead, belt).pulley(belt.crank(), 2.9));
            named.put(k == 0 ? "belt" : "belt " + (k + 1), new Vec3(0, 0, belt.ahead()));
        }
        return front.part(NAME, Material.STEEL, true, named, shapes.joined(made)).as(new AccessoryParts.CrankPulley());
    }
}
