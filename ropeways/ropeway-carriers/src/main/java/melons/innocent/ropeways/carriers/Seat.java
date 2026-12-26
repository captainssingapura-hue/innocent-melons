package melons.innocent.ropeways.carriers;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A place to sit in or on a carrier, in the carrier's own frame: where the sitter's hips come down on the seat, and
 * how far round from the way the carrier goes the sitter then faces, in degrees: nothing, forward; a half turn, back.
 *
 * @param name   what it is called
 * @param at     where the hips come down
 * @param turned how far round from ahead the sitter faces
 */
public record Seat(String name, Vec3 at, double turned) {
}
