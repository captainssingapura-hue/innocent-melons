package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A flange a propeller shaft is bolted to.
 *
 * @param at  the middle of its face
 * @param way the way it faces
 */
public record Flange(Vec3 at, Vec3 way) {
}
