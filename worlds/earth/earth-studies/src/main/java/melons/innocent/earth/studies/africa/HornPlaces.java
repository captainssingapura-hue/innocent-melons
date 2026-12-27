package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the plains of the Nile and the Horn of Africa is checked by. */
record HornPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("El Fasher", Place.Kind.TOWN, new Spot(13.63, 25.35)),
                new Place("Nyala", Place.Kind.TOWN, new Spot(12.05, 24.88)),
                new Place("Zalingei", Place.Kind.TOWN, new Spot(12.9, 23.48)),
                new Place("El Obeid", Place.Kind.TOWN, new Spot(13.18, 30.22)),
                new Place("Kadugli", Place.Kind.TOWN, new Spot(11.01, 29.72)),
                new Place("En Nahud", Place.Kind.TOWN, new Spot(12.7, 28.43)),
                new Place("Wad Madani", Place.Kind.TOWN, new Spot(14.4, 33.52)),
                new Place("Kassala", Place.Kind.TOWN, new Spot(15.45, 36.4)),
                new Place("Damazin", Place.Kind.TOWN, new Spot(11.79, 34.36)),
                new Place("Malakal", Place.Kind.TOWN, new Spot(9.53, 31.66)),
                new Place("Bor", Place.Kind.TOWN, new Spot(6.21, 31.56)),
                new Place("Bentiu", Place.Kind.TOWN, new Spot(9.23, 29.83)),
                new Place("Nasir", Place.Kind.TOWN, new Spot(8.6, 33.07)),
                new Place("Wau", Place.Kind.TOWN, new Spot(7.55, 27.99)),
                new Place("Tonj", Place.Kind.TOWN, new Spot(7.27, 28.68)),
                new Place("Raga", Place.Kind.TOWN, new Spot(8.4, 25.68)),
                new Place("Addis Ababa", Place.Kind.TOWN, new Spot(9.03, 38.74)),
                new Place("Gondar", Place.Kind.TOWN, new Spot(12.6, 37.47)),
                new Place("Asmara", Place.Kind.TOWN, new Spot(15.33, 38.93)),
                new Place("Jimma", Place.Kind.TOWN, new Spot(7.67, 36.83)),
                new Place("Hawassa", Place.Kind.TOWN, new Spot(7.05, 38.48)),
                new Place("Ziway", Place.Kind.TOWN, new Spot(7.93, 38.72)),
                new Place("Arba Minch", Place.Kind.TOWN, new Spot(6.03, 37.6)),
                new Place("Goba", Place.Kind.TOWN, new Spot(7.01, 39.98)),
                new Place("Harar", Place.Kind.TOWN, new Spot(9.31, 42.12)),
                new Place("Negele", Place.Kind.TOWN, new Spot(5.33, 39.58)),
                new Place("Semera", Place.Kind.TOWN, new Spot(11.79, 41.01)),
                new Place("Djibouti", Place.Kind.TOWN, new Spot(11.55, 43.1)),
                new Place("Assab", Place.Kind.TOWN, new Spot(13, 42.7)),
                new Place("Kebri Dahar", Place.Kind.TOWN, new Spot(6.74, 44.28)),
                new Place("Galkayo", Place.Kind.TOWN, new Spot(6.77, 47.43)),
                new Place("Gode", Place.Kind.TOWN, new Spot(5.95, 43.55)),
                new Place("Erigavo", Place.Kind.TOWN, new Spot(10.62, 47.37)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Hargeisa", Place.Kind.TOWN, new Spot(9.56, 44.06)),
                new Place("Bosaso", Place.Kind.TOWN, new Spot(11.2, 49.18)),
                new Place("Mogadishu", Place.Kind.TOWN, new Spot(2.07, 45.3)),
                new Place("Baidoa", Place.Kind.TOWN, new Spot(3.11, 43.65)),
                new Place("Kismayo", Place.Kind.TOWN, new Spot(-0.35, 42.5)));
    }
}
