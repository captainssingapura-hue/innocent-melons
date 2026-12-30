package melons.innocent.grounds.works;

import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Relief;

import java.util.List;

/** Something a map has laid along its land, as specified: what it comes to on the land as that lies is worked out. */
public interface Laying {

    /** It on {@code natural}. */
    Stretch on(Relief natural);

    /**
     * What it digs there, told no more finely than to be {@code off} centimetres off itself at most, and nowhere higher
     * than it is told finely: for whoever is far from it. As finely as ever, unless it knows how to tell it otherwise.
     */
    default List<Dug> dug(final Relief natural, final double off) {
        return on(natural).dug();
    }
}
