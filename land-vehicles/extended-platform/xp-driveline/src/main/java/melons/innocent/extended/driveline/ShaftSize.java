package melons.innocent.extended.driveline;

/**
 * How big a propeller shaft is, in centimetres; along it, from the middle of the joint it slides behind.
 *
 * @param joint   its joints, all alike
 * @param tube    its tube
 * @param sleeve  how far the sleeve it slides in reaches
 * @param splines how far round what slides in that is
 * @param from    where its tube begins, standing
 */
public record ShaftSize(JointSize joint, Tubing tube, double sleeve, double splines, double from) {

    /** One with a light pickup's joints, every size chosen, and a tube {@code round} far round. */
    public ShaftSize(final double round) {
        this(new JointSize(), new Tubing(round, 0.21), 15, 1.9, 18);
    }
}
