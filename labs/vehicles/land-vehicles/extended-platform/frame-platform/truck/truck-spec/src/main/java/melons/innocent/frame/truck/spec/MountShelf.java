package melons.innocent.frame.truck.spec;

/**
 * What one of a truck's engine mounts stands on, said as the right one: a shelf bolted to the rail's web inside, over
 * its lower flange, for a rail's flanges are never drilled. In centimetres.
 *
 * @param name  what it is called
 * @param along where its middle is along the frame, ahead of the front axle; behind it less than nought
 * @param up    how high its top is over the ground
 * @param out   how far out the middle of the mount on it is
 * @param in    how far in from there it reaches
 * @param wide  how wide it is along the frame
 * @param low   how far under its top its plate on the web reaches
 */
public record MountShelf(String name, double along, double up, double out, double in, double wide, double low) {
}
