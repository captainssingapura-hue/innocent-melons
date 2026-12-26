package melons.innocent.grounds.works;

import melons.innocent.grounds.core.Relief;

/** Something a map has laid along its land, as specified: what it comes to on the land as that lies is worked out. */
public interface Laying {

    /** It on {@code natural}. */
    Stretch on(Relief natural);
}
