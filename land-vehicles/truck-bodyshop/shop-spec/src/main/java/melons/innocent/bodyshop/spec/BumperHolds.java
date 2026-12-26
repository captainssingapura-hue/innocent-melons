package melons.innocent.bodyshop.spec;

/**
 * What a bumper is held by, said as the right ones, in centimetres; all chosen.
 *
 * @param bracket the bracket behind its middle
 * @param stay    the stay to its corner
 */
public record BumperHolds(Bracket bracket, Stay stay) {

    /**
     * A bracket: a plate on the crossmember's front, a web ahead from that, and a flange against the skin's back over
     * its opening and one under.
     *
     * @param out  how far out its middle is
     * @param wide how wide its flanges are
     * @param foot how wide its plate is
     * @param low  how high its plate's lower edge is
     * @param high and its upper one
     * @param over the flange over the opening: from how high to how high
     * @param deep how far behind the skin its web is where the opening is
     */
    public record Bracket(double out, double wide, double foot, double low, double high, Upright over, Upright under,
                          double deep) {
    }

    /**
     * From how high to how high something is.
     *
     * @param low  its lower end
     * @param high its upper one
     */
    public record Upright(double low, double high) {
    }

    /**
     * A stay: a rod with a plate on each end, the one on the crossmember, the other on the skin's back.
     *
     * @param out   how far out its inner end is
     * @param beyond how far out from that its plate goes on, past the crossmember's end, for the rod to go back there
     * @param up    how high that is
     * @param far   how far round the bumper its outer end is
     * @param high  how high that is
     * @param round how far round the rod is
     * @param plate how wide and half as high as its plates are
     */
    public record Stay(double out, double beyond, double up, double far, double high, double round, double plate) {
    }

    /** The day cab's. */
    BumperHolds() {
        this(new Bracket(40, 6, 9, 80.8, 95.5, new Upright(75.6, 80.2), new Upright(45, 57), 5.5),
                new Stay(62.6, 7, 85, 128, 76, 1, 5));
    }
}
