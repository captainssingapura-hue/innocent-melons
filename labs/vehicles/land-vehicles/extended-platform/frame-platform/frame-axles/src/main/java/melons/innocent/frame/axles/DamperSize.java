package melons.innocent.frame.axles;

/**
 * How big a damper with an eye at each end is, in centimetres.
 *
 * @param body how far round its body is; its sleeve is a little more
 * @param rod  how far round its rod is
 * @param eye  how far round its eyes are
 * @param wide how wide they are, across
 * @param bolt how far round the bolts through them are
 * @param shut how long it is from eye to eye, pushed in as far as it goes
 */
public record DamperSize(double body, double rod, double eye, double wide, double bolt, double shut) {

    /** The light pickup's, chosen. */
    public DamperSize() {
        this(2.4, 0.9, 1.9, 4.2, 0.7, 32);
    }
}
