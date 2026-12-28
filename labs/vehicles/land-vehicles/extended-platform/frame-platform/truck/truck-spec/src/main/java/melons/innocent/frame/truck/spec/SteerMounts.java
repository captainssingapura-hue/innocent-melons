package melons.innocent.frame.truck.spec;



/**
 * What a truck's rail carries its front axle by, each side: the hanger its spring's front eye is bolted in, the one its
 * shackle swings from behind, and what its damper's top is on; and on the left what steers it.
 *
 * @param front  what the front eye is bolted in
 * @param back   what the shackle swings from
 * @param damper what the damper's top is on
 * @param gear   where the steering gear is along the left rail, ahead of the front axle
 * @param gearUp how high it is over the ground
 */
public record SteerMounts(EyeHanger front, EyeHanger back, StudBracket damper, double gear, double gearUp) {

    /** The steering gear. */
    public static final String GEAR = "steering gear";
    /** How far out the middles of the springs are: 33 inches from the one to the other. */
    private static final double OUT = 41.9;

    /**
     * The long sleeper tractor's: its springs as far apart and as long ahead of the axle and behind it as is listed for
     * one; the rest chosen, so that the spring lies a little bent under its load.
     */
    public SteerMounts() {
        this(new EyeHanger("front spring hanger", 66.1, OUT, 47.85, 10.7, 4.2, 1.3, 20, 53, 0),
                new EyeHanger("front shackle hanger", -78, OUT, 59.9, 12.8, 4, 1.3, 18, 0, 22),
                new StudBracket("front damper bracket", -24, 52, 88, 5.4, 0.95), 41, 80);
    }
}
