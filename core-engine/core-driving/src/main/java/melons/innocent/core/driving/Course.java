package melons.innocent.core.driving;

/**
 * A road as it states itself under a machine: from how far along its middle a machine is, where that is, how high,
 * which way it heads, how it bends, climbs and falls across, how wide it is paved, and the line a rider keeps to.
 * Nothing is probed and nothing is asked of the land under it. In metres, in the world's frame, height counted up.
 */
public interface Course {

    /** How long its middle is, from where it begins to where it ends, measured on the map. */
    double length();

    /** It, so far along its middle: no less than nought and no more than its length. */
    Lie at(double along);
}
