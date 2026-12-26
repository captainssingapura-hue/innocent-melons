package melons.innocent.core.walk;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Defaults;
import melons.innocent.physics.existences.Movements;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The marches there are, each bound to its leaf of the movements' tree. How a walker's legs go is a leaf of that
 * tree, a fact of its description; a walk is bound to nothing here and goes as a walk does, and a march is found
 * at its own leaf or at the generic of the nearest branch above it, so a march nobody has said anything of is
 * marched as any march is.
 *
 * <p>The Chinese drill's two, 齐步 and 正步, are at the paces and stances the body shop has them at. The British
 * drill's two are from general knowledge of that drill and checked against no manual: the quick march at 116
 * paces of thirty inches a minute with the arms straight and swung shoulder high, and the slow march of ceremony
 * at 65, the toe pointed, the arms still.
 */
record Drills(Defaults movements) {

    /** The marches bound to their leaves. */
    private Map<Leaf<?>, Drill> bound() {
        final Map<Leaf<?>, Drill> bound = new LinkedHashMap<>();
        bound.put(new Movements.GenericMarch(), new Drill(116, 75, 0.60, 0.09, 0, 0.5,
                new Spot(20, -40, 40), new Spot(20, -58, -30), 0));
        // 齐步: the fist before the lowest button, the forearm turned in; back straight behind the seam
        bound.put(new Movements.QuickMarch(), new Drill(119, 75, 0.60, 0.09, 0, 0.5,
                new Spot(5, -46, 30), new Spot(20, -60, -30), 0));
        // 正步: the leg kicked out straight, the sole a hand's breadth and more off the ground; the arm snapped
        // across the chest and held
        bound.put(new Movements.ParadeStep(), new Drill(112, 75, 0.56, 0.26, 0.12, 0.7,
                new Spot(3, -36, 24), new Spot(20, -60, -30), 1));
        // the British quick march: the arm straight, forward as high as the shoulder
        bound.put(new Movements.BritishQuickMarch(), new Drill(116, 76, 0.60, 0.08, 0, 0.5,
                new Spot(18, -2, 65), new Spot(19, -54, -38), 0));
        // the British slow march: the toe pointed and slid forward, the arms still at the sides
        bound.put(new Movements.BritishSlowMarch(), new Drill(65, 76, 0.66, 0.05, 0.16, 0.62,
                new Spot(21, -66, 2), new Spot(21, -66, 2), 0));
        return bound;
    }

    /** The march {@code gait} is; nothing, where it is a walk. */
    Optional<Drill> of(final Leaf<?> gait) {
        if (gait.equals(new Movements.GenericWalk())) {
            return Optional.empty();
        }
        return movements.found(gait, bound());
    }
}
