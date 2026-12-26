package melons.innocent.bodyshop.spec;

/**
 * Where a truck's driver sits, from where their heel and the steering wheel are, as Reed's report on truck drivers for
 * the University of Michigan has it (UMTRI-2005-30, its table 10, for drivers nine in ten of them men): how far behind
 * the heel, and how high over it, the middle driver has their hips and their eyes. In the cab's own frame, in
 * centimetres, said as if they sat on the right; they sit on the left. The wheel is where that report measured it in
 * the reference's forerunner; how far out they sit is chosen, for their feet to be clear of the engine's cover.
 *
 * @param heel   where the heel is that is on the accelerator
 * @param behind how far behind that the middle of the wheel is
 * @param over   and how high over it
 */
public record DriverPlace(Place heel, double behind, double over) {

    /** How thick a cab's floor is with the glue under it, as it is made. */
    private static final double FLOOR = 0.35;

    /** The one in the cab that {@code cell} is of. */
    public DriverPlace(final SafetyCell cell) {
        this(new Place(60, new FrontWall(cell).floor() + FLOOR, 122), 17.2, 79.9);
    }

    /** The middle of the steering wheel. */
    public Place wheel() {
        return heel.plus(new Place(0, over, -behind));
    }

    /** Between the hips, halfway along the seat's tracks and halfway up what it rides. */
    public Place hip() {
        return heel.plus(new Place(0, -20.03 + 0.8545 * over, -(75.63 + 0.6081 * behind - 0.3343 * over)));
    }

    /** Between the eyes. */
    public Place eye() {
        return hip().plus(new Place(0, 66.89, 1.03 - 0.0809 * behind));
    }
}
