package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Italy is checked by. */
record ItalianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Milan", Place.Kind.TOWN, new Spot(45.46, 9.19)),
                new Place("Turin", Place.Kind.TOWN, new Spot(45.07, 7.75)),
                new Place("Bologna", Place.Kind.TOWN, new Spot(44.52, 11.34)),
                new Place("Venice", Place.Kind.TOWN, new Spot(45.55, 12.2)),
                new Place("Verona", Place.Kind.TOWN, new Spot(45.44, 11)),
                new Place("Genoa", Place.Kind.TOWN, new Spot(44.42, 8.95)),
                new Place("Norcia", Place.Kind.TOWN, new Spot(42.79, 13.09)),
                new Place("L'Aquila", Place.Kind.TOWN, new Spot(42.35, 13.4)),
                new Place("Florence of the hills", Place.Kind.TOWN, new Spot(43.95, 11.38)),
                new Place("Rome", Place.Kind.TOWN, new Spot(41.9, 12.49)),
                new Place("Siena", Place.Kind.TOWN, new Spot(43.32, 11.33)),
                new Place("Pisa", Place.Kind.TOWN, new Spot(43.72, 10.4)),
                new Place("Naples", Place.Kind.TOWN, new Spot(40.87, 14.28)),
                new Place("Ancona", Place.Kind.TOWN, new Spot(43.6, 13.5)),
                new Place("Pescara", Place.Kind.TOWN, new Spot(42.45, 14.2)),
                new Place("Teramo", Place.Kind.TOWN, new Spot(42.66, 13.7)),
                new Place("Potenza", Place.Kind.TOWN, new Spot(40.64, 15.8)),
                new Place("Benevento", Place.Kind.TOWN, new Spot(41.13, 14.85)),
                new Place("Campobasso", Place.Kind.TOWN, new Spot(41.56, 14.62)),
                new Place("Bari", Place.Kind.TOWN, new Spot(41.1, 16.85)),
                new Place("Foggia", Place.Kind.TOWN, new Spot(41.46, 15.55)),
                new Place("Lecce", Place.Kind.TOWN, new Spot(40.35, 18.17)),
                new Place("Cosenza", Place.Kind.TOWN, new Spot(39.3, 16.25)),
                new Place("Catanzaro", Place.Kind.TOWN, new Spot(38.9, 16.59)),
                new Place("Reggio di Calabria", Place.Kind.TOWN, new Spot(38.12, 15.68)),
                new Place("Cefalu", Place.Kind.TOWN, new Spot(38.02, 14)),
                new Place("Nicolosi", Place.Kind.TOWN, new Spot(37.63, 15.02)),
                new Place("Palermo", Place.Kind.TOWN, new Spot(38.1, 13.35)),
                new Place("Agrigento", Place.Kind.TOWN, new Spot(37.32, 13.6)),
                new Place("Ragusa", Place.Kind.TOWN, new Spot(36.93, 14.72)),
                new Place("Enna", Place.Kind.TOWN, new Spot(37.52, 14.25)),
                new Place("Cagliari", Place.Kind.TOWN, new Spot(39.25, 9.1)),
                new Place("Sassari", Place.Kind.TOWN, new Spot(40.73, 8.56)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Nuoro", Place.Kind.TOWN, new Spot(40.32, 9.33)),
                new Place("Ajaccio", Place.Kind.TOWN, new Spot(41.95, 8.78)),
                new Place("Corte", Place.Kind.TOWN, new Spot(42.31, 9.15)),
                new Place("Bastia", Place.Kind.TOWN, new Spot(42.68, 9.42)),
                new Place("Mdina", Place.Kind.TOWN, new Spot(35.88, 14.4)));
    }
}
