package melons.innocent.frame.pickup.spec;

/**
 * An arm out from a rail's outer side that what the frame carries stands on, a rubber on the end of it. In centimetres,
 * on the right.
 *
 * @param name  what it is called, on the rail too
 * @param along where its middle is along the frame, ahead of the front axle
 * @param out   how far out the middle of its bolt is
 * @param up    how high its top is over the ground
 * @param wide  how wide it is along the frame
 * @param deep  how deep it is where it meets the rail
 * @param bolt  how big the bolt's hole is
 */
public record BodyMount(String name, double along, double out, double up, double wide, double deep, double bolt) {
}
