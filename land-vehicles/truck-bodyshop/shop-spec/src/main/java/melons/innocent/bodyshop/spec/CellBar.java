package melons.innocent.bodyshop.spec;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.List;

/**
 * One hollow bar, of a cab's safety cell or of a cargo bed: straight, or bent sharply once or more.
 *
 * @param name    what it is called
 * @param kind    what kind of part it is
 * @param paired  whether there is one on each side; the right one is said
 * @param line    its middle line, from end to end, and where it bends
 * @param section its section
 * @param facing  the way its section's width runs, as near as it can square to its line
 * @param first   where it is cut off where its line begins
 * @param last    and where that ends
 */
public record CellBar(String name, Leaf<?> kind, boolean paired, List<Place> line, BoxSection section, Place facing,
                      Cut first, Cut last) {

    public CellBar {
        line = List.copyOf(line);
        if (line.size() < 2) {
            throw new IllegalArgumentException(name + ": a bar runs from one place to another");
        }
    }

    /** How long its middle line is. */
    public double length() {
        double all = 0;
        for (int k = 1; k < line.size(); k++) {
            all += line.get(k).minus(line.get(k - 1)).length();
        }
        return all;
    }
}
