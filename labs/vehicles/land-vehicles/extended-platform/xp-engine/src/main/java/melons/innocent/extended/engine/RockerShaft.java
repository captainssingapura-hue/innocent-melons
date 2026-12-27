package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;

/**
 * What an engine's rockers swing on: a bar along the head, hollow for their oil, held down by bolts through it.
 *
 * @param outer how far round it is
 * @param inner how far round its hole is
 * @param head  how far round a bolt's head is
 * @param high  how far over its middle that reaches
 * @param round how many flat sides it is round in
 * @param made  what it is made of
 */
public record RockerShaft(double outer, double inner, double head, double high, int round, Made made) {

    /**
     * It, called {@code name}, from {@code from} to {@code to}, bolted down at {@code bolts}, its hole stopped at each
     * of {@code stops}, {@code points} on it.
     */
    public Part part(final String name, final Vec3 from, final Vec3 to, final List<Vec3> bolts, final List<Vec3> stops,
                     final Vec3 up, final List<Point> points) {
        final Shapes shapes = new Shapes(round);
        final Vec3 middle = from.plus(to).times(0.5);
        final List<Mesh> forms = new ArrayList<>(List.of(new Sleeve(middle, to.minus(from), to.minus(from).length(),
                outer, inner, round).mesh()));
        bolts.forEach(at -> forms.add(shapes.drum(at.plus(up.times(outer * 0.9)), at.plus(up.times(high)), head)));
        final Vec3 half = to.minus(from).unit().times(inner);
        stops.forEach(at -> forms.add(shapes.drum(at.minus(half), at.plus(half), inner)));
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made)
                .as(new EngineParts.RockerShaft());
    }
}
