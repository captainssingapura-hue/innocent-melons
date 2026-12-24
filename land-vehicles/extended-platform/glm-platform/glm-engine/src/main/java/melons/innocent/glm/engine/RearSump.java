package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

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
        final double end = figures.length();
        final double top = -UprightCase.SKIRT;
        final Shapes shapes = new Shapes(8);
        final Mesh form = shapes.joined(List.of(side((across - THICK) / 2, end), side((THICK - across) / 2, end),
                floor(across, new Spot(0, top - ahead), new Spot(from, top - ahead)),
                floor(across, new Spot(from, top - ahead), new Spot(from + slope, top - deep)),
                floor(across, new Spot(from + slope, top - deep), new Spot(end, top - deep)),
                shapes.box(new Vec3(0, top - ahead / 2, THICK / 2), across, ahead, THICK),
                shapes.box(new Vec3(0, top - deep / 2, end - THICK / 2), across, deep, THICK)));
        return new Part(figures.name() + " oil pan", Group.ENGINE, false,
                List.of(new Point("crank, front", new Vec3(0, 0, 0))), form, new Made(Material.STEEL, false))
                .as(new EngineParts.OilSump());
    }

    /** One of its sides, its middle {@code x} across. */
    private Mesh side(final double x, final double end) {
        final double top = -UprightCase.SKIRT;
        return new Plate(List.of(new Spot(0, top), new Spot(0, top - ahead), new Spot(from, top - ahead),
                new Spot(from + slope, top - deep), new Spot(end, top - deep), new Spot(end, top)), List.of(),
                new Vec3(x, 0, 0), new Vec3(0, 0, 1), new Vec3(0, 1, 0), THICK).mesh();
    }

    /** Its floor from {@code a} to {@code b}, each so far behind the block's front and so high: its underside there. */
    private Mesh floor(final double across, final Spot a, final Spot b) {
        final Vec3 way = new Vec3(0, b.v() - a.v(), b.u() - a.u());
        final Vec3 up = new Vec3(0, way.z(), -way.y()).unit();
        return new Plate(List.of(new Spot(-across / 2, 0), new Spot(across / 2, 0), new Spot(across / 2, way.length()),
                new Spot(-across / 2, way.length())), List.of(), new Vec3(0, a.v(), a.u()).plus(up.times(THICK / 2)),
                new Vec3(1, 0, 0), way.unit(), THICK).mesh();
    }
}
