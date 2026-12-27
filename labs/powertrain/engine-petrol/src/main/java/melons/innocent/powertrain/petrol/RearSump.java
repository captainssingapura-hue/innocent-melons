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
 * An oil pan deep behind and shallow ahead, for an engine that stands over a crossmember with an axle under it: the
 * same tray as {@link DeepSump}, but that its floor comes up ahead, just clear of the crank's webs. The oil lies in the
 * deep end. Its point: the crank's axis at the block's front. In the engine's own frame.
 *
 * @param figures the engine's figures
 * @param ahead   how deep it is ahead
 * @param deep    how deep it is behind
 * @param from    how far behind the block's front the deep end begins
 * @param slope   over how long its floor goes down to it
 */
public record RearSump(EngineFigures figures, double ahead, double deep, double from, double slope) {

    private static final double THICK = 0.2;

    public RearSump {
        if (figures.boxer() || figures.twin()) {
            throw new IllegalArgumentException(figures.name() + ": its bottom is not open to a tray");
        }
        if (ahead > deep || slope <= 0 || from + slope >= figures.length()) {
            throw new IllegalArgumentException("deep behind and shallow ahead: " + ahead + ", " + deep + ", " + from);
        }
    }

    /** It. */
    public Part part() {
        final double across = 2 * new UprightCase(figures, new BlockForm(figures)).skirt();
        return new OilTray(across, -UprightCase.SKIRT, List.of(new Spot(0, ahead), new Spot(from, ahead),
                new Spot(from + slope, deep), new Spot(figures.length(), deep)), THICK, Optional.empty(),
                new Made(Material.STEEL, false)).part(figures.name() + " oil pan",
                List.of(new Point("crank, front", new Vec3(0, 0, 0))));
    }
}
