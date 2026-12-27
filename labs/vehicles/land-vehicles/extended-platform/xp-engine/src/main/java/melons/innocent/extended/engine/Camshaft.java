package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleFunction;

/**
 * What works an engine's valves in their turn: a shaft along the engine, the journals it turns in, and on it its
 * lobes; and, where one is made on it, the wheel it is driven by.
 *
 * @param shaft    what is between its journals and its lobes
 * @param wheel    the wheel made on it, if one is
 * @param journals what it turns in, and whatever else is round on it
 * @param lobes    its lobes
 * @param round    how many flat sides it is round in
 * @param made     what it is made of
 */
public record Camshaft(Length shaft, Optional<Mesh> wheel, List<Length> journals, List<Lobe> lobes, int round,
                       Made made) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    public Camshaft {
        journals = List.copyOf(journals);
        lobes = List.copyOf(lobes);
    }

    /**
     * A length of it.
     *
     * @param from   from how far along the engine
     * @param to     to how far
     * @param radius how far round it is
     */
    public record Length(double from, double to, double radius) {
    }

    /**
     * A lobe.
     *
     * @param at      how far along the engine its middle is
     * @param wide    how wide it is
     * @param outline its outline about the shaft's middle, across and up, as it stands at rest
     */
    public record Lobe(double at, double wide, List<Spot> outline) {
        public Lobe {
            outline = List.copyOf(outline);
        }
    }

    /** It, called {@code name}, with {@code points} on it, of the kind {@code kind}, its middle line {@code axis}. */
    public Part part(final String name, final DoubleFunction<Vec3> axis, final List<Point> points,
                     final Leaf<EngineParts.Camshafts> kind) {
        final Shapes shapes = new Shapes(round);
        final List<Mesh> forms = new ArrayList<>();
        forms.add(shapes.drum(axis.apply(shaft.from()), axis.apply(shaft.to()), shaft.radius()));
        wheel.ifPresent(forms::add);
        for (final Length journal : journals) {
            forms.add(shapes.drum(axis.apply(journal.from()), axis.apply(journal.to()), journal.radius()));
        }
        for (final Lobe lobe : lobes) {
            forms.add(new Plate(lobe.outline(), List.of(), axis.apply(lobe.at()), ACROSS, UP, lobe.wide()).mesh());
        }
        return new Part(name, Group.ENGINE, false, points, shapes.joined(forms), made).as(kind);
    }
}
