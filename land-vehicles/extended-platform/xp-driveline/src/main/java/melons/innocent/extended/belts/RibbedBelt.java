package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;

import java.util.List;

/**
 * A flat ribbed belt on its line, as a ribbon; its ribs are not drawn.
 *
 * @param line  the line its middle runs along, across to the right and up
 * @param wide  how wide it is
 * @param thick how thick it is, ribs and all
 */
public record RibbedBelt(Serpentine line, double wide, double thick) {

    /** It, its middle {@code along} ahead. */
    public Mesh mesh(final double along) {
        return new Plate(line.line(-thick / 2), List.of(line.line(thick / 2)), new Vec3(0, 0, along), new Vec3(1, 0, 0),
                new Vec3(0, 1, 0), wide).mesh();
    }
}
