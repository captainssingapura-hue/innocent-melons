package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What sprays a cylinder's fuel into it, opened and shut by the electricity to its head: from its nozzle up, one round
 * length on another. Its needle and what works that are not drawn.
 *
 * @param steps its lengths, each to so far from its nozzle's end and so far round
 * @param feed  how far from its nozzle's end its fuel comes in at its side
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record FuelInjector(List<Spot> steps, double feed, int round, Made made) {

    public FuelInjector {
        steps = List.copyOf(steps);
    }

    /** How far round it is so far from its nozzle's end. */
    public double radius(final double from) {
        return steps.stream().filter(s -> from <= s.u()).findFirst().orElseThrow().v();
    }

    /** How long it is. */
    public double length() {
        return steps.getLast().u();
    }

    /**
     * It, its nozzle's end at {@code tip}, going {@code up} from there; its fuel coming in on the side {@code side}.
     * Its points: its tip, and where its fuel comes in.
     */
    public Part part(final String name, final Vec3 tip, final Vec3 up, final Vec3 side) {
        final Shapes shapes = new Shapes(round);
        final List<Mesh> forms = new ArrayList<>();
        double from = 0;
        for (final Spot step : steps) {
            forms.add(shapes.drum(tip.plus(up.times(from)), tip.plus(up.times(step.u())), step.v()));
            from = step.u();
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("tip", tip), new Point("fuel",
                tip.plus(up.times(feed)).plus(side.times(radius(feed))))), shapes.joined(forms), made)
                .as(new AirAndFuel.FuelInjector());
    }
}
