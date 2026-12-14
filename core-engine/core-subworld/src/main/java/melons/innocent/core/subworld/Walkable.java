package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.Optional;

/**
 * A surface to walk on, as a thing provides it. The surface is nothing of itself: it is what a walk is told at a
 * spot, how high the ground is there, which way it faces and how well it grips, and where it is not, it says so.
 * Whoever provides it says what it is called and what kind of sub-world it belongs to, and that kind, paired with
 * walking, is what picks the engine that walks on it: a room's floor is always walked as indoors is, the open
 * ground as the open is.
 */
public interface Walkable {

    /** What provides it. */
    String provider();

    /** What kind of sub-world its provider belongs to. */
    Leaf<?> world();

    /** What a walk is told so far across and along; nothing, where the surface is not. */
    Optional<Footing> at(double across, double along);

    /**
     * What a walk is told so far across and along of the surface no higher than {@code from} and no more than
     * {@code reach} under it: for what lies one over another, as a building's floors do. A surface that is only
     * ever in one place over a spot says what it always says.
     */
    default Optional<Footing> under(final double across, final double along, final double from,
                                    final double reach) {
        return at(across, along);
    }
}
