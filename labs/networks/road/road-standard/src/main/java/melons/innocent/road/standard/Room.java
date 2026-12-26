package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * The room a class of road takes, in centimetres.
 *
 * @param headroom how much is kept clear over it
 * @param corner   how far round a corner the longest vehicle allowed on it turns
 * @param landing  how long it runs on as a junction has it, before the junction's mouth
 * @param nose     how far apart its edge and that of a road leaving it or joining it are where the ground between
 *                 them begins
 */
public record Room(double headroom, double corner, double landing, double nose) implements Scalar {

    public Room {
        if (!(headroom > 0) || !(corner > 0) || !(landing >= 0) || !(nose >= 0)) {
            throw new IllegalArgumentException("a road takes some room: " + headroom + ", " + corner + ", " + landing
                    + ", " + nose);
        }
    }
}
