package melons.innocent.powertrain.alone;

/**
 * An engine's exhaust and its way in, as what is heard of them depends on: how long and how wide. In centimetres, and
 * the silencer's room in cubic metres.
 *
 * @param port   a cylinder's port and its way into its bank's manifold
 * @param right  the right bank's branch, from its manifold to where the banks meet
 * @param left   the left bank's
 * @param tail   from there out to the open air
 * @param room   how much room its silencer has
 * @param across how wide the pipe after the silencer is
 * @param after  how long that is
 * @param intake how long its way in is
 */
public record Pipes(double port, double right, double left, double tail, double room, double across, double after,
                    double intake) {

    public Pipes {
        if (!(port > 0 && right > 0 && left > 0 && tail > after && room > 0 && across > 0 && after > 0
                && intake > 0)) {
            throw new IllegalArgumentException("pipes of some length, the silencer's on the way out: " + tail + ", "
                    + after);
        }
    }

    /** How wide the pipe after the silencer is inside, its area in square metres. */
    public double neck() {
        return Math.PI * across * across / 4 / 10_000;
    }
}
