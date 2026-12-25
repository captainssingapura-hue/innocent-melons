package melons.innocent.extended.cooling;

/**
 * How big a cooler for an engine's air is, in centimetres.
 *
 * @param half  how far out its core reaches
 * @param high  how high that is
 * @param deep  and how deep
 * @param tubes how many tubes are in it, one over another
 * @param tube  how thick each is
 * @param wide  how wide a tank is at its top and at its bottom
 * @param mouth how wide it is where its neck is, wide enough for that to be beside whatever is behind
 * @param front how deep it is
 * @param wall  how thick its wall is
 * @param neck  its neck
 * @param lugs  how far over and under its middle the lugs are that it is bolted on by, and how far out they are
 * @param stood how far those stand out behind its tanks
 */
public record ChargeSize(double half, double high, double deep, int tubes, double tube, double wide, double mouth,
                         double front, double wall, Neck neck, Lugs lugs, double stood) {

    /**
     * Where the air's pipe goes on.
     *
     * @param out   how far out its middle is
     * @param up    how far over the middle of the core
     * @param round how far round it is outside
     * @param reach how far it reaches behind the tank
     */
    public record Neck(double out, double up, double round, double reach) {
    }

    /**
     * What it is bolted on by.
     *
     * @param out   how far out they are
     * @param up    how far over the middle the upper ones are, and under it the lower ones
     * @param round how far round they are
     */
    public record Lugs(double out, double up, double round) {
    }
}
