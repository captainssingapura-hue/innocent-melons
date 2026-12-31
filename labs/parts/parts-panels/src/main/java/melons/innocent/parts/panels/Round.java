package melons.innocent.parts.panels;

import java.util.List;
import java.util.stream.IntStream;

/**
 * As good as a circle, of flat sides.
 *
 * @param across how far it is across
 * @param sides  how many it has
 */
record Round(double across, int sides) {

    List<double[]> corners() {
        return IntStream.range(0, sides).mapToObj(side -> 2 * Math.PI * (side + 0.5) / sides).map(turn -> new double[] {
            across / 2 * Math.cos(turn), across / 2 * Math.sin(turn)}).toList();
    }
}
