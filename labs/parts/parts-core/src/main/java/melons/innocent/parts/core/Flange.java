package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A flange that something is bolted to, as a propeller shaft to an axle's.
 *
 * @param at  the middle of its face
 * @param way the way it faces
 */
public record Flange(Vec3 at, Vec3 way) {
}
