package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Mongolia is checked by. */
record MongoliaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Moron", Place.Kind.TOWN, new Spot(49.63, 100.16)),
                new Place("Khatgal", Place.Kind.TOWN, new Spot(50.44, 100.16)),
                new Place("Tsagaannuur", Place.Kind.TOWN, new Spot(51.35, 99.35)),
                new Place("Ulaanbaatar", Place.Kind.TOWN, new Spot(47.92, 106.92)),
                new Place("Terelj", Place.Kind.TOWN, new Spot(47.98, 107.46)),
                new Place("Tsetserleg", Place.Kind.TOWN, new Spot(47.47, 101.45)),
                new Place("Uliastai", Place.Kind.TOWN, new Spot(47.73, 96.85)),
                new Place("Tosontsengel", Place.Kind.TOWN, new Spot(48.76, 98.27)),
                new Place("Bulgan", Place.Kind.TOWN, new Spot(48.81, 103.53)),
                new Place("Erdenet", Place.Kind.TOWN, new Spot(49.03, 104.08)),
                new Place("Darkhan", Place.Kind.TOWN, new Spot(49.47, 105.96)),
                new Place("Sukhbaatar", Place.Kind.TOWN, new Spot(50.23, 106.2)),
                new Place("Kharkhorin", Place.Kind.TOWN, new Spot(47.2, 102.84)),
                new Place("Dadal", Place.Kind.TOWN, new Spot(49.02, 111.62)),
                new Place("Bayan-Uul", Place.Kind.TOWN, new Spot(49.12, 112.7)),
                new Place("Tsagaannuur of Khovd", Place.Kind.TOWN, new Spot(49.52, 89.75)),
                new Place("Tolbo", Place.Kind.TOWN, new Spot(48.41, 90.28)),
                new Place("Altai of Khovd", Place.Kind.TOWN, new Spot(45.82, 92.26)),
                new Place("Bulgan of Khovd", Place.Kind.TOWN, new Spot(46.09, 91.55)),
                new Place("Ulaangom", Place.Kind.TOWN, new Spot(49.98, 92.07)),
                new Place("Khovd", Place.Kind.TOWN, new Spot(48.01, 91.64)),
                new Place("Durgun", Place.Kind.TOWN, new Spot(48.33, 92.63)),
                new Place("Zavkhan", Place.Kind.TOWN, new Spot(48.82, 93.1)),
                new Place("Bogd", Place.Kind.TOWN, new Spot(45.2, 100.78)),
                new Place("Baatsagaan", Place.Kind.TOWN, new Spot(45.55, 99.43)),
                new Place("Bayan-Undur", Place.Kind.TOWN, new Spot(44.62, 98.7)),
                new Place("Bugat", Place.Kind.TOWN, new Spot(45.55, 94.35)),
                new Place("Ekhiin Gol", Place.Kind.TOWN, new Spot(43.25, 99)),
                new Place("Sainshand", Place.Kind.TOWN, new Spot(44.88, 110.14)),
                new Place("Dalanzadgad", Place.Kind.TOWN, new Spot(43.57, 104.43)),
                new Place("Khatanbulag", Place.Kind.TOWN, new Spot(43.15, 109.14)),
                new Place("Khanbogd", Place.Kind.TOWN, new Spot(43.2, 107.2)),
                new Place("Mandalgovi", Place.Kind.TOWN, new Spot(45.76, 106.27)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Choir", Place.Kind.TOWN, new Spot(46.36, 108.36)),
                new Place("Arvaikheer", Place.Kind.TOWN, new Spot(46.26, 102.78)),
                new Place("Undurkhaan", Place.Kind.TOWN, new Spot(47.32, 110.66)),
                new Place("Choibalsan", Place.Kind.TOWN, new Spot(48.08, 114.53)),
                new Place("Baruun-Urt", Place.Kind.TOWN, new Spot(46.68, 113.28)),
                new Place("Dariganga", Place.Kind.TOWN, new Spot(45.3, 113.85)),
                new Place("Noyon", Place.Kind.TOWN, new Spot(43.15, 102.1)));
    }
}
