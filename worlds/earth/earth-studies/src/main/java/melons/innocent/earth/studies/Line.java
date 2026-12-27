package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Spots written one after another, each as its degrees north and then its degrees east.
 *
 * @param northEast them
 */
public record Line(double... northEast) {

    public Line {
        if (northEast.length % 2 != 0) {
            throw new IllegalArgumentException("a spot is so far north and so far east: one number is alone");
        }
    }

    /** The spots. */
    public List<Spot> spots() {
        return IntStream.range(0, northEast.length / 2).mapToObj(spot -> new Spot(northEast[2 * spot],
                northEast[2 * spot + 1])).toList();
    }
}
