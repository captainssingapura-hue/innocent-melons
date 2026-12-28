package melons.innocent.earth.studies;

import java.util.List;

/**
 * A part of the Earth, and what is studied of it.
 *
 * @param name    what it is called
 * @param studies the studies of it
 */
public record Part(String name, List<Study> studies) {
}
