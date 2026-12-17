package melons.innocent.lifts.spec;

/**
 * What some of a lift's lining is of, as whoever states it says it; which material of the lab's that is, is for
 * whoever draws it.
 *
 * @param of     what it is
 * @param colour its colour, red, green and blue a byte each, where that is for whoever states it to say
 */
public record Finish(Of of, int colour) {

    /** The kinds there are. */
    public enum Of {
        STEEL, BRONZE, TIMBER, STONE, RUBBER,
        /** Painted, in the colour said. */
        PAINT,
        /** A lamp, giving light of the colour said. */
        LAMP
    }

    /** One whose colour is its own. */
    public Finish(final Of of) {
        this(of, 0xffffff);
    }
}
