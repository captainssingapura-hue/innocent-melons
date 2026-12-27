package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places France, the Low Countries and the Alps is checked by. */
record WesternEuropeanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Rennes", Place.Kind.TOWN, new Spot(48.11, -1.68)),
                new Place("Brest", Place.Kind.TOWN, new Spot(48.39, -4.49)),
                new Place("Nantes", Place.Kind.TOWN, new Spot(47.22, -1.55)),
                new Place("Cherbourg", Place.Kind.TOWN, new Spot(49.62, -1.62)),
                new Place("Paris", Place.Kind.TOWN, new Spot(48.86, 2.35)),
                new Place("Orleans", Place.Kind.TOWN, new Spot(47.9, 1.9)),
                new Place("Reims", Place.Kind.TOWN, new Spot(49.26, 4.03)),
                new Place("Rouen", Place.Kind.TOWN, new Spot(49.44, 1.1)),
                new Place("Nancy", Place.Kind.TOWN, new Spot(48.69, 6.18)),
                new Place("Tours", Place.Kind.TOWN, new Spot(47.39, 0.69)),
                new Place("Bordeaux", Place.Kind.TOWN, new Spot(44.84, -0.58)),
                new Place("Toulouse", Place.Kind.TOWN, new Spot(43.6, 1.44)),
                new Place("Pau", Place.Kind.TOWN, new Spot(43.3, -0.37)),
                new Place("La Rochelle", Place.Kind.TOWN, new Spot(46.16, -1.15)),
                new Place("Clermont-Ferrand", Place.Kind.TOWN, new Spot(45.78, 3.08)),
                new Place("Le Puy", Place.Kind.TOWN, new Spot(45.04, 3.88)),
                new Place("Limoges", Place.Kind.TOWN, new Spot(45.83, 1.26)),
                new Place("Millau", Place.Kind.TOWN, new Spot(44.1, 3.08)),
                new Place("Lyon", Place.Kind.TOWN, new Spot(45.76, 4.84)),
                new Place("Dijon", Place.Kind.TOWN, new Spot(47.32, 5.04)),
                new Place("Montpellier", Place.Kind.TOWN, new Spot(43.61, 3.88)),
                new Place("Marseille", Place.Kind.TOWN, new Spot(43.3, 5.37)),
                new Place("Avignon", Place.Kind.TOWN, new Spot(43.95, 4.81)),
                new Place("Pontarlier", Place.Kind.TOWN, new Spot(46.9, 6.35)),
                new Place("Saint-Claude", Place.Kind.TOWN, new Spot(46.39, 5.86)),
                new Place("Grenoble", Place.Kind.TOWN, new Spot(45.19, 5.72)),
                new Place("Zermatt", Place.Kind.TOWN, new Spot(46.02, 7.75)),
                new Place("Briancon", Place.Kind.TOWN, new Spot(44.9, 6.64)),
                new Place("Aosta", Place.Kind.TOWN, new Spot(45.74, 7.32)),
                new Place("Innsbruck", Place.Kind.TOWN, new Spot(47.27, 11.39)),
                new Place("Bolzano", Place.Kind.TOWN, new Spot(46.5, 11.35)),
                new Place("Klagenfurt", Place.Kind.TOWN, new Spot(46.62, 14.31)),
                new Place("Davos", Place.Kind.TOWN, new Spot(46.8, 9.83)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Amsterdam", Place.Kind.TOWN, new Spot(52.37, 4.9)),
                new Place("Brussels", Place.Kind.TOWN, new Spot(50.85, 4.35)),
                new Place("Bruges", Place.Kind.TOWN, new Spot(51.21, 3.22)),
                new Place("Groningen", Place.Kind.TOWN, new Spot(53.22, 6.57)),
                new Place("Dolomites, towers of limestone", Place.Kind.OTHER_PILLARS, new Spot(46.6, 12)));
    }
}
