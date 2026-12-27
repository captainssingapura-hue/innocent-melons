package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the south of the plain is checked by. */
record SouthernPlainPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Pinsk", Place.Kind.TOWN, new Spot(52.12, 26.1)),
                new Place("Gomel", Place.Kind.TOWN, new Spot(52.43, 30.98)),
                new Place("Chernihiv", Place.Kind.TOWN, new Spot(51.5, 31.3)),
                new Place("Lviv", Place.Kind.TOWN, new Spot(49.84, 24.03)),
                new Place("Khmelnytskyi", Place.Kind.TOWN, new Spot(49.42, 26.99)),
                new Place("Chisinau", Place.Kind.TOWN, new Spot(47.03, 28.83)),
                new Place("Iasi", Place.Kind.TOWN, new Spot(47.16, 27.59)),
                new Place("Uman", Place.Kind.TOWN, new Spot(48.75, 30.22)),
                new Place("Kryvyi Rih", Place.Kind.TOWN, new Spot(47.9, 33.4)),
                new Place("Kropyvnytskyi", Place.Kind.TOWN, new Spot(48.5, 32.26)),
                new Place("Poltava", Place.Kind.TOWN, new Spot(49.59, 34.55)),
                new Place("Chernihiv road", Place.Kind.TOWN, new Spot(51, 32)),
                new Place("Donetsk", Place.Kind.TOWN, new Spot(48, 37.8)),
                new Place("Luhansk", Place.Kind.TOWN, new Spot(48.5, 39.2)),
                new Place("Odesa", Place.Kind.TOWN, new Spot(46.48, 30.7)),
                new Place("Kherson", Place.Kind.TOWN, new Spot(46.65, 32.6)),
                new Place("Simferopol steppe", Place.Kind.TOWN, new Spot(45.4, 34)),
                new Place("Yalta", Place.Kind.TOWN, new Spot(44.53, 34.15)),
                new Place("Kursk", Place.Kind.TOWN, new Spot(51.73, 36.19)),
                new Place("Oryol", Place.Kind.TOWN, new Spot(52.97, 36.07)),
                new Place("Kharkiv", Place.Kind.TOWN, new Spot(50.1, 36.3)),
                new Place("Tula", Place.Kind.TOWN, new Spot(54.19, 37.6)),
                new Place("Tambov", Place.Kind.TOWN, new Spot(52.72, 41.45)),
                new Place("Voronezh", Place.Kind.TOWN, new Spot(51.6, 39.4)),
                new Place("Penza", Place.Kind.TOWN, new Spot(53.2, 45)),
                new Place("Saratov", Place.Kind.TOWN, new Spot(51.55, 45.9)),
                new Place("Ulyanovsk", Place.Kind.TOWN, new Spot(54.3, 48.3)),
                new Place("Saransk", Place.Kind.TOWN, new Spot(54.18, 45.18)),
                new Place("Balakovo", Place.Kind.TOWN, new Spot(52, 48)),
                new Place("Pugachyov", Place.Kind.TOWN, new Spot(52.02, 48.8)),
                new Place("Orenburg", Place.Kind.TOWN, new Spot(51.8, 55.1)),
                new Place("Bugulma", Place.Kind.TOWN, new Spot(54.54, 52.8)),
                new Place("Ufa", Place.Kind.TOWN, new Spot(54.74, 55.97)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Volgodonsk", Place.Kind.TOWN, new Spot(47.52, 42.15)),
                new Place("Elista", Place.Kind.TOWN, new Spot(46.31, 44.2)),
                new Place("Astrakhan", Place.Kind.TOWN, new Spot(46.35, 48.04)),
                new Place("Akhtubinsk", Place.Kind.TOWN, new Spot(48.28, 46.17)));
    }
}
