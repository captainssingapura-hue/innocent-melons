package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.Optional;

/**
 * How each tree of a land's woods is drawn, by how far off it is: by itself, at the stage its distance calls for, near
 * the eye; as a card with its picture on it, further off; and as part of the one mass the woods are, beyond that. Each
 * tree goes from one to the next at a distance of its own, some way about the two said, so that no ring shows where all
 * of them do; and the mass is told the same: of how much wood stands at a place, it draws as great a share as there are
 * trees that are its own so far off.
 *
 * @param near  how far off, in centimetres, half the trees are cards
 * @param cards how far off half are of the mass; nearer than the first of these, no tree is a card
 */
record Ring(double near, double cards) {

    /** How far about either distance the trees are spread, of it. */
    static final double SPREAD = 0.15;
    /** How high over its foot a tree is taken to be. */
    private static final double UP = 800;

    /** What a tree is drawn as. */
    enum As { ITSELF, CARD, MASS }

    /** What {@code tree} is seen from {@code eye}. */
    As as(final WoodDrawn.Planted tree, final Vec3 eye) {
        return as(far(tree, eye), own(tree));
    }

    /** What a tree so far off is, {@code own} saying where among the rest it changes, from none to one. */
    As as(final double far, final double own) {
        final double times = 1 + SPREAD * (2 * own - 1);
        return far < near * times ? As.ITSELF : far < cards * times ? As.CARD : As.MASS;
    }

    /** What every tree between two distances is; nothing, where they are not all the same. */
    Optional<As> all(final double least, final double most) {
        // the last of the nearest to change, and the first of the furthest: every other is one of them, or between
        final As first = as(least, 1);
        return first == as(most, 0) ? Optional.of(first) : Optional.empty();
    }

    /** Of the trees so far off, how many are the mass's. */
    double massed(final double far) {
        return Math.clamp((far - from()) / Math.max(1, to() - from()), 0, 1);
    }

    /** The nearest there is anything of the mass, and the nearest that all is; from the eye on, with no cards. */
    double from() {
        return cards * (1 - SPREAD);
    }

    double to() {
        return cards * (1 + SPREAD);
    }

    /** How far {@code tree} is from {@code eye}. */
    double far(final WoodDrawn.Planted tree, final Vec3 eye) {
        return stands(tree).minus(eye).length();
    }

    /** Where {@code tree} is taken to be: some way up it. */
    Vec3 stands(final WoodDrawn.Planted tree) {
        return new Vec3(tree.placed().at(0, 3), tree.placed().at(1, 3) + UP, tree.placed().at(2, 3));
    }

    /** Where among the rest a tree changes, from none to one: by its foot, scattered evenly, the same every time. */
    double own(final WoodDrawn.Planted tree) {
        long mixed = Double.doubleToLongBits(tree.placed().at(0, 3)) * 0x9e3779b97f4a7c15L
                + Double.doubleToLongBits(tree.placed().at(2, 3));
        mixed = (mixed ^ mixed >>> 30) * 0xbf58476d1ce4e5b9L;
        mixed = (mixed ^ mixed >>> 27) * 0x94d049bb133111ebL;
        return ((mixed ^ mixed >>> 31) >>> 11) * 0x1.0p-53;
    }
}
