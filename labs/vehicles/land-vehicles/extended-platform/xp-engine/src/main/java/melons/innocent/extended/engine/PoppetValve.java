package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * What lets a cylinder's air in or its gases out: a round head flush with the cylinder's roof, a stem up from it, near
 * its top the retainer its spring pushes up on, and over that a bucket, where a cam presses on it straight.
 *
 * @param radius   how far round its head is
 * @param edge     how thick its head is at its edge
 * @param neck     what is between its head and its stem
 * @param stem     how far round its stem is
 * @param tip      how far up its stem ends
 * @param retainer what its spring pushes on
 * @param bucket   what a cam presses on, if one does
 * @param round    how many flat sides it is round in
 * @param made     what it is made of
 */
public record PoppetValve(double radius, double edge, Neck neck, double stem, double tip, Collar retainer,
                          Optional<Collar> bucket, int round, Made made) {

    /** What is between a valve's head and its stem. */
    public sealed interface Neck {
    }

    /**
     * A step, {@code radius} round and {@code high}.
     *
     * @param radius how far round
     * @param high   how high
     */
    public record Step(double radius, double high) implements Neck {
    }

    /**
     * A sweep in from its head's edge to its stem, as a trumpet's.
     *
     * @param places how far up it is how far round, from its edge in
     */
    public record Swept(List<Spot> places) implements Neck {
        public Swept {
            places = List.copyOf(places);
        }
    }

    /**
     * Something round its stem.
     *
     * @param from   how far up the stem it begins
     * @param to     how far up it ends
     * @param radius how far round it is
     */
    public record Collar(double from, double to, double radius) {
    }

    /** It, called {@code name}, so far up its stem from its seat being {@code up}. */
    public Part part(final String name, final DoubleFunction<Vec3> up) {
        final Shapes shapes = new Shapes(round);
        final List<Mesh> forms = new ArrayList<>();
        switch (neck) {
            case Step step -> {
                forms.add(shapes.drum(up.apply(0), up.apply(edge), radius));
                forms.add(shapes.drum(up.apply(edge), up.apply(edge + step.high()), step.radius()));
                forms.add(shapes.drum(up.apply(0), up.apply(tip), stem));
            }
            case Swept swept -> forms.add(turned(swept, up));
        }
        forms.add(shapes.drum(up.apply(retainer.from()), up.apply(retainer.to()), retainer.radius()));
        bucket.ifPresent(on -> forms.add(shapes.drum(up.apply(on.from()), up.apply(on.to()), on.radius())));
        return new Part(name, Group.ENGINE, false, List.of(new Point("seat", up.apply(0))), shapes.joined(forms),
                made).as(new EngineParts.Valve());
    }

    /** Its head, its neck and its stem turned as one. */
    private Mesh turned(final Swept swept, final DoubleFunction<Vec3> up) {
        final double middle = stem / 1000;
        final List<Spot> outline = new ArrayList<>(List.of(new Spot(0, middle), new Spot(0, radius),
                new Spot(edge, radius)));
        outline.addAll(swept.places());
        outline.add(new Spot(tip, stem));
        outline.add(new Spot(tip, middle));
        return new Lathed(up.apply(0), up.apply(1).minus(up.apply(0)), outline, round).mesh();
    }
}
