package melons.innocent.bodyshop.spec;

/**
 * A place that a cell is held up at, on the right.
 *
 * @param bar  the bar it is on
 * @param name what it is called
 * @param at   where it is
 */
public record CellHold(String bar, String name, Place at) {
}
