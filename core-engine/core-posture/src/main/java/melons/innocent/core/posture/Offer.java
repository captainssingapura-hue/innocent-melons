package melons.innocent.core.posture;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * One movement's offer for one part of the body: how it would have the part held, and how much it wants it.
 *
 * @param by   the movement offering, a leaf of the movements' tree
 * @param at   how much it wants the part
 * @param part how it would have the part held
 * @param <P>  what holds such a part
 */
public record Offer<P>(Leaf<?> by, Priority at, P part) {
}
