package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Germany, Bohemia and Poland is checked by. */
record GermanAndPolishPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Gerardmer", Place.Kind.TOWN, new Spot(48.07, 6.88)),
                new Place("Freudenstadt", Place.Kind.TOWN, new Spot(48.46, 8.41)),
                new Place("Strasbourg", Place.Kind.TOWN, new Spot(48.57, 7.75)),
                new Place("Karlsruhe", Place.Kind.TOWN, new Spot(49.01, 8.4)),
                new Place("Worms", Place.Kind.TOWN, new Spot(49.63, 8.37)),
                new Place("Colmar", Place.Kind.TOWN, new Spot(48.08, 7.36)),
                new Place("Stuttgart", Place.Kind.TOWN, new Spot(48.78, 9.18)),
                new Place("Nuremberg", Place.Kind.TOWN, new Spot(49.45, 11.08)),
                new Place("Wurzburg", Place.Kind.TOWN, new Spot(49.79, 9.95)),
                new Place("Munich", Place.Kind.TOWN, new Spot(48.14, 11.58)),
                new Place("Zurich", Place.Kind.TOWN, new Spot(47.37, 8.54)),
                new Place("Bern", Place.Kind.TOWN, new Spot(46.95, 7.45)),
                new Place("Wels", Place.Kind.TOWN, new Spot(48.1, 14.02)),
                new Place("Bastogne", Place.Kind.TOWN, new Spot(50, 5.72)),
                new Place("Koblenz", Place.Kind.TOWN, new Spot(50.36, 7.59)),
                new Place("Siegen", Place.Kind.TOWN, new Spot(50.87, 8.02)),
                new Place("Trier", Place.Kind.TOWN, new Spot(49.75, 6.64)),
                new Place("Kassel", Place.Kind.TOWN, new Spot(51.31, 9.48)),
                new Place("Erfurt", Place.Kind.TOWN, new Spot(50.98, 11.03)),
                new Place("Goslar", Place.Kind.TOWN, new Spot(51.88, 10.43)),
                new Place("Fulda", Place.Kind.TOWN, new Spot(50.55, 9.68)),
                new Place("Prague", Place.Kind.TOWN, new Spot(50.08, 14.44)),
                new Place("Ceske Budejovice", Place.Kind.TOWN, new Spot(48.97, 14.47)),
                new Place("Jihlava", Place.Kind.TOWN, new Spot(49.4, 15.59)),
                new Place("Pilsen", Place.Kind.TOWN, new Spot(49.75, 13.38)),
                new Place("Annaberg", Place.Kind.TOWN, new Spot(50.58, 13)),
                new Place("Walbrzych", Place.Kind.TOWN, new Spot(50.75, 16.28)),
                new Place("Klodzko", Place.Kind.TOWN, new Spot(50.44, 16.65)),
                new Place("Hamburg", Place.Kind.TOWN, new Spot(53.51, 9.9)),
                new Place("Hannover", Place.Kind.TOWN, new Spot(52.37, 9.74)),
                new Place("Leipzig", Place.Kind.TOWN, new Spot(51.34, 12.37)),
                new Place("Cottbus", Place.Kind.TOWN, new Spot(51.76, 14.33)),
                new Place("Bremen", Place.Kind.TOWN, new Spot(53.08, 8.8)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Berlin", Place.Kind.TOWN, new Spot(52.72, 13.4)),
                new Place("Schwerin", Place.Kind.TOWN, new Spot(53.63, 11.41)),
                new Place("Gdansk", Place.Kind.TOWN, new Spot(54.35, 18.6)),
                new Place("Poznan", Place.Kind.TOWN, new Spot(52.55, 17)),
                new Place("Olsztyn", Place.Kind.TOWN, new Spot(53.78, 20.48)),
                new Place("Szczecin", Place.Kind.TOWN, new Spot(53.43, 14.55)),
                new Place("Warsaw", Place.Kind.TOWN, new Spot(52.23, 21.01)),
                new Place("Lodz", Place.Kind.TOWN, new Spot(51.76, 19.46)),
                new Place("Wroclaw", Place.Kind.TOWN, new Spot(51.11, 17.03)),
                new Place("Bialystok", Place.Kind.TOWN, new Spot(53.13, 23.1)),
                new Place("Krakow", Place.Kind.TOWN, new Spot(50.06, 19.94)),
                new Place("Kielce", Place.Kind.TOWN, new Spot(50.87, 20.63)),
                new Place("Lublin", Place.Kind.TOWN, new Spot(51.25, 22.57)),
                new Place("Rzeszow", Place.Kind.TOWN, new Spot(50.04, 22)),
                new Place("Saxon Switzerland", Place.Kind.OTHER_PILLARS, new Spot(50.92, 14.2)),
                new Place("Teplice and Adrspach", Place.Kind.OTHER_PILLARS, new Spot(50.6, 16.12)));
    }
}
