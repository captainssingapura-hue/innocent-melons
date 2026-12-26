package melons.innocent.ropeways.carriers;

/**
 * A chair's sizes: how many sit on it side by side, how broad a seat each has, and how far below the rope it hangs.
 * In centimetres.
 *
 * @param seats how many seats
 * @param seat  how broad each is
 * @param drop  how far below the rope the chair's pivot is
 */
public record ChairSpec(int seats, double seat, double drop) {

    public ChairSpec {
        if (seats < 1 || seats > 8 || !(seat >= 40) || !(drop >= 150)) {
            throw new IllegalArgumentException("a chair seats one to eight, each 40 cm or more, 150 cm or more below"
                    + " its rope: " + seats + ", " + seat + ", " + drop);
        }
    }

    /** A chair for four, each seat 50 cm, hung 250 cm below the rope: usual figures, not any maker's. */
    public ChairSpec() {
        this(4, 50, 250);
    }

    /** One for so many, the rest as usual. */
    public ChairSpec(final int seats) {
        this(seats, 50, 250);
    }

    /** How broad the whole chair is. */
    public double wide() {
        return seats * seat;
    }
}
