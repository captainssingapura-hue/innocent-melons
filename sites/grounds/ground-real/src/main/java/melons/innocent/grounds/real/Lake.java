package melons.innocent.grounds.real;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.Tarn;
import melons.innocent.grounds.core.Bowl;
import melons.innocent.grounds.core.Dug;

/**
 * A lake of a real place, as far as it is known: where its middle is by its latitude and longitude, how large it is,
 * how high its water stands and how deep it goes. What is measured of a place from above is the top of its water; the
 * bed under that is what this says. In metres, and degrees.
 *
 * @param name    what it is called
 * @param north   its middle's latitude
 * @param east    and longitude
 * @param length  how long it is
 * @param width   how wide it is across that
 * @param way     which way its length lies, in degrees from north
 * @param surface how high its water stands over the sea
 * @param deepest how deep it is at its deepest
 */
public record Lake(String name, double north, double east, double length, double width, double way, double surface,
                   double deepest) {

    private static final double CENTIMETRES = 100;

    /** As the leaves of a land say it. */
    Lake(final Tarn said) {
        this(said.name(), said.middle().north(), said.middle().east(), said.length(), said.width(), said.way(), said
                .surface(), said.deepest());
    }

    /** It as the leaves of a land say it. */
    Tarn said() {
        return new Tarn(name, new Location(north, east), length, width, way, surface, deepest);
    }

    /** Its bed as it is dug in the land of {@code place}, whose height of nothing is {@code over} m over the sea. */
    public Dug bed(final Place place, final double over) {
        return new Bowl((east - place.east()) * place.eastward() * CENTIMETRES, (north - place.north()) * place
                .northward() * CENTIMETRES, length * CENTIMETRES, width * CENTIMETRES, way, (surface - over)
                * CENTIMETRES, deepest * CENTIMETRES).dug();
    }
}
