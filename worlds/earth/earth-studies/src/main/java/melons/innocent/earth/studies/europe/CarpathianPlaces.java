package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the lands of the Carpathians is checked by. */
record CarpathianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Zakopane", Place.Kind.TOWN, new Spot(49.3, 19.95)),
                new Place("Banska Bystrica", Place.Kind.TOWN, new Spot(48.73, 19.15)),
                new Place("Poprad", Place.Kind.TOWN, new Spot(49.05, 20.3)),
                new Place("Zilina", Place.Kind.TOWN, new Spot(49.22, 18.74)),
                new Place("Vienna", Place.Kind.TOWN, new Spot(48.2, 16.42)),
                new Place("Gyor", Place.Kind.TOWN, new Spot(47.69, 17.63)),
                new Place("Bratislava", Place.Kind.TOWN, new Spot(48.12, 17.15)),
                new Place("Brno", Place.Kind.TOWN, new Spot(49.15, 16.75)),
                new Place("Pecs", Place.Kind.TOWN, new Spot(46.07, 18.23)),
                new Place("Zagreb", Place.Kind.TOWN, new Spot(45.81, 15.98)),
                new Place("Maribor", Place.Kind.TOWN, new Spot(46.5, 15.75)),
                new Place("Osijek", Place.Kind.TOWN, new Spot(45.55, 18.69)),
                new Place("Veszprem", Place.Kind.TOWN, new Spot(47.05, 17.9)),
                new Place("Szeged", Place.Kind.TOWN, new Spot(46.25, 20.15)),
                new Place("Debrecen", Place.Kind.TOWN, new Spot(47.53, 21.63)),
                new Place("Novi Sad", Place.Kind.TOWN, new Spot(45.3, 19.85)),
                new Place("Timisoara", Place.Kind.TOWN, new Spot(45.76, 21.23)),
                new Place("Budapest", Place.Kind.TOWN, new Spot(47.45, 19.15)),
                new Place("Vatra Dornei", Place.Kind.TOWN, new Spot(47.35, 25.36)),
                new Place("Miercurea Ciuc", Place.Kind.TOWN, new Spot(46.37, 25.8)),
                new Place("Yaremche", Place.Kind.TOWN, new Spot(48.45, 24.55)),
                new Place("Petrosani", Place.Kind.TOWN, new Spot(45.42, 23.37)),
                new Place("Sinaia", Place.Kind.TOWN, new Spot(45.35, 25.55)),
                new Place("Baile Herculane", Place.Kind.TOWN, new Spot(44.9, 22.45)),
                new Place("Cluj", Place.Kind.TOWN, new Spot(46.77, 23.6)),
                new Place("Sibiu", Place.Kind.TOWN, new Spot(45.84, 24.2)),
                new Place("Targu Mures", Place.Kind.TOWN, new Spot(46.54, 24.56)),
                new Place("Bucharest", Place.Kind.TOWN, new Spot(44.43, 26.1)),
                new Place("Pleven", Place.Kind.TOWN, new Spot(43.42, 24.62)),
                new Place("Craiova", Place.Kind.TOWN, new Spot(44.32, 23.8)),
                new Place("Varna", Place.Kind.TOWN, new Spot(43.2, 27.85)),
                new Place("Galati", Place.Kind.TOWN, new Spot(45.43, 28.02)),
                new Place("Constanta", Place.Kind.TOWN, new Spot(44.18, 28.62)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Tulcea", Place.Kind.TOWN, new Spot(45.15, 28.78)));
    }
}
