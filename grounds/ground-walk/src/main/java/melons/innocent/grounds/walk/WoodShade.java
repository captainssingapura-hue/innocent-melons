package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Locale;
import java.util.stream.Stream;

/**
 * What shades a tree drawn one by one too far off to stand for rays itself: {@code -Dland.growth.shade=}, nothing unless
 * it says.
 */
enum WoodShade {

    /** Nothing but what stands for rays between it and the sun: no other tree does, so a far wood is light. */
    NONE,
    /** The trees about it keep the sun from it as far as its cell's bake says they do there. */
    SUN,
    /** The same, and as much of the open sky besides, as they do from the sheet the cell is further off. */
    BAKE;

    /** Where the trees of a cell are placed from: its own corner, where they read its picture by where they stand. */
    Vec3 from(final WoodCell cell) {
        return this == NONE ? new Vec3(0, 0, 0) : cell.corner();
    }

    /** What a run asks for. */
    WoodShade asked() {
        final String asked = System.getProperty("land.growth.shade", "none");
        return Stream.of(values()).filter(one -> one.name().toLowerCase(Locale.ROOT).equals(asked)).findFirst()
                .orElse(NONE);
    }
}
