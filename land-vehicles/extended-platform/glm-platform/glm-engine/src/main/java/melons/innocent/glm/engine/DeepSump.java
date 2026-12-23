package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * The oil pan of an engine standing upright, in line or in a V, pressed of steel: a tray as wide and as long as its
 * block's open bottom, bolted up under it. Its point: the crank's axis at the block's front. In the engine's own frame.
 *
 * @param figures the engine's figures
 * @param deep    how deep it is
 */
public record DeepSump(EngineFigures figures, double deep) {

    private static final double THICK = 0.2;

    public DeepSump {
        if (figures.boxer() || figures.twin()) {
            throw new IllegalArgumentException(figures.name() + ": its bottom is not open to a tray");
        }
    }

    /** It. */
    public Part part() {
        final double across = 2 * new UprightCase(figures, new BlockForm(figures)).skirt();
        final double length = figures.length();
        final double top = -UprightCase.SKIRT;
        final double low = top - deep;
        final Shapes shapes = new Shapes(8);
        final Mesh form = shapes.joined(List.of(
                shapes.box(new Vec3(0, low + THICK / 2, length / 2), across, THICK, length),
                shapes.box(new Vec3((across - THICK) / 2, top - deep / 2, length / 2), THICK, deep, length),
                shapes.box(new Vec3(-(across - THICK) / 2, top - deep / 2, length / 2), THICK, deep, length),
                shapes.box(new Vec3(0, top - deep / 2, THICK / 2), across, deep, THICK),
                shapes.box(new Vec3(0, top - deep / 2, length - THICK / 2), across, deep, THICK)));
        return new Part(figures.name() + " oil pan", Group.ENGINE, false,
                List.of(new Point("crank, front", new Vec3(0, 0, 0))), form, new Made(Material.STEEL, false))
                .as(new EngineParts.OilSump());
    }
}
