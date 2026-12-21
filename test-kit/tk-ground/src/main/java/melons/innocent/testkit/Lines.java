package melons.innocent.testkit;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * Lines written over the picture, low in its middle, in amber: what a going told each step has to say.
 *
 * @param lines the lines, the first highest
 */
record Lines(List<String> lines) {

    /** How high the letters over the picture are, how far apart their lines, and how low the lowest is. */
    private static final double LETTER = 0.04;
    private static final double LINE = 0.075;
    private static final double FOOT = -0.78;

    Lines {
        lines = List.copyOf(lines);
    }

    /** Them, by {@code pass} over the picture. */
    void written(final Pass pass, final Overlay.Over over) {
        final Vec3 amber = new Vec3(1, 0.78, 0.25);
        for (int line = 0; line < lines.size(); line++) {
            over.text(pass, lines.get(line), -over.wide(lines.get(line), LETTER) / 2,
                    FOOT + (lines.size() - 1 - line) * LINE, LETTER, amber);
        }
    }
}
