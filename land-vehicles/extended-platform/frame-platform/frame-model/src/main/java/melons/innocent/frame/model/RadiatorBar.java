package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * The bar under a truck's radiator: a closed section ({@link Tube}) dipping deep between the rails, a plate at each end
 * bolted to the rail's web. Its own frame is down the frame's middle, as high as the rails' middle. Its points: where
 * it meets each rail, and the middle of its top, which the radiator will stand on.
 *
 * @param frame the frame it is of
 */
public record RadiatorBar(TruckFrame frame) {

    /** The point the radiator stands on. */
    public static final String REST = "radiator";
    private static final int ROUND = 24;
    private static final double WELD = 0.5;
    /** How much wider its end plates are than it is, and how high they are. */
    private static final double WIDER = 6;
    private static final double HIGH = 17;

    /** It. */
    public Part part() {
        final double out = inside(0);
        return new Part(TruckFrame.RADIATOR, Group.FRAME, false, List.of(new Point(BeamBar.RAIL, new Vec3(out, 0, 0)),
                new Point("rail, left", new Vec3(-out, 0, 0)), new Point(REST, new Vec3(0, tube().level(0)
                + is().high() / 2, 0))), new Shapes(ROUND).joined(meshes()), new Made(Material.STEEL, false))
                .as(is().kind());
    }

    /** It, its end plates and its welds, each a closed form. */
    List<Mesh> meshes() {
        final double thick = thick();
        final double weld = Math.min(thick, WELD);
        final DoubleUnaryOperator end = u -> inside(u) - thick;
        final List<Mesh> all = new ArrayList<>(List.of(tube().mesh()));
        for (final int side : List.of(1, -1)) {
            all.addAll(new EndPlate(is().wide() + WIDER, HIGH, thick, this::inside, side).meshes());
            all.add(new Fillet(new Ring(is().wide(), is().high(), is().round()), end, -1, weld, side).mesh());
        }
        return all;
    }

    private Tube tube() {
        return new Tube(is(), thick(), u -> inside(u) - thick(), is().level());
    }

    private Crossmember is() {
        return frame.radiator();
    }

    private double thick() {
        return frame.thick().of(is().kind());
    }

    /** How far out the right rail's web's inner side is, {@code ahead} of its middle. */
    private double inside(final double ahead) {
        return frame.inside(is().along() + ahead);
    }
}
