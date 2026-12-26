package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Vector;

import java.util.List;
import java.util.Optional;

/**
 * Every strip a road has anywhere along it, from its left to its right, and where among them its line runs: the line
 * its length, its slope and its height are told along.
 *
 * @param listed them, left to right, each its own name
 * @param line   how many of them lie to the left of the line
 */
public record Strips(List<Strip> listed, int line) implements Vector<Strip> {

    public Strips {
        listed = List.copyOf(listed);
        if (listed.stream().map(Strip::name).distinct().count() != listed.size()) {
            throw new IllegalArgumentException("each strip its own name: " + listed);
        }
        if (listed.stream().noneMatch(strip -> !(strip instanceof Strip.Barrier) && !(strip instanceof Strip.Kerb))) {
            throw new IllegalArgumentException("a road has a strip to go along: " + listed);
        }
        if (line < 0 || line > listed.size()) {
            throw new IllegalArgumentException("a road's line runs among its strips, not past " + line);
        }
    }

    /** How many there are. */
    public int count() {
        return listed.size();
    }

    /** The one called {@code name}. */
    public Optional<Strip> called(final String name) {
        return listed.stream().filter(strip -> strip.name().equals(name)).findFirst();
    }

    /**
     * The side of most of them the line is on: for one carriageway of two, the side towards the other. Lanes are added
     * and taken away on the other side.
     */
    public Side lined() {
        return 2 * line >= listed.size() ? Side.RIGHT : Side.LEFT;
    }
}
