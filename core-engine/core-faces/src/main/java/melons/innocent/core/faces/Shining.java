package melons.innocent.core.faces;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

/**
 * An oblong of a thing's faces that gives light of its own, in the thing's own frame: its middle, and the two
 * half-edges that span it, so that it faces the way from {@code across} round to {@code up} (their cross) and gives
 * nothing behind; what it is of, as its faces are; and how much of the oblong those faces fill, from nothing to one,
 * so that what it gives in all is what they give. Worked out from the faces alone ({@link Faces#shining}), so the
 * light a thing gives and the faces it is seen to glow with cannot disagree.
 *
 * @param middle where its middle is
 * @param across half of one edge, the way across it
 * @param up     half of the other edge, the way up it
 * @param cover  what its faces are of: their material, which says how bright it glows, and their colour
 * @param share  how much of the oblong they fill
 */
public record Shining(Spot middle, Spot across, Spot up, Cover cover, double share) implements Scalar {
}
