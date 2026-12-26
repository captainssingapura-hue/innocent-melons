package melons.innocent.grounds.works;

/** What a groundwork does at a spot. */
public enum Does {

    /** There is nothing there, whatever the terrain would have: it is dug out. */
    REMOVES,
    /** There is something of the groundwork there: earth it has banked up, or a thing it has installed. */
    ADDS,
    /** It leaves the spot to the terrain. */
    NOTHING
}
