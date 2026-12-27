package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.OilTray;

import java.util.List;
import java.util.Optional;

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
        return new OilTray(across, -UprightCase.SKIRT, List.of(new Spot(0, deep), new Spot(figures.length(), deep)),
                THICK, Optional.empty(), new Made(Material.STEEL, false)).part(figures.name() + " oil pan",
                List.of(new Point("crank, front", new Vec3(0, 0, 0))));
    }
}
