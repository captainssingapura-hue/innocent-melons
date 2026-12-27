package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * A line between regions, or round them.
 *
 * @param name    what it is called in its study
 * @param follows what it follows
 * @param over    how many kilometres one region takes to go over into the other; nothing, where it is sharp
 * @param line    its corners, one after another
 */
public record Border(String name, Follows follows, int over, List<Spot> line) {

    public Border {
        line = List.copyOf(line);
        if (line.size() < 2) {
            throw new IllegalArgumentException("a border goes from somewhere to somewhere: " + name);
        }
    }
}
