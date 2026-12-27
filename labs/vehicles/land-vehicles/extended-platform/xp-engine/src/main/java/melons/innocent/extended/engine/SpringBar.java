package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a row of springs pushes up against: a flat bar on posts, a stub under it in each spring to keep that in its
 * place.
 *
 * @param bar  how wide it is, and how thick
 * @param post how wide a post is across it, and along
 * @param stub how far round a stub is, and how long
 * @param round how many flat sides those are round in
 * @param made  what it is made of
 */
public record SpringBar(Spot bar, Spot post, Spot stub, int round, Made made) {

    private static final Vec3 UP = new Vec3(0, 1, 0);

    /**
     * It, called {@code name}, its underside {@code high} over each of {@code feet}, one before the other along the
     * engine, its middle {@code in} from theirs; over {@code springs}. Its points: "foot 1" and so on, and "spring 1".
     */
    public Part part(final String name, final List<Vec3> feet, final double high, final double in,
                     final List<Vec3> springs) {
        final Shapes shapes = new Shapes(round);
        final Vec3 across = new Vec3(-in, 0, 0);
        final Vec3 over = UP.times(high + bar.v() / 2);
        final Vec3 middle = feet.getFirst().plus(feet.getLast()).times(0.5);
        final List<Mesh> forms = new ArrayList<>(List.of(shapes.box(middle.plus(across).plus(over), bar.u(), bar.v(),
                feet.getFirst().minus(feet.getLast()).length() + post.v())));
        final List<Point> points = new ArrayList<>();
        for (int k = 0; k < feet.size(); k++) {
            forms.add(shapes.box(feet.get(k).plus(UP.times(high / 2)), post.u(), high, post.v()));
            points.add(new Point("foot " + (k + 1), feet.get(k)));
        }
        for (int k = 0; k < springs.size(); k++) {
            forms.add(shapes.drum(springs.get(k).minus(UP.times(stub.v())), springs.get(k), stub.u()));
            points.add(new Point("spring " + (k + 1), springs.get(k)));
        }
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made)
                .as(new EngineParts.EngineBrakeSpringBar());
    }
}
