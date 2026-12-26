package melons.innocent.maps.land;

/** Something a map shows over its land, of one kind: shown or not, all of it together. */
public interface Layer {

    /** What it is called, where it can be asked for. */
    String name();

    /** Draws it on {@code sheet}. */
    void draw(Sheet sheet);
}
