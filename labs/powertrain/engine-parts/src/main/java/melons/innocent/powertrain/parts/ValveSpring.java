package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;

/**
 * What shuts a valve: a coil of wire round its stem, from its seat on the head up to the retainer.
 *
 * @param coil   how far from the stem's middle its wire's middle is
 * @param wire   how far round its wire is
 * @param turns  how many turns it has
 * @param fitted how long it is with its valve shut
 * @param made   what it is made of
 */
public record ValveSpring(double coil, double wire, int turns, double fitted, Made made) {

    /** Into how many a turn is cut, and how many flat sides its wire is round in. */
    private static final int CUTS = 12;
    private static final int ROUND = 6;

    /** It, called {@code name}, its seat {@code foot} up the stem, so far up being {@code up}, that {@code way}. */
    public Part part(final String name, final DoubleFunction<Vec3> up, final double foot, final Vec3 way) {
        final Vec3 b = new Vec3(0, 0, 1);
        final Vec3 c = way.cross(b).unit();
        final List<Vec3> line = new ArrayList<>();
        final int steps = turns * CUTS;
        for (int i = 0; i <= steps; i++) {
            final double t = 2 * Math.PI * i / CUTS;
            line.add(up.apply(foot + (fitted - wire * 2) * i / steps + wire).plus(b.times(coil * Math.cos(t)))
                    .plus(c.times(coil * Math.sin(t))));
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point("seat", up.apply(foot))),
                new Shapes(ROUND).pipe(line, wire), made).as(new EngineParts.ValveSpring());
    }
}
