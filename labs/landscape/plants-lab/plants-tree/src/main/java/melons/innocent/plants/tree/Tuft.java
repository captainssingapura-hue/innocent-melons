package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The needles round the end of one twig, as a brush of them: where the twig ends, which way the brush points, how far
 * it reaches from there, how deep within the crown it is, and which side bough, which bough and which ring it grows
 * on, each by a number of its own, for a coarser form to gather by. In the tree's own frame, centimetres.
 *
 * @param at    where its twig ends, which is its middle
 * @param along the way it points, one long
 * @param reach how far its needles reach from its middle
 * @param deep  how far within the crown it is, from the outside, for the shade it stands in
 * @param side  the side bough it grows on, by its number in the tree
 * @param bough the bough it grows on
 * @param ring  the ring that bough is of, the lowest nought
 */
public record Tuft(Vec3 at, Vec3 along, double reach, double deep, int side, int bough, int ring) {

    /** Whether {@code spot} is within it. */
    public boolean holds(final Vec3 spot) {
        return spot.minus(at).length() <= reach;
    }
}
