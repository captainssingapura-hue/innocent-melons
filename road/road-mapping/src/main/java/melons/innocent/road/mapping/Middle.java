package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.tracing.Trace;

/**
 * The middle of a map, and how a place round it is told from it in centimetres: the country so far round it taken to
 * be flat.
 *
 * @param north  how far north it is, in degrees
 * @param east   how far east
 * @param degree how many centimetres a degree north is there
 */
public record Middle(double north, double east, double degree) implements Scalar {

    /** How many centimetres a degree east is at the equator. */
    private static final double EQUATOR = 11_132_000;

    /** A place so many degrees north and east. */
    public Trace.Place place(final double degreesNorth, final double degreesEast) {
        return new Trace.Place((degreesEast - east) * EQUATOR * Math.cos(Math.toRadians(north)),
                (degreesNorth - north) * degree);
    }
}
