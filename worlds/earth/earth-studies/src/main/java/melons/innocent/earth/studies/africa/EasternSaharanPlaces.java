package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the eastern Sahara is checked by. */
record EasternSaharanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Tripoli", Place.Kind.TOWN, new Spot(32.83, 13.15)),
                new Place("Zuwara", Place.Kind.TOWN, new Spot(32.9, 12.1)),
                new Place("Medenine", Place.Kind.TOWN, new Spot(33.35, 10.5)),
                new Place("Mizda", Place.Kind.TOWN, new Spot(31.44, 12.98)),
                new Place("Ghadames", Place.Kind.TOWN, new Spot(30.13, 9.6)),
                new Place("Sabha", Place.Kind.TOWN, new Spot(27.04, 14.43)),
                new Place("Murzuq", Place.Kind.TOWN, new Spot(25.9, 13.9)),
                new Place("Ubari", Place.Kind.TOWN, new Spot(26.59, 12.77)),
                new Place("Hun", Place.Kind.TOWN, new Spot(29.1, 16)),
                new Place("Zalla", Place.Kind.TOWN, new Spot(28.5, 17.55)),
                new Place("Ras Lanuf", Place.Kind.TOWN, new Spot(30.45, 18.55)),
                new Place("Benghazi", Place.Kind.TOWN, new Spot(32.1, 20.15)),
                new Place("Tobruk", Place.Kind.TOWN, new Spot(32, 23.95)),
                new Place("Mersa Matruh", Place.Kind.TOWN, new Spot(31.3, 27.2)),
                new Place("Jalu", Place.Kind.TOWN, new Spot(29.03, 21.55)),
                new Place("Kufra", Place.Kind.TOWN, new Spot(24.2, 23.25)),
                new Place("Bardai", Place.Kind.TOWN, new Spot(21.35, 17)),
                new Place("Faya", Place.Kind.TOWN, new Spot(17.93, 19.1)),
                new Place("Fada", Place.Kind.TOWN, new Spot(17.19, 21.58)),
                new Place("Merga", Place.Kind.TOWN, new Spot(19.05, 26.3)),
                new Place("Selima", Place.Kind.TOWN, new Spot(21.37, 29.3)),
                new Place("Abu Simbel", Place.Kind.TOWN, new Spot(22.35, 31.6)),
                new Place("Bahariya", Place.Kind.TOWN, new Spot(28.35, 28.87)),
                new Place("Farafra", Place.Kind.TOWN, new Spot(27.06, 27.97)),
                new Place("Siwa", Place.Kind.TOWN, new Spot(29.2, 25.75)),
                new Place("Dakhla", Place.Kind.TOWN, new Spot(25.5, 29.17)),
                new Place("Cairo", Place.Kind.TOWN, new Spot(30.05, 31.24)),
                new Place("Tanta", Place.Kind.TOWN, new Spot(30.79, 31)),
                new Place("Asyut", Place.Kind.TOWN, new Spot(27.18, 31.18)),
                new Place("Luxor", Place.Kind.TOWN, new Spot(25.69, 32.64)),
                new Place("Hurghada", Place.Kind.TOWN, new Spot(27.2, 33.75)),
                new Place("Port Sudan", Place.Kind.TOWN, new Spot(19.6, 37.1)),
                new Place("Marsa Alam", Place.Kind.TOWN, new Spot(25.05, 34.8)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Nekhel", Place.Kind.TOWN, new Spot(29.9, 33.75)),
                new Place("Saint Catherine", Place.Kind.TOWN, new Spot(28.56, 33.95)),
                new Place("El Arish", Place.Kind.TOWN, new Spot(31.05, 33.8)),
                new Place("Abu Hamad", Place.Kind.TOWN, new Spot(19.55, 33.4)),
                new Place("Atbara east", Place.Kind.TOWN, new Spot(17.7, 34.2)),
                new Place("Ennedi", Place.Kind.OTHER_PILLARS, new Spot(17.05, 22.1)),
                new Place("White Desert", Place.Kind.OTHER_PILLARS, new Spot(27.3, 28.2)));
    }
}
