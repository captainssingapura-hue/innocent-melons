package melons.innocent.ropeways.station;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A station's sizes, which are all that is said of it, in centimetres. Its own frame: the great wheel's hub on the
 * station's ground at the origin, the line leaving ahead, across to the right of that.
 *
 * @param gauge    how far apart the rope's two sides are: the great wheel is as much across
 * @param reach    how far ahead of the wheel the hall goes on, its carriers going slowly all that way
 * @param rope     how high over the station's ground the rope runs
 * @param platform how high over the station's ground the platform stands
 * @param swept    how far to either side of the rope a carrier reaches as it passes
 * @param walk     how wide the way is beside the carriers, each side
 * @param under    how far under the station's ground its plinth goes down, to stand on whatever ground is lower
 * @param drives   whether it holds the drive, or only sends the rope back
 */
public record Hall(double gauge, double reach, double rope, double platform, double swept, double walk, double under,
                   boolean drives) implements Scalar {

    public Hall {
        if (!(gauge >= 250) || !(reach >= gauge) || !(rope > platform) || platform < 0 || !(swept > 0)
                || !(swept * 2 < gauge) || !(walk >= 150) || under < 0) {
            throw new IllegalArgumentException("a hall is as long as its wheel is wide and more, its rope over its"
                    + " platform, its carriers pass each other, and there is room to walk beside them");
        }
    }

    /** How far to either side of its middle it goes. */
    public double half() {
        return gauge / 2 + swept + 20 + walk;
    }

    /** How far behind the wheel's hub it goes. */
    public double back() {
        return gauge / 2 + swept + 20 + walk;
    }

    /** How high over the station's ground its roof's underside is. */
    public double eaves() {
        return rope + 280;
    }

    /** With a plinth so far down. */
    public Hall under(final double down) {
        return new Hall(gauge, reach, rope, platform, swept, walk, down, drives);
    }
}
