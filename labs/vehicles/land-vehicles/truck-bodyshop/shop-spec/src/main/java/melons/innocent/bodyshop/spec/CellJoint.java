package melons.innocent.bodyshop.spec;

/**
 * Where one part of a cell is joined to another; on the right, where it is on both sides.
 *
 * @param carrier the one it is carried by
 * @param carried the one carried
 * @param at      where they meet
 */
public record CellJoint(String carrier, String carried, Place at) {
}
