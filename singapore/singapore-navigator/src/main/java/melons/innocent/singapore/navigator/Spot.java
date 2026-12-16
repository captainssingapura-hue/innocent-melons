package melons.innocent.singapore.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where on the roads something is. In centimetres.
 *
 * @param road  which road, or which is nearest
 * @param along how far along it
 * @param lane  in which of its lanes, the first being the rightmost; none, on no lane
 * @param lanes how many it has there
 * @param off   how far off the road it is: nothing, on it
 * @param lies  how the road lies there
 * @param up    how high its surface is there
 */
record Spot(String road, double along, int lane, int lanes, double off, Length.Lies lies, double up)
        implements Scalar {
}
