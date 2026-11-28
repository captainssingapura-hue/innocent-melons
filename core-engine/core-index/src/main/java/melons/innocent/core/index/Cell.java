package melons.innocent.core.index;

/**
 * A cell of the index: its level, and which cell of that level it is, counted across, up and along from the world's
 * middle.
 *
 * @param level  its level, nothing the top
 * @param across which it is across
 * @param up     which it is up
 * @param along  which it is along
 */
public record Cell(int level, long across, long up, long along) {
}
