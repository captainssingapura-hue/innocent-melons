package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * Something studied of the Earth, said by latitude and longitude, so that it lies on the globe beside every other.
 *
 * @param name    what it is called
 * @param said    what it is and how sure, in a sentence or two
 * @param middle  the spot to look at to see it
 * @param wide    how many kilometres across it is
 * @param borders the lines between its regions, and round them
 * @param regions its regions
 * @param places  the places it is checked by
 * @param read    what it was taken from
 */
public record Study(String name, String said, Spot middle, int wide, List<Border> borders, List<Region> regions,
                    List<Place> places, List<String> read) {

    public Study {
        borders = List.copyOf(borders);
        regions = List.copyOf(regions);
        places = List.copyOf(places);
        read = List.copyOf(read);
    }
}
