package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * What a key does just now, in a line low in the middle of the picture; nothing drawn, where it says nothing.
 *
 * @param said the line
 */
record Hint(String said) {

    private static final double LETTER = 0.045;

    void drawn(final Pass pass, final Overlay.Over over) {
        if (!said.isEmpty()) {
            final double wide = over.wide(said, LETTER);
            over.shade(pass, -wide / 2 - 0.03, -0.62, wide / 2 + 0.03, -0.62 + LETTER + 0.04);
            over.text(pass, said, -wide / 2, -0.6, LETTER, new Vec3(1, 0.85, 0.35));
        }
    }
}
