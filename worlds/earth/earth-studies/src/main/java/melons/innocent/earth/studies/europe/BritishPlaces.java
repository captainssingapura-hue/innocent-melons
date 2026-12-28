package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Britain and Ireland is checked by. */
record BritishPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Ullapool", Place.Kind.TOWN, new Spot(57.9, -5.16)),
                new Place("Stornoway", Place.Kind.TOWN, new Spot(58.21, -6.39)),
                new Place("Portree", Place.Kind.TOWN, new Spot(57.41, -6.19)),
                new Place("Wick", Place.Kind.TOWN, new Spot(58.44, -3.09)),
                new Place("Kirkwall", Place.Kind.TOWN, new Spot(58.98, -2.96)),
                new Place("Lerwick", Place.Kind.TOWN, new Spot(60.25, -1.25)),
                new Place("Aviemore", Place.Kind.TOWN, new Spot(57.2, -3.83)),
                new Place("Aberdeen", Place.Kind.TOWN, new Spot(57.15, -2.11)),
                new Place("Pitlochry", Place.Kind.TOWN, new Spot(56.7, -3.73)),
                new Place("Edinburgh", Place.Kind.TOWN, new Spot(55.95, -3.19)),
                new Place("Glasgow", Place.Kind.TOWN, new Spot(55.86, -4.25)),
                new Place("Perth", Place.Kind.TOWN, new Spot(56.4, -3.43)),
                new Place("Dumfries", Place.Kind.TOWN, new Spot(55.07, -3.61)),
                new Place("Galashiels", Place.Kind.TOWN, new Spot(55.61, -2.81)),
                new Place("Kendal", Place.Kind.TOWN, new Spot(54.33, -2.75)),
                new Place("Buxton", Place.Kind.TOWN, new Spot(53.26, -1.91)),
                new Place("Skipton", Place.Kind.TOWN, new Spot(53.96, -2.02)),
                new Place("Aberystwyth", Place.Kind.TOWN, new Spot(52.41, -4.08)),
                new Place("Brecon", Place.Kind.TOWN, new Spot(51.95, -3.39)),
                new Place("Bangor", Place.Kind.TOWN, new Spot(53.23, -4.13)),
                new Place("Cardiff", Place.Kind.TOWN, new Spot(51.48, -3.18)),
                new Place("Plymouth", Place.Kind.TOWN, new Spot(50.37, -4.14)),
                new Place("Truro", Place.Kind.TOWN, new Spot(50.26, -5.05)),
                new Place("Barnstaple", Place.Kind.TOWN, new Spot(51.08, -4.06)),
                new Place("Birmingham", Place.Kind.TOWN, new Spot(52.48, -1.9)),
                new Place("York", Place.Kind.TOWN, new Spot(53.96, -1.08)),
                new Place("Manchester", Place.Kind.TOWN, new Spot(53.48, -2.24)),
                new Place("Bristol", Place.Kind.TOWN, new Spot(51.45, -2.59)),
                new Place("London", Place.Kind.TOWN, new Spot(51.51, -0.13)),
                new Place("Oxford", Place.Kind.TOWN, new Spot(51.75, -1.26)),
                new Place("Lincoln", Place.Kind.TOWN, new Spot(53.23, -0.54)),
                new Place("Southampton", Place.Kind.TOWN, new Spot(50.91, -1.4)),
                new Place("Brighton", Place.Kind.TOWN, new Spot(50.83, -0.14)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Norwich", Place.Kind.TOWN, new Spot(52.63, 1.3)),
                new Place("Cambridge", Place.Kind.TOWN, new Spot(52.2, 0.12)),
                new Place("Ipswich", Place.Kind.TOWN, new Spot(52.06, 1.16)),
                new Place("Letterkenny", Place.Kind.TOWN, new Spot(54.95, -7.73)),
                new Place("Belfast", Place.Kind.TOWN, new Spot(54.6, -5.93)),
                new Place("Ballymena", Place.Kind.TOWN, new Spot(54.86, -6.28)),
                new Place("Clifden", Place.Kind.TOWN, new Spot(53.49, -10.02)),
                new Place("Dublin", Place.Kind.TOWN, new Spot(53.35, -6.26)),
                new Place("Athlone", Place.Kind.TOWN, new Spot(53.42, -7.94)),
                new Place("Galway", Place.Kind.TOWN, new Spot(53.27, -9.05)),
                new Place("Limerick", Place.Kind.TOWN, new Spot(52.66, -8.62)),
                new Place("Cork", Place.Kind.TOWN, new Spot(51.9, -8.47)),
                new Place("Killarney", Place.Kind.TOWN, new Spot(52.06, -9.5)),
                new Place("Wexford", Place.Kind.TOWN, new Spot(52.34, -6.46)),
                new Place("Glendalough", Place.Kind.TOWN, new Spot(53.01, -6.33)));
    }
}
