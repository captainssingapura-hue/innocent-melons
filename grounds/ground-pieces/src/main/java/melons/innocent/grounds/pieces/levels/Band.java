package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.shade.Sliding;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Where round the eye land goes from as fine as it is made to the plainer level: all of it fine nearer than so far off,
 * all of it plain further off than so much more, and between the two between, either evenly or eased, setting off and
 * coming to rest gently. How far off is told by the shape the band has ({@link Boundary}).
 *
 * @param start how far off the band begins, in metres
 * @param width how wide it is, in metres
 * @param eased whether it is eased at both ends
 */
public record Band(double start, double width, boolean eased) {

    private static final double METRE = 100;
    /** The narrowest a band is, in centimetres: there is always some way from the one level to the other. */
    private static final double LEAST = 1;
    /** Further off than any land is looked at, in metres. */
    private static final double BEYOND = 1e7;

    /** A band beyond everything: all the land is as fine as it is made. */
    public Band() {
        this(BEYOND, 1, false);
    }

    public Band {
        if (!(start >= 0) || !(width >= 0)) {
            throw new IllegalArgumentException("a band begins some way off and is some way wide: " + start + ", "
                    + width);
        }
    }

    /** How far off everything is the plainer level, in centimetres. */
    public double ends() {
        return start * METRE + across();
    }

    private double across() {
        return Math.max(LEAST, width * METRE);
    }

    /**
     * What is told of it with each thing drawn, by whoever looks {@code ahead}, a way on the level, the eye being
     * {@code moved} from the spot the land goes by.
     */
    public Sliding.Told told(final Vec3 ahead, final Vec3 moved) {
        return new Sliding.Told(new Vec3(start * METRE, across(), eased ? 1 : 0), ahead.x(), ahead.z(), moved);
    }
}
