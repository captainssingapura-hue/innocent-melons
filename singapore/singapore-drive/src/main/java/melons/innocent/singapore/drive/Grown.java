package melons.innocent.singapore.drive;

import melons.innocent.plants.tree.Kind;

import java.util.Arrays;

/**
 * A tree as a road's specification names it, found among those the plants lab grows.
 *
 * @param name its name
 */
record Grown(String name) {

    /** Its kind; refused, if the plants lab grows none called so. */
    Kind kind() {
        return Arrays.stream(Kind.values()).filter(kind -> kind.said().equalsIgnoreCase(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no tree is grown that is called " + name));
    }
}
