package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Pacific side and the dry basins is checked by. */
record PacificAndBasinPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Astoria", Place.Kind.TOWN, new Spot(46.18, -123.8)),
                new Place("Newport", Place.Kind.TOWN, new Spot(44.63, -124)),
                new Place("Portland", Place.Kind.TOWN, new Spot(45.45, -122.75)),
                new Place("Seattle", Place.Kind.TOWN, new Spot(47.55, -122.3)),
                new Place("Eugene", Place.Kind.TOWN, new Spot(44.08, -123.08)),
                new Place("Stehekin", Place.Kind.TOWN, new Spot(48.31, -120.66)),
                new Place("Crater Lake", Place.Kind.TOWN, new Spot(42.9, -122.13)),
                new Place("Weaverville", Place.Kind.TOWN, new Spot(40.75, -122.94)),
                new Place("Santa Rosa", Place.Kind.TOWN, new Spot(38.44, -122.71)),
                new Place("San Jose", Place.Kind.TOWN, new Spot(37.33, -121.88)),
                new Place("Salinas", Place.Kind.TOWN, new Spot(36.67, -121.65)),
                new Place("Sacramento", Place.Kind.TOWN, new Spot(38.55, -121.4)),
                new Place("Fresno", Place.Kind.TOWN, new Spot(36.74, -119.8)),
                new Place("Bakersfield", Place.Kind.TOWN, new Spot(35.35, -119.05)),
                new Place("Yosemite", Place.Kind.TOWN, new Spot(37.74, -119.58)),
                new Place("Truckee", Place.Kind.TOWN, new Spot(39.33, -120.2)),
                new Place("Los Angeles", Place.Kind.TOWN, new Spot(34.05, -118.25)),
                new Place("San Diego", Place.Kind.TOWN, new Spot(32.8, -117.1)),
                new Place("Spokane plain", Place.Kind.TOWN, new Spot(47.5, -118.3)),
                new Place("Yakima rim", Place.Kind.TOWN, new Spot(46.4, -120.2)),
                new Place("Moses Lake", Place.Kind.TOWN, new Spot(47.13, -119.28)),
                new Place("Baker City", Place.Kind.TOWN, new Spot(44.78, -117.83)),
                new Place("John Day", Place.Kind.TOWN, new Spot(44.42, -118.95)),
                new Place("Boise", Place.Kind.TOWN, new Spot(43.55, -116.3)),
                new Place("Burns", Place.Kind.TOWN, new Spot(43.59, -119.05)),
                new Place("Idaho Falls", Place.Kind.TOWN, new Spot(43.49, -112.04)),
                new Place("Bend rim", Place.Kind.TOWN, new Spot(43.9, -121.2)),
                new Place("Elko", Place.Kind.TOWN, new Spot(40.83, -115.76)),
                new Place("Ely", Place.Kind.TOWN, new Spot(39.25, -114.89)),
                new Place("Salt Lake City", Place.Kind.TOWN, new Spot(40.75, -111.98)),
                new Place("Reno", Place.Kind.TOWN, new Spot(39.53, -119.75)),
                new Place("Phoenix", Place.Kind.TOWN, new Spot(33.45, -112.07)),
                new Place("Las Vegas", Place.Kind.TOWN, new Spot(36.17, -115.14)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Yuma", Place.Kind.TOWN, new Spot(32.7, -114.5)),
                new Place("Tucson", Place.Kind.TOWN, new Spot(32.22, -110.95)),
                new Place("El Paso rim", Place.Kind.TOWN, new Spot(32, -106.5)),
                new Place("Las Cruces", Place.Kind.TOWN, new Spot(32.32, -106.77)),
                new Place("Alamogordo", Place.Kind.TOWN, new Spot(32.9, -105.95)),
                new Place("Silver City", Place.Kind.TOWN, new Spot(32.77, -108.28)),
                new Place("Yosemite valley", Place.Kind.OTHER_PILLARS, new Spot(37.74, -119.6)),
                new Place("Chiricahua", Place.Kind.OTHER_PILLARS, new Spot(32.01, -109.35)));
    }
}
