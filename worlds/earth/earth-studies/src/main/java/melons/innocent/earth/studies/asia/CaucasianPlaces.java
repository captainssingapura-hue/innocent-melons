package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Caucasus is checked by. */
record CaucasianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Krasnodar", Place.Kind.TOWN, new Spot(45.04, 38.98)),
                new Place("Stavropol", Place.Kind.TOWN, new Spot(45.04, 41.97)),
                new Place("Neftekumsk", Place.Kind.TOWN, new Spot(44.75, 44.99)),
                new Place("Tikhoretsk", Place.Kind.TOWN, new Spot(45.85, 40.13)),
                new Place("Grozny", Place.Kind.TOWN, new Spot(43.32, 45.69)),
                new Place("Kislovodsk", Place.Kind.TOWN, new Spot(43.91, 42.72)),
                new Place("Karachayevsk", Place.Kind.TOWN, new Spot(43.77, 41.91)),
                new Place("Gunib", Place.Kind.TOWN, new Spot(42.39, 46.96)),
                new Place("Sochi", Place.Kind.TOWN, new Spot(43.65, 39.85)),
                new Place("Mestia", Place.Kind.TOWN, new Spot(43.04, 42.73)),
                new Place("Shaki", Place.Kind.TOWN, new Spot(41.2, 47.17)),
                new Place("Poti", Place.Kind.TOWN, new Spot(42.15, 41.75)),
                new Place("Kutaisi", Place.Kind.TOWN, new Spot(42.25, 42.68)),
                new Place("Tbilisi", Place.Kind.TOWN, new Spot(41.7, 44.85)),
                new Place("Ganja", Place.Kind.TOWN, new Spot(40.68, 46.36)),
                new Place("Baku", Place.Kind.TOWN, new Spot(40.4, 49.87)),
                new Place("Kurdamir", Place.Kind.TOWN, new Spot(40.34, 48.15)),
                new Place("Vanadzor", Place.Kind.TOWN, new Spot(40.81, 44.49)),
                new Place("Shusha", Place.Kind.TOWN, new Spot(39.76, 46.75)),
                new Place("Lori Berd", Place.Kind.TOWN, new Spot(41, 44.4)),
                new Place("Gyumri", Place.Kind.TOWN, new Spot(40.79, 43.85)),
                new Place("Akhalkalaki", Place.Kind.TOWN, new Spot(41.41, 43.48)),
                new Place("Gavar", Place.Kind.TOWN, new Spot(40.36, 45.13)),
                new Place("Goris", Place.Kind.TOWN, new Spot(39.51, 46.34)),
                new Place("Yerevan", Place.Kind.TOWN, new Spot(40.12, 44.45)));
    }
}
