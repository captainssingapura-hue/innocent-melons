package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Greenland, Svalbard and Franz Josef Land is checked by. */
record GreenlandicPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Summit", Place.Kind.TOWN, new Spot(72.58, -38.46)),
                new Place("Kangerlussuaq", Place.Kind.TOWN, new Spot(67, -50.9)),
                new Place("Nuuk inland", Place.Kind.TOWN, new Spot(64.4, -50.6)),
                new Place("Pituffik", Place.Kind.TOWN, new Spot(76.53, -68.7)),
                new Place("Peary Land", Place.Kind.TOWN, new Spot(82.6, -33)),
                new Place("Mestersvig", Place.Kind.TOWN, new Spot(72.23, -23.95)),
                new Place("Jameson Land", Place.Kind.TOWN, new Spot(71.1, -23.5)),
                new Place("Tingmiarmiut", Place.Kind.TOWN, new Spot(62.258, -42.958)),
                new Place("Longyearbyen", Place.Kind.TOWN, new Spot(78.2, 15.7)));
    }
}
