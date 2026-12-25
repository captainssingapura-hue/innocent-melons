package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How a class of road rises and falls, in percent.
 *
 * @param steepest how steeply it rises or falls along, at most
 * @param camber   how its carriageway falls across on a straight, away from its line; nothing, where it is laid
 *                 flat across, as a ski run is
 * @param footway  how its footways fall, toward the carriageway
 * @param banking  how far its carriageway is turned into a bend, at most
 * @param drained  how steeply it falls some way or other wherever it is, at least, so water runs off it
 */
public record Falls(double steepest, double camber, double footway, double banking, double drained)
        implements Scalar {

    public Falls {
        if (!(steepest > 0) || !(camber >= 0) || !(footway >= 0) || !(banking >= camber) || !(drained >= 0)
                || camber < drained) {
            throw new IllegalArgumentException("a road's falls, banked no less than its camber, its camber drained: "
                    + steepest + ", " + camber + ", " + footway + ", " + banking + ", " + drained);
        }
    }
}
