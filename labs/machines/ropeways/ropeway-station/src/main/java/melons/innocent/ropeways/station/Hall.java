package melons.innocent.ropeways.station;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A station's sizes, which are all that is said of it, in centimetres. Its floor is level with the ground outside:
 * nobody climbs to it. Its own frame is a building's: the middle of its plan on its foot, its line leaving ahead.
 *
 * @param gauge  how far apart the rope's two sides are: the great wheel is as much across
 * @param reach  how far ahead of the wheel's hub the hall goes on, its carriers going slowly all that way
 * @param rope   how high over its floor the rope runs
 * @param swept  how far to either side of the rope a carrier reaches as it passes
 * @param walk   how wide the platform is beside the bay, each side and behind
 * @param deep   how deep under the floor the bay is, in which the carriers go
 * @param under  how far under its foot its sides go down, to stand on whatever ground is lower
 * @param drives whether it holds the drive, or only sends the rope back
 */
public record Hall(double gauge, double reach, double rope, double swept, double walk, double deep, double under,
                   boolean drives) implements Scalar {

    public Hall {
        if (!(gauge >= 250) || !(reach >= gauge) || !(rope > 150) || !(swept > 0) || !(swept * 2 < gauge)
                || !(walk >= 150) || !(deep >= 30) || under < 0) {
            throw new IllegalArgumentException("a hall is as long as its wheel is wide and more, its carriers pass"
                    + " each other, its bay is some way deep and there is room to walk beside it");
        }
    }

    /** How far to either side of its middle its bay goes: the rope, a carrier's reach and a hand more. */
    public double bay() {
        return gauge / 2 + swept + 20;
    }

    /** How far to either side of its middle it goes. */
    public double half() {
        return bay() + walk;
    }

    /**
     * How far behind the wheel's hub the middle of the bay's round end is: the bay's sides run straight on past the
     * hub so far before they turn, since a carrier's corners swing wider than its middle as it goes round.
     */
    public double turn() {
        return swept + 25;
    }

    /** How long it is, from behind the bay's round end to its open front. */
    public double length() {
        return reach + turn() + bay() + walk;
    }

    /** How far ahead of its plan's middle the wheel's hub is: less than nothing, the hub being toward its back. */
    public double hub() {
        return length() / 2 - reach;
    }

    /** How high over its floor its roof's underside is. */
    public double eaves() {
        return rope + 280;
    }

    /** With its sides so far down under its foot. */
    public Hall under(final double down) {
        return new Hall(gauge, reach, rope, swept, walk, deep, down, drives);
    }
}
