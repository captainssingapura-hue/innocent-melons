package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Central Siberia is checked by. */
record CentralSiberianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Cape Chelyuskin", Place.Kind.TOWN, new Spot(77.65, 104.2)),
                new Place("Taymyr lake", Place.Kind.TOWN, new Spot(74.9, 100.5)),
                new Place("Khatanga", Place.Kind.TOWN, new Spot(71.98, 102.47)),
                new Place("Volochanka", Place.Kind.TOWN, new Spot(71, 94.5)),
                new Place("Norilsk mountains", Place.Kind.TOWN, new Spot(69.2, 90.5)),
                new Place("Chirinda", Place.Kind.TOWN, new Spot(67.45, 100.4)),
                new Place("Saskylakh of the hills", Place.Kind.TOWN, new Spot(70.5, 111)),
                new Place("Olenyok", Place.Kind.TOWN, new Spot(68.5, 112.45)),
                new Place("Tura", Place.Kind.TOWN, new Spot(64.28, 100.22)),
                new Place("Baykit", Place.Kind.TOWN, new Spot(61.68, 96.4)),
                new Place("Turukhansk uplands", Place.Kind.TOWN, new Spot(65.7, 90)),
                new Place("Severo-Yeniseysky", Place.Kind.TOWN, new Spot(60.37, 93.03)),
                new Place("Bratsk", Place.Kind.TOWN, new Spot(56.15, 101.6)),
                new Place("Ust-Ilimsk", Place.Kind.TOWN, new Spot(58, 102.66)),
                new Place("Boguchany", Place.Kind.TOWN, new Spot(58.38, 97.45)),
                new Place("Kansk", Place.Kind.TOWN, new Spot(56.2, 95.7)),
                new Place("Irkutsk", Place.Kind.TOWN, new Spot(52.29, 104.3)),
                new Place("Tulun", Place.Kind.TOWN, new Spot(54.56, 100.58)),
                new Place("Zhigalovo", Place.Kind.TOWN, new Spot(54.81, 105.17)),
                new Place("Ust-Kut", Place.Kind.TOWN, new Spot(56.79, 105.77)),
                new Place("Mirny", Place.Kind.TOWN, new Spot(62.54, 113.96)),
                new Place("Udachny", Place.Kind.TOWN, new Spot(66.42, 112.4)),
                new Place("Olyokminsk", Place.Kind.TOWN, new Spot(60.37, 120.43)),
                new Place("Lensk", Place.Kind.TOWN, new Spot(60.72, 114.9)),
                new Place("Yakutsk", Place.Kind.TOWN, new Spot(62.03, 129.73)),
                new Place("Vilyuysk", Place.Kind.TOWN, new Spot(63.75, 121.63)),
                new Place("Sangar", Place.Kind.TOWN, new Spot(63.92, 127.47)),
                new Place("Lena pillars", Place.Kind.OTHER_LIMESTONE, new Spot(61.1, 127.35)));
    }
}
