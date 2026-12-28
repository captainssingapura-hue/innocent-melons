package melons.innocent.core.vehicles;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * One of the boxes a vehicle is run into as, square to it, in metres from its own nought: right across, up, and ahead
 * along.
 *
 * @param sort  what sort of part of it it stands for
 * @param name  what it is called, as no other of the vehicle's is
 * @param least its corner furthest left, lowest and furthest back
 * @param most  the one opposite
 */
public record Block(Sort sort, String name, Spot least, Spot most) {

    /** How many centimetres to a metre, which is what a scene is in. */
    private static final double CM = 100;

    /** What a box stands for. */
    public enum Sort { BODY, CABIN, UNDER, LOAD, RIDER, WING }

    public Block {
        if (!(most.across() > least.across() && most.up() > least.up() && most.along() > least.along())) {
            throw new IllegalArgumentException(name + " has some size each way: " + least + " to " + most);
        }
    }

    /** One down the middle, so {@code wide}, from {@code low} up to {@code high} and {@code back} to {@code front}. */
    public Block(final Sort sort, final String name, final double wide, final double low, final double high,
                 final double back, final double front) {
        this(sort, name, new Spot(-wide / 2, low, back), new Spot(wide / 2, high, front));
    }

    /** It as a scene has it, in centimetres. */
    public Bounds bounds() {
        return new Bounds(least.times(CM), most.times(CM));
    }
}
