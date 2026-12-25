package melons.innocent.grounds.real;

/**
 * A place's heights as the elevation data has them, said in the place's own metres: how high the Earth is, over the
 * sea, so far east and north of the place's middle. As measured and no more: where trees stand it is their tops.
 *
 * @param place the place
 */
public record Surveyed(Place place) {

    /** Whether the cache has the data for the place's middle. */
    public boolean had() {
        return new Elevation().has((int) Math.floor(place.north()), (int) Math.floor(place.east()));
    }

    /** The heights, to be asked many times: so far east, then so far north, of the place's middle. */
    public java.util.function.DoubleBinaryOperator heights() {
        final Elevation elevation = new Elevation();
        return (east, north) -> elevation.metres(place.north(north), place.east(east));
    }
}
