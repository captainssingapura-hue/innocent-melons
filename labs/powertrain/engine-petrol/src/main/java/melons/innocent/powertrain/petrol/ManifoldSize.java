package melons.innocent.powertrain.petrol;



/**
 * How big an exhaust manifold is, in centimetres.
 *
 * @param plate how thick its flange on the head is
 * @param past  how far that goes past the ports along the head
 * @param high  how high it is
 * @param clear how far from the middle of a spark plug beside the ports it is cut away
 * @param out   how far out of the ports the middle of the pipe they run into is
 * @param pipe  how far round that pipe is
 * @param wall  how thick any wall of it is
 * @param bent  how round that pipe is bent
 * @param end   how far round its flange behind is
 */
public record ManifoldSize(double plate, double past, double high, double clear, double out, double pipe, double wall,
                    double bent, double end) {
}
