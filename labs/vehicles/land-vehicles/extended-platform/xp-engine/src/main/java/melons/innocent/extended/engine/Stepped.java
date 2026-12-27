package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What is round about one line and in steps: a pin with a shoulder, a piston on its foot, a screw with its nut.
 *
 * @param steps from one end to the other: how far round each is, and how long
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record Stepped(List<Spot> steps, int round, Made made) {
    public Stepped {
        steps = List.copyOf(steps);
        if (steps.isEmpty() || steps.stream().anyMatch(s -> s.u() <= 0 || s.v() <= 0)) {
            throw new IllegalArgumentException("a step that is nothing: " + steps);
        }
    }

    /** How long it is. */
    public double length() {
        return steps.stream().mapToDouble(Spot::v).reduce(0, Double::sum);
    }

    /** It, called {@code name}, from {@code from} {@code way}, of {@code kind}, its point "on" so far along it. */
    public Part part(final String name, final Vec3 from, final Vec3 way, final double on, final Leaf<?> kind) {
        final Shapes shapes = new Shapes(round);
        final List<Mesh> forms = new ArrayList<>();
        Vec3 at = from;
        for (final Spot step : steps) {
            final Vec3 next = at.plus(way.times(step.v()));
            forms.add(shapes.drum(at, next, step.u()));
            at = next;
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("on", from.plus(way.times(on)))),
                shapes.joined(forms), made).as(kind);
    }
}
