package melons.innocent.plants.tree;

/**
 * How a tree whose boughs leave its trunk in rings grows them, as a pine's do, a ring to a year when it was young: so
 * many rings up the trunk, so many boughs to a ring, each bough running out nearly level with its side boughs spread
 * flat to either hand, so its foliage lies in pads one over another with the trunk seen between. Beside the figures
 * every kind of tree has ({@link Habit}), whose trunk is here clear of boughs so far up and whose step is how far
 * apart the rings are. Lengths are in centimetres and angles in degrees.
 *
 * @param count  how many rings there are
 * @param many   how many boughs a whole ring has
 * @param lost   what share of the boughs have died and gone, so that an old tree is not even all round
 * @param wide   how long the longest boughs are, which leave the trunk a third of the way up the crown
 * @param top    how long the topmost ring's boughs are, of the longest: near one for a tree grown flat-topped with
 *               age, near nothing for a young one that comes to a point
 * @param lowest how far over level the lowest boughs leave the trunk; under nothing, they hang
 * @param upper  how far over level the topmost do
 */
public record Whorls(int count, int many, double lost, double wide, double top, double lowest, double upper) {

    public Whorls {
        if (!(count >= 1 && many >= 1 && lost >= 0 && lost < 1 && wide > 0 && top > 0 && top <= 1
                && lowest > -60 && upper >= lowest && upper < 80)) {
            throw new IllegalArgumentException("no rings of boughs grow so: " + this);
        }
    }

    /** How far out the boughs of a ring so far up the crown run, from nothing at the lowest to one at the topmost. */
    public double reach(final double up) {
        final double third = 1.0 / 3;
        return wide * (up < third ? 0.72 + 0.28 * up / third
                : 1 - (1 - top) * Math.pow((up - third) / (1 - third), 1.6));
    }

    /** How far over level the boughs of a ring so far up the crown leave the trunk, in degrees. */
    public double rises(final double up) {
        return lowest + (upper - lowest) * up * up;
    }
}
