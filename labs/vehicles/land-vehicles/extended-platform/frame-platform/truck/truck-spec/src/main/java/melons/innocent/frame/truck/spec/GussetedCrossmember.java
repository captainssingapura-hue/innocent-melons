package melons.innocent.frame.truck.spec;

import com.example.fxsuite.taxonomy.Leaf;

/**
 * A truck's crossmember: two open channels back to back, run straight across and stopping short of the rails, and
 * joined to each by a plate over it and one under it, all bolted. In centimetres.
 *
 * @param name    what it is called
 * @param kind    what kind of part it is
 * @param along   where its middle is along the frame, ahead of the front axle; behind it less than nought
 * @param up      where its middle is over the rails' own middle height
 * @param wide    how wide both channels are together, along the frame
 * @param high    how high it is
 * @param gussets the plates it is joined by
 */
public record GussetedCrossmember(String name, Leaf<?> kind, double along, double up, double wide, double high,
                                  GussetSize gussets) {

    public GussetedCrossmember {
        if (wide <= 0 || high <= 0 || gussets.tip() > wide + 1) {
            throw new IllegalArgumentException(name + ": some width, and its plates no wider over it than it is");
        }
    }
}
