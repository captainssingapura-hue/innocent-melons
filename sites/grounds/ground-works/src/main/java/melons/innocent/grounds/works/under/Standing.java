package melons.innocent.grounds.works.under;

import melons.innocent.core.faces.Faces;
import melons.innocent.grounds.core.Digs;
import melons.innocent.grounds.core.Mass;

/** Something built as it stands: what it is, as it is met and as it is seen, and what is dug for it. */
interface Standing {

    Mass solid();

    Faces faces();

    Digs dug();
}
