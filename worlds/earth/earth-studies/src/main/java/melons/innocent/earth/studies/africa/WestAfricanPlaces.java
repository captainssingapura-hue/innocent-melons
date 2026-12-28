package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places West Africa is checked by. */
record WestAfricanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Thies", Place.Kind.TOWN, new Spot(14.79, -16.93)),
                new Place("Tambacounda", Place.Kind.TOWN, new Spot(13.77, -13.67)),
                new Place("Ziguinchor", Place.Kind.TOWN, new Spot(12.55, -16.27)),
                new Place("Bissau", Place.Kind.TOWN, new Spot(11.9, -15.55)),
                new Place("Labe", Place.Kind.TOWN, new Spot(11.32, -12.28)),
                new Place("Mamou", Place.Kind.TOWN, new Spot(10.4, -12.05)),
                new Place("Conakry", Place.Kind.TOWN, new Spot(9.6, -13.6)),
                new Place("Freetown", Place.Kind.TOWN, new Spot(8.45, -13.2)),
                new Place("Monrovia", Place.Kind.TOWN, new Spot(6.35, -10.75)),
                new Place("Nzerekore", Place.Kind.TOWN, new Spot(7.75, -8.82)),
                new Place("Kissidougou", Place.Kind.TOWN, new Spot(9.18, -10.1)),
                new Place("Bamako", Place.Kind.TOWN, new Spot(12.64, -8)),
                new Place("Kayes", Place.Kind.TOWN, new Spot(14.45, -11.4)),
                new Place("Kankan", Place.Kind.TOWN, new Spot(10.38, -9.3)),
                new Place("Nioro", Place.Kind.TOWN, new Spot(15.23, -9.59)),
                new Place("Mopti", Place.Kind.TOWN, new Spot(14.49, -4.19)),
                new Place("Niafunke", Place.Kind.TOWN, new Spot(15.93, -3.99)),
                new Place("Djenne", Place.Kind.TOWN, new Spot(13.9, -4.55)),
                new Place("Hombori", Place.Kind.TOWN, new Spot(15.28, -1.7)),
                new Place("Douentza", Place.Kind.TOWN, new Spot(15, -2.95)),
                new Place("Ouagadougou", Place.Kind.TOWN, new Spot(12.37, -1.52)),
                new Place("Bobo-Dioulasso", Place.Kind.TOWN, new Spot(11.18, -4.3)),
                new Place("Korhogo", Place.Kind.TOWN, new Spot(9.46, -5.63)),
                new Place("Tamale", Place.Kind.TOWN, new Spot(9.4, -0.84)),
                new Place("Yendi", Place.Kind.TOWN, new Spot(9.44, -0.01)),
                new Place("Kumasi", Place.Kind.TOWN, new Spot(6.69, -1.62)),
                new Place("Abidjan", Place.Kind.TOWN, new Spot(5.4, -4)),
                new Place("Cape Coast", Place.Kind.TOWN, new Spot(5.15, -1.25)),
                new Place("Bouake", Place.Kind.TOWN, new Spot(7.6, -5.03)),
                new Place("Kpalime", Place.Kind.TOWN, new Spot(6.95, 0.63)),
                new Place("Natitingou", Place.Kind.TOWN, new Spot(10.3, 1.38)),
                new Place("Lome", Place.Kind.TOWN, new Spot(6.17, 1.23)),
                new Place("Cotonou", Place.Kind.TOWN, new Spot(6.38, 2.4)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Lagos", Place.Kind.TOWN, new Spot(6.6, 3.35)),
                new Place("Ibadan", Place.Kind.TOWN, new Spot(7.4, 3.9)),
                new Place("Parakou", Place.Kind.TOWN, new Spot(9.34, 2.63)),
                new Place("Ilorin", Place.Kind.TOWN, new Spot(8.5, 4.55)),
                new Place("Port Harcourt", Place.Kind.TOWN, new Spot(4.8, 7.02)),
                new Place("Warri", Place.Kind.TOWN, new Spot(5.55, 5.8)),
                new Place("Makurdi", Place.Kind.TOWN, new Spot(7.73, 8.54)),
                new Place("Enugu", Place.Kind.TOWN, new Spot(6.45, 7.5)),
                new Place("Bida", Place.Kind.TOWN, new Spot(9.05, 6)),
                new Place("Jos", Place.Kind.TOWN, new Spot(9.8, 8.9)),
                new Place("Kaduna", Place.Kind.TOWN, new Spot(10.52, 7.44)),
                new Place("Kano", Place.Kind.TOWN, new Spot(11.95, 8.52)),
                new Place("Bauchi", Place.Kind.TOWN, new Spot(10.31, 9.84)),
                new Place("Zaria", Place.Kind.TOWN, new Spot(11.1, 7.7)),
                new Place("Niamey", Place.Kind.TOWN, new Spot(13.55, 2.2)),
                new Place("Tahoua", Place.Kind.TOWN, new Spot(14.89, 5.26)),
                new Place("Sokoto", Place.Kind.TOWN, new Spot(13.06, 5.24)),
                new Place("Maradi", Place.Kind.TOWN, new Spot(13.5, 7.1)),
                new Place("Maiduguri", Place.Kind.TOWN, new Spot(11.85, 13.15)),
                new Place("Diffa", Place.Kind.TOWN, new Spot(13.32, 12.6)),
                new Place("Nguru", Place.Kind.TOWN, new Spot(12.88, 10.45)),
                new Place("Zinder rim", Place.Kind.TOWN, new Spot(14.2, 10.2)),
                new Place("Hombori hills", Place.Kind.OTHER_PILLARS, new Spot(15.25, -1.6)));
    }
}
