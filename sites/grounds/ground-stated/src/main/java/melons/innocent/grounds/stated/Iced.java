package melons.innocent.grounds.stated;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.grounds.core.Still;

/**
 * A still water as a month has it.
 *
 * @param water  its top
 * @param thick  how thick the ice on it is, in centimetres
 * @param snowed whether snow lies on that
 */
record Iced(Still.Lying water, double thick, boolean snowed) {

    /** How thick ice is before it is seen, and before whoever walks on it is borne, in centimetres. */
    private static final double SEEN = 1;
    private static final double BEARS = 10;
    /** How far from level a water's corners may be for it to be a lake's top, and no sheet laid on the land. */
    private static final double LEVEL = 1;

    /** Water with no ice on it. */
    Iced(final Still.Lying water) {
        this(water, 0, false);
    }

    boolean frozen() {
        return thick >= SEEN;
    }

    /** Whether it is walked on: it is thick enough, and lies over water and not on the very land. */
    boolean bears() {
        return thick >= BEARS && !water.pieces().isEmpty() && water.pieces().stream().allMatch(wet -> wet.corners()
                .stream().allMatch(corner -> Math.abs(corner.up() - water.middle().up()) < LEVEL));
    }

    /** What its top is of. */
    Material top() {
        return !frozen() ? new Materials.LakeWater() : snowed ? new Materials.Snow() : new Materials.Ice();
    }
}
