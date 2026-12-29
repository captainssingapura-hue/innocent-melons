package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/** Where on the Earth a place is: how many degrees north and east, south and west being less than nothing. */
public record Location(double north, double east) implements Scalar {

    public Location {
        if (!(Math.abs(north) <= 90 && Math.abs(east) <= 180)) {
            throw new IllegalArgumentException("no place on the Earth is " + north + " north and " + east + " east");
        }
    }
}
