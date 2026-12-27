package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Scandinavia, Denmark and Iceland is checked by. */
record ScandinavianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Reykjahlid", Place.Kind.TOWN, new Spot(65.64, -16.9)),
                new Place("Selfoss", Place.Kind.TOWN, new Spot(63.94, -21)),
                new Place("Vik", Place.Kind.TOWN, new Spot(63.45, -19)),
                new Place("Akureyri", Place.Kind.TOWN, new Spot(65.68, -18.1)),
                new Place("Isafjordur", Place.Kind.TOWN, new Spot(66.07, -23.13)),
                new Place("Egilsstadir", Place.Kind.TOWN, new Spot(65.26, -14.4)),
                new Place("Borgarnes", Place.Kind.TOWN, new Spot(64.54, -21.92)),
                new Place("Torshavn", Place.Kind.TOWN, new Spot(62.01, -6.77)),
                new Place("Bergen", Place.Kind.TOWN, new Spot(60.39, 5.32)),
                new Place("Alesund", Place.Kind.TOWN, new Spot(62.47, 6.4)),
                new Place("Stavanger", Place.Kind.TOWN, new Spot(58.95, 5.72)),
                new Place("Odda", Place.Kind.TOWN, new Spot(60.07, 6.55)),
                new Place("Finse", Place.Kind.TOWN, new Spot(60.6, 7.5)),
                new Place("Geilo", Place.Kind.TOWN, new Spot(60.53, 8.21)),
                new Place("Dombas", Place.Kind.TOWN, new Spot(62.07, 9.13)),
                new Place("Oslo", Place.Kind.TOWN, new Spot(59.93, 10.76)),
                new Place("Lillehammer", Place.Kind.TOWN, new Spot(61.12, 10.47)),
                new Place("Kristiansand", Place.Kind.TOWN, new Spot(58.16, 8)),
                new Place("Elverum", Place.Kind.TOWN, new Spot(60.88, 11.56)),
                new Place("Trondheim", Place.Kind.TOWN, new Spot(63.42, 10.4)),
                new Place("Steinkjer", Place.Kind.TOWN, new Spot(64.02, 11.5)),
                new Place("Bodo", Place.Kind.TOWN, new Spot(67.28, 14.4)),
                new Place("Tromso", Place.Kind.TOWN, new Spot(69.65, 18.95)),
                new Place("Hammerfest", Place.Kind.TOWN, new Spot(70.65, 23.7)),
                new Place("Mo i Rana", Place.Kind.TOWN, new Spot(66.31, 14.14)),
                new Place("Kiruna", Place.Kind.TOWN, new Spot(67.85, 20.23)),
                new Place("Hemavan", Place.Kind.TOWN, new Spot(65.81, 15.08)),
                new Place("Roros", Place.Kind.TOWN, new Spot(62.58, 11.6)),
                new Place("Ostersund", Place.Kind.TOWN, new Spot(63.18, 14.64)),
                new Place("Lycksele", Place.Kind.TOWN, new Spot(64.6, 18.67)),
                new Place("Jokkmokk", Place.Kind.TOWN, new Spot(66.61, 19.83)),
                new Place("Mora", Place.Kind.TOWN, new Spot(61, 14.54)),
                new Place("Umea", Place.Kind.TOWN, new Spot(63.83, 20.26)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Sundsvall", Place.Kind.TOWN, new Spot(62.39, 17.31)),
                new Place("Lulea", Place.Kind.TOWN, new Spot(65.58, 22.15)),
                new Place("Gavle", Place.Kind.TOWN, new Spot(60.67, 17)),
                new Place("Stockholm", Place.Kind.TOWN, new Spot(59.33, 18.05)),
                new Place("Orebro", Place.Kind.TOWN, new Spot(59.27, 15.21)),
                new Place("Karlstad", Place.Kind.TOWN, new Spot(59.38, 13.5)),
                new Place("Linkoping", Place.Kind.TOWN, new Spot(58.41, 15.62)),
                new Place("Vaxjo", Place.Kind.TOWN, new Spot(56.88, 14.8)),
                new Place("Goteborg", Place.Kind.TOWN, new Spot(57.71, 11.97)),
                new Place("Kalmar", Place.Kind.TOWN, new Spot(56.66, 16.32)),
                new Place("Karlskrona", Place.Kind.TOWN, new Spot(56.18, 15.6)),
                new Place("Visby", Place.Kind.TOWN, new Spot(57.64, 18.3)),
                new Place("Malmo", Place.Kind.TOWN, new Spot(55.6, 13)),
                new Place("Copenhagen", Place.Kind.TOWN, new Spot(55.68, 12.55)),
                new Place("Odense", Place.Kind.TOWN, new Spot(55.4, 10.39)),
                new Place("Arhus", Place.Kind.TOWN, new Spot(56.16, 10.2)),
                new Place("Aalborg", Place.Kind.TOWN, new Spot(57.05, 9.92)),
                new Place("Esbjerg", Place.Kind.TOWN, new Spot(55.47, 8.45)),
                new Place("Herning", Place.Kind.TOWN, new Spot(56.14, 8.98)));
    }
}
