package melons.innocent.extended.driveline;

/**
 * How big a universal joint is, and the flange before it. In centimetres.
 *
 * @param reach how far its middle is from the flange
 * @param apart how far apart its yokes' ears are
 * @param ear   how thick those are
 * @param tip   how far round their tips are
 * @param pin   how far round its spider's pins are
 * @param wide  how wide the yokes are
 * @param yoke  how far from the joint's middle they reach
 * @param plate how far round the flange is
 */
public record JointSize(double reach, double apart, double ear, double tip, double pin, double wide, double yoke,
                        double plate) {

    /** A light pickup's, every size chosen. */
    public JointSize() {
        this(6, 4.6, 1.2, 1.7, 0.9, 5, 4.8, 4.8);
    }
}
