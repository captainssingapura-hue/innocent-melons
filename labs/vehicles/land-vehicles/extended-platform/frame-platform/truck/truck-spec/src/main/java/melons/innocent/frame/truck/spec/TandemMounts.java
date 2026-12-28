package melons.innocent.frame.truck.spec;



/**
 * What a truck's rail carries one of its rear axles by: each side the hanger its spring's leaf is hinged in ahead of
 * it, the plate its air spring pushes up on behind and what its damper's top is on; and on the left what keeps it from
 * going aside.
 *
 * @param called which axle's it is, put before each name
 * @param axle   where that is along the frame, ahead of the front one
 * @param hanger what the leaf is hinged in
 * @param shelf  what the air spring pushes on
 * @param damper what the damper's top is on
 * @param rod    what the rod across is hinged in
 */
public record TandemMounts(String called, double axle, EyeHanger hanger, AirShelf shelf, StudBracket damper,
                         RodMount rod) {

    /** How far out the middles of the leaves are: under the middle of the rail's flange. */
    private static final double OUT = 38.5;

    /**
     * An air sprung axle's at {@code axle}: the leaf's eye as far ahead as is listed for one, the air spring as far
     * behind as its maker's drawing has it; the rest chosen.
     */
    public TandemMounts(final String called, final double axle) {
        this(called, axle, new EyeHanger(called + "spring hanger", axle + 47, OUT, 57.7, 9, 4.4, 1.45, 18, 0, 22),
                new AirShelf(called + "air spring shelf", axle - 38.1, OUT, 18, 6, 18),
                new StudBracket(called + "damper bracket", axle + 22, 50.5, 88, 5.4, 0.95),
                new RodMount(called + "rod bracket", axle - 3, 36.2, 81.7, 5.2, 3.2, 1.2));
    }
}
