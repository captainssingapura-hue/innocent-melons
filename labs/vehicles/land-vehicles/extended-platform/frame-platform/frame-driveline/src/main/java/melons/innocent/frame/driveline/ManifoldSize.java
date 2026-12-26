package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;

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
 * @param back  its flange behind
 */
record ManifoldSize(double plate, double past, double high, double clear, double out, double pipe, double wall,
                    double bent, Back back) {

    /**
     * The flange behind the engine that the pipe down from it is bolted to.
     *
     * @param out   how far out its middle is
     * @param up    how high over the bottom of the rails' straight middle
     * @param along how far ahead of the front axle; behind it less than nought
     * @param way   the way the pipe down leaves it
     * @param round how far round it is
     */
    record Back(double out, double up, double along, Vec3 way, double round) {
    }
}
