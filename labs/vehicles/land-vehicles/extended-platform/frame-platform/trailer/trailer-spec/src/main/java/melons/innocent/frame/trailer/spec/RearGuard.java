package melons.innocent.frame.trailer.spec;

/**
 * The guard behind a trailer that keeps a car from running in under it: a post down from the end of each beam, and a
 * bar across under both, a channel open to the rear, that can be stepped on. In centimetres.
 *
 * @param out   how far out the posts' middles are
 * @param wide  how wide each is
 * @param front how far back its front is
 * @param back  where all of it ends
 * @param from  how high it begins, against the bolster over it
 * @param bar   where the bar's front is
 * @param half  how far out the bar reaches
 * @param low   how high its underside is
 * @param high  how high its top is
 */
public record RearGuard(double out, double wide, double front, double back, double from, double bar, double half,
                        double low, double high) {

    public RearGuard {
        if (back >= front || back >= bar || low >= high || high >= from || out + wide / 2 >= half) {
            throw new IllegalArgumentException("a bar hung from its posts, and wider than they are apart");
        }
    }
}
