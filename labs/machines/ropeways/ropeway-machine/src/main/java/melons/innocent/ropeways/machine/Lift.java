package melons.innocent.ropeways.machine;

import com.example.fxsuite.taxonomy.Leaf;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.ropeways.carriers.Carrier;

/**
 * A lift's sizes: the one machine adjusted to an application. What kind of lift it is and what it carries people in;
 * how far apart its two ropes run, which is how broad its great wheels are; how far its carriers clear the land;
 * how fast it runs on the line and through a station, the same for a grip that never lets go; how many seconds apart
 * its carriers come; and how long a station is, in which a carrier that lets go creeps. In centimetres and seconds.
 *
 * @param kind     what kind of lift, a leaf of the ropeways' tree
 * @param carrier  what it carries people in
 * @param gauge    how far apart its two ropes run
 * @param clear    how far a carrier's lowest point clears the land, at the least
 * @param fast     how fast it runs on the line, a second
 * @param slow     how fast a carrier goes through a station
 * @param every    how many seconds apart its carriers come
 * @param station  how long a station is along the line, the great wheel at its far end
 * @param boards   how high over a station's platform a carrier's floor or seat passes
 * @param raised   how high a station's platform stands over its ground, so no carrier comes near the snow
 */
public record Lift(Leaf<?> kind, Carrier carrier, double gauge, double clear, double fast, double slow, double every,
                   double station, double boards, double raised) implements Scalar {

    public Lift {
        if (!(gauge >= 250) || !(clear >= 100) || !(fast > 0) || !(slow > 0) || slow > fast || !(every > 0)
                || !(station >= gauge) || raised < 0) {
            throw new IllegalArgumentException("a lift's ropes are 250 cm or more apart, its carriers clear the land"
                    + " by a metre or more, and it is no faster in a station than on its line");
        }
    }

    /** The same lift, its carriers kept so far clear of the land: its towers as much taller or shorter. */
    public Lift cleared(final double clearance) {
        return new Lift(kind, carrier, gauge, clearance, fast, slow, every, station, boards, raised);
    }

    /** The same lift, a carrier passing every so many seconds: fewer carriers, the longer. */
    public Lift every(final double seconds) {
        return new Lift(kind, carrier, gauge, clear, fast, slow, seconds, station, boards, raised);
    }

    /** Whether its carriers let go of the rope in a station. */
    public boolean detaches() {
        return slow < fast;
    }

    /** How far below the rope a carrier's lowest part hangs. */
    public double hangs() {
        return -carrier.floor().y() + 70;
    }

    /** How high over a station's ground its rope runs: over its platform, and that over the ground. */
    public double rope() {
        return -carrier.floor().y() + boards + raised;
    }
}
