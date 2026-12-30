package melons.innocent.grounds.works.under;

import melons.innocent.core.faces.Faces;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.growing.Claim;

/** Something built as it stands: what it is, as it is met and as it is seen, and what is dug for it. */
interface Standing {

    Mass solid();

    Faces faces();

    Digs dug();

    /** What ground it takes for its own. */
    Claim takes();
}
