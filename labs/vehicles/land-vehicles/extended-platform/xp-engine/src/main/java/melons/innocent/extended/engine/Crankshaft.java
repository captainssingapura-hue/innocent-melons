package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What the rods turn: its main journals; for each throw its pins, and the webs that hold them out, any of them with a
 * weight on it; and what is on it past its last bearings.
 *
 * @param figures what it is made to
 */
public record Crankshaft(CrankshaftFigures figures) {

    /** It, called {@code name}, with {@code points} on it, of the kind {@code kind}. */
    public Part part(final String name, final List<Point> points, final Leaf<EngineParts.Crankshafts> kind) {
        final List<Mesh> forms = new ArrayList<>();
        figures.mains().forEach(main -> forms.add(main.mesh(figures.round())));
        for (final CrankshaftFigures.Throwing thrown : figures.cranks()) {
            thrown.pins().forEach(pin -> forms.add(pin.mesh(figures.round())));
            thrown.webs().forEach(web -> forms.add(web(web)));
        }
        figures.ends().forEach(end -> forms.add(end.mesh(figures.round())));
        return new Part(name, Group.ENGINE, false, points, new Shapes(figures.round()).joined(forms), figures.made())
                .as(kind);
    }

    /** A web: as a band pulled tight round its pin, the crank's axis and its weight would lie. */
    private Mesh web(final CrankshaftFigures.Web web) {
        final CrankshaftFigures.Cheeks cheeks = figures.cheeks();
        final Spot pin = web.pin().middle();
        final double round = web.pin().radius() + cheeks.pin();
        final List<Spot> spots = new ArrayList<>();
        for (int k = 0; k < cheeks.steps(); k++) {
            final double t = 2 * Math.PI * k / cheeks.steps();
            spots.add(new Spot(pin.u() + round * Math.cos(t), pin.v() + round * Math.sin(t)));
            spots.add(new Spot(cheeks.main() * Math.cos(t), cheeks.main() * Math.sin(t)));
        }
        web.weight().ifPresent(weight -> {
            for (int k = 0; k <= weight.steps(); k++) {
                final double t = weight.towards()
                        + Math.toRadians(-weight.spread() + 2 * weight.spread() * k / weight.steps());
                spots.add(new Spot(weight.reach() * Math.sin(t), weight.reach() * Math.cos(t)));
            }
        });
        return new Plate(new Hull(spots).outline(), List.of(), new Vec3(0, 0, (web.from() + web.to()) / 2),
                new Vec3(1, 0, 0), new Vec3(0, 1, 0), web.to() - web.from()).mesh();
    }
}
