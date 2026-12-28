package melons.innocent.frame.truck.spec;

/**
 * What the top of a truck's air spring is bolted to, said as the right one: a plate flat under the rail, bent up
 * beside its web and bolted there, for a rail's flanges are never drilled. In centimetres.
 *
 * @param name  what it is called
 * @param along where the spring's middle is along the frame, ahead of the front axle
 * @param out   how far out that is
 * @param wide  how wide the plate is along the frame
 * @param in    how far in from the spring's middle it reaches
 * @param tall  how far up beside the web
 */
public record AirShelf(String name, double along, double out, double wide, double in, double tall) {
}
