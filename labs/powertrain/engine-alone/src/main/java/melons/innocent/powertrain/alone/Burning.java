package melons.innocent.powertrain.alone;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;

/**
 * A charge burning in an engine at a moment, or as much of it as is of one form.
 *
 * @param form   its form; the same object each time for the same engine, so it need be sent to a card only once
 * @param at     what carries that to where it burns, the engine as it is built
 * @param bright how bright it is, a share of the most, nought to one
 */
public record Burning(Mesh form, Mat4 at, double bright) {
}
