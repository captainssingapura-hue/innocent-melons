package melons.innocent.glm.model;

import melons.innocent.parts.core.Assembled;

/**
 * A vehicle put together, and what it is seen in: handed over as one, so that whoever shows it shows it as its own
 * paint shop has it, and not as such parts come.
 *
 * @param built    it, put together
 * @param finishes what its parts are seen in
 */
public record Finished(Assembled built, Finishes finishes) {
}
