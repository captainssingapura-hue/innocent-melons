package melons.innocent.earth.studies.russia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places northeastern Siberia is checked by. */
record NortheastSiberianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Kyusyur ridge", Place.Kind.TOWN, new Spot(69.5, 127.5)),
                new Place("Yudoma", Place.Kind.TOWN, new Spot(60.9, 140)),
                new Place("Verkhoyansk", Place.Kind.TOWN, new Spot(67.55, 133.39)),
                new Place("Oymyakon", Place.Kind.TOWN, new Spot(63.46, 142.79)),
                new Place("Khonuu", Place.Kind.TOWN, new Spot(66.45, 143.22)),
                new Place("Chokurdakh", Place.Kind.TOWN, new Spot(70.62, 147.9)),
                new Place("Deputatsky rim", Place.Kind.TOWN, new Spot(69.95, 139.5)),
                new Place("Kotelny", Place.Kind.TOWN, new Spot(75.5, 141)),
                new Place("Srednekolymsk", Place.Kind.TOWN, new Spot(67.45, 153.7)),
                new Place("Zyryanka", Place.Kind.TOWN, new Spot(65.9, 151.6)),
                new Place("Magadan", Place.Kind.TOWN, new Spot(59.57, 150.81)),
                new Place("Seymchan", Place.Kind.TOWN, new Spot(62.9, 152.4)),
                new Place("Ust-Omchug", Place.Kind.TOWN, new Spot(61.15, 149.63)),
                new Place("Omolon", Place.Kind.TOWN, new Spot(65.23, 160.5)),
                new Place("Chaybukha", Place.Kind.TOWN, new Spot(61.8, 160.6)),
                new Place("Pevek", Place.Kind.TOWN, new Spot(69.7, 170.3)),
                new Place("Bilibino", Place.Kind.TOWN, new Spot(68.05, 166.45)),
                new Place("Provideniya", Place.Kind.TOWN, new Spot(64.45, 186.8)),
                new Place("Markovo", Place.Kind.TOWN, new Spot(64.68, 170.4)),
                new Place("Anadyr", Place.Kind.TOWN, new Spot(64.73, 177.5)),
                new Place("Tilichiki", Place.Kind.TOWN, new Spot(60.45, 166.1)),
                new Place("Ust-Khayryuzovo", Place.Kind.TOWN, new Spot(57.1, 156.8)),
                new Place("Tigil", Place.Kind.TOWN, new Spot(57.76, 158.67)),
                new Place("Esso", Place.Kind.TOWN, new Spot(55.93, 158.7)),
                new Place("Petropavlovsk", Place.Kind.TOWN, new Spot(53.05, 158.65)),
                new Place("Klyuchi", Place.Kind.TOWN, new Spot(56.32, 160.85)));
    }
}
