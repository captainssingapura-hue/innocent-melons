package melons.innocent.signs.lettering;

/**
 * One straight piece of a letter's outline, gone round with the letter on its left, so its outside is on its right:
 * where a letter stands proud of what it is on, a wall is raised along each.
 *
 * @param from where it begins
 * @param to   where it ends
 */
public record Edge(Flat from, Flat to) {

    /** The way out of the letter square to it, of length one; nothing where it has no length. */
    public Flat out() {
        final double dx = to.x() - from.x();
        final double dy = to.y() - from.y();
        final double length = Math.hypot(dx, dy);
        return length == 0 ? new Flat(0, 0) : new Flat(dy / length, -dx / length);
    }
}
