package melons.innocent.terrain;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.math.fingerprint.Fingerprint;

/**
 * Takes a ground's fingerprint: how high it is at places evenly apart over all of it. Two machines whose ground is the
 * same at every one, to the last digit, have the same; so whatever either lays on it comes out the same on both.
 *
 * @param ground it
 * @param apart  how far apart the places are, at most, in centimetres
 */
public record GroundPrint(Ground ground, double apart) implements Scalar {

    /**
     * Which way of working ground out this is: one more, whenever the same ground comes out other than it did.
     */
    public static final int VERSION = 1;

    public GroundPrint {
        if (!(apart > 0)) {
            throw new IllegalArgumentException("places some way apart: " + apart);
        }
    }

    public Fingerprint fingerprint() {
        final Extent extent = ground.extent();
        final int across = (int) Math.ceil(extent.across() / apart);
        final int along = (int) Math.ceil(extent.along() / apart);
        Fingerprint print = new Fingerprint().with(across).with(along);
        for (int j = 0; j <= along; j++) {
            for (int i = 0; i <= across; i++) {
                print = print.with(ground.height(extent.x0() + extent.across() * i / across,
                        extent.z0() + extent.along() * j / along));
            }
        }
        return print;
    }
}
