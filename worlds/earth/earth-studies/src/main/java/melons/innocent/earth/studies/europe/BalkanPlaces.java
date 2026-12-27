package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the Balkans and Greece is checked by. */
record BalkanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Gabrovo", Place.Kind.TOWN, new Spot(42.8, 25.3)),
                new Place("Bor", Place.Kind.TOWN, new Spot(44.07, 22.1)),
                new Place("Sofia", Place.Kind.TOWN, new Spot(42.73, 23.32)),
                new Place("Sliven", Place.Kind.TOWN, new Spot(42.72, 26.3)),
                new Place("Plovdiv", Place.Kind.TOWN, new Spot(42.15, 24.75)),
                new Place("Stara Zagora", Place.Kind.TOWN, new Spot(42.42, 25.63)),
                new Place("Burgas", Place.Kind.TOWN, new Spot(42.54, 27.4)),
                new Place("Smolyan", Place.Kind.TOWN, new Spot(41.58, 24.7)),
                new Place("Bansko", Place.Kind.TOWN, new Spot(41.84, 23.48)),
                new Place("Kyustendil", Place.Kind.TOWN, new Spot(42.28, 22.75)),
                new Place("Nis", Place.Kind.TOWN, new Spot(43.3, 21.8)),
                new Place("Skopje", Place.Kind.TOWN, new Spot(42, 21.43)),
                new Place("Kragujevac", Place.Kind.TOWN, new Spot(44.01, 20.92)),
                new Place("Bitola", Place.Kind.TOWN, new Spot(41.03, 21.36)),
                new Place("Split", Place.Kind.TOWN, new Spot(43.53, 16.48)),
                new Place("Mostar", Place.Kind.TOWN, new Spot(43.34, 17.81)),
                new Place("Postojna", Place.Kind.TOWN, new Spot(45.77, 14.21)),
                new Place("Gospic", Place.Kind.TOWN, new Spot(44.55, 15.37)),
                new Place("Cetinje", Place.Kind.TOWN, new Spot(42.39, 18.92)),
                new Place("Sarajevo", Place.Kind.TOWN, new Spot(43.86, 18.41)),
                new Place("Banja Luka", Place.Kind.TOWN, new Spot(44.75, 17.2)),
                new Place("Uzice", Place.Kind.TOWN, new Spot(43.86, 19.85)),
                new Place("Tuzla", Place.Kind.TOWN, new Spot(44.54, 18.67)),
                new Place("Durres", Place.Kind.TOWN, new Spot(41.33, 19.5)),
                new Place("Fier", Place.Kind.TOWN, new Spot(40.72, 19.6)),
                new Place("Shkoder", Place.Kind.TOWN, new Spot(42.05, 19.5)),
                new Place("Ioannina", Place.Kind.TOWN, new Spot(39.66, 20.85)),
                new Place("Korce", Place.Kind.TOWN, new Spot(40.62, 20.78)),
                new Place("Metsovo", Place.Kind.TOWN, new Spot(39.77, 21.18)),
                new Place("Agrinio", Place.Kind.TOWN, new Spot(38.62, 21.41)),
                new Place("Thessaloniki", Place.Kind.TOWN, new Spot(40.66, 22.95)),
                new Place("Serres", Place.Kind.TOWN, new Spot(41.09, 23.55)),
                new Place("Chrysoupoli", Place.Kind.TOWN, new Spot(40.98, 24.7)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Larissa", Place.Kind.TOWN, new Spot(39.64, 22.42)),
                new Place("Athens", Place.Kind.TOWN, new Spot(38, 23.75)),
                new Place("Lamia", Place.Kind.TOWN, new Spot(38.9, 22.43)),
                new Place("Tripoli of Arcadia", Place.Kind.TOWN, new Spot(37.51, 22.38)),
                new Place("Patras", Place.Kind.TOWN, new Spot(38.23, 21.75)),
                new Place("Kalamata", Place.Kind.TOWN, new Spot(37.05, 22.11)),
                new Place("Naxos", Place.Kind.TOWN, new Spot(37.07, 25.48)),
                new Place("Rhodes", Place.Kind.TOWN, new Spot(36.4, 28.18)),
                new Place("Mytilene", Place.Kind.TOWN, new Spot(39.15, 26.5)),
                new Place("Heraklion", Place.Kind.TOWN, new Spot(35.3, 25.13)),
                new Place("Chania", Place.Kind.TOWN, new Spot(35.48, 24.02)),
                new Place("Belogradchik", Place.Kind.OTHER_PILLARS, new Spot(43.62, 22.68)),
                new Place("Vikos gorge", Place.Kind.OTHER_LIMESTONE, new Spot(39.97, 20.72)),
                new Place("Meteora", Place.Kind.OTHER_PILLARS, new Spot(39.72, 21.63)));
    }
}
