package melons.innocent.singapore.map;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What of the map is shown.
 *
 * @param real   the real roads' lines
 * @param slips  the slip roads
 * @param near   each road in the colour of how near it lies to the real one, and not all alike
 * @param wrong  where a road does not keep to its standard
 * @param meets  where one road leaves another or joins it
 */
record Shown(boolean real, boolean slips, boolean near, boolean wrong, boolean meets) implements Scalar {
}
