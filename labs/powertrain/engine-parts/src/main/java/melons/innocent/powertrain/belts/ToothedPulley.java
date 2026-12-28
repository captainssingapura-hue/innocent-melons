package melons.innocent.powertrain.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;

import java.util.List;

/**
 * A pulley for a toothed belt, its teeth cut as a chain's sprocket's are ({@link Sprocket}), with a flange either side
 * that keeps the belt on it.
 *
 * @param teeth how many teeth it has
 * @param pitch how far one of the belt's teeth is from the next
 * @param wide  how wide the belt is
 */
public record ToothedPulley(int teeth, double pitch, double wide) {

    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final int ROUND = 48;
    /** How far a flange stands past the teeth. */
    private static final double FLANGE = 0.5;

    /** How far round it is to the belt's line, the pitch its chord. */
    public double round() {
        return pitch / (2 * Math.sin(Math.PI / teeth));
    }

    /** What it is made of, its middle at {@code at}, square to the crank: its teeth, and its flanges. */
    public List<Mesh> forms(final Vec3 at) {
        final Shapes shapes = new Shapes(ROUND);
        final double side = wide / 2 + 0.15;
        return List.of(new Sprocket(teeth, round(), wide + 0.2).mesh(at, 0),
                shapes.drum(at.minus(ALONG.times(side + 0.2)), at.minus(ALONG.times(side)), round() + FLANGE),
                shapes.drum(at.plus(ALONG.times(side)), at.plus(ALONG.times(side + 0.2)), round() + FLANGE));
    }
}
