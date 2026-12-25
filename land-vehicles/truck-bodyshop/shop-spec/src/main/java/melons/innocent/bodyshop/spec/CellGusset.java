package melons.innocent.bodyshop.spec;

/**
 * A three-cornered plate in the angle of two bars, one of a pair.
 *
 * @param name  what it is called
 * @param in    the bar it is said by, that it is carried by
 * @param to    the other
 * @param at    the angle's corner, where the two bars' faces meet
 * @param one   the way it runs along the first
 * @param other the way it runs along the other
 * @param reach how far along each
 */
public record CellGusset(String name, String in, String to, Place at, Place one, Place other, double reach) {

    public CellGusset {
        one = one.unit();
        other = other.unit();
    }
}
