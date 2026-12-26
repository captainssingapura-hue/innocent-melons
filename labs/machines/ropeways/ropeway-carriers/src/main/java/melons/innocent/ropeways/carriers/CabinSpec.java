package melons.innocent.ropeways.carriers;

/**
 * A cabin's sizes: how many it is for, how long it is along the rope, how broad and how high inside, and how far
 * below the rope its roof hangs. In centimetres.
 *
 * @param places how many it carries
 * @param along  how long it is
 * @param across how broad
 * @param high   how high, floor to roof
 * @param drop   how far below the rope its pivot is, over its roof
 */
public record CabinSpec(int places, double along, double across, double high, double drop) {

    public CabinSpec {
        if (places < 2 || !(along >= 120) || !(across >= 120) || !(high >= 180) || !(drop >= 80)) {
            throw new IllegalArgumentException("a cabin is for two or more, 120 cm or more each way, 180 or more high,"
                    + " 80 or more below its rope: " + places + ", " + along + ", " + across + ", " + high + ", "
                    + drop);
        }
    }

    /** A cabin for eight, 200 cm long, 190 broad and 210 high, hung 150 cm below the rope: usual, no maker's. */
    public CabinSpec() {
        this(8, 200, 190, 210, 150);
    }
}
