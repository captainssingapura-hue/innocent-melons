package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a tower is closed in with, bay by bay and storey by storey. Another is another record here, and a case in
 * {@link Skin}.
 */
public sealed interface Envelope extends Scalar {

    /** Glass from floor to floor between thin mullions, a band of metal at each floor. */
    record CurtainWall() implements Envelope {
    }

    /** Bands of precast concrete, and between them a ribbon of glass. */
    /** A curtain wall glazed with coated glass, which mirrors what stands across from it. */
    record Mirrored() implements Envelope {
    }

    record Banded() implements Envelope {
    }

    /** A brick wall with a window in each bay. */
    record Punched() implements Envelope {
    }

    /** Glass behind deep fins of bronze. */
    record Finned() implements Envelope {
    }
}
