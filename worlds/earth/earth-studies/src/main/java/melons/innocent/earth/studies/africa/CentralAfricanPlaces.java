package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Central Africa is checked by. */
record CentralAfricanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Bamenda", Place.Kind.TOWN, new Spot(5.96, 10.16)),
                new Place("Bafoussam", Place.Kind.TOWN, new Spot(5.48, 10.42)),
                new Place("Malabo", Place.Kind.TOWN, new Spot(3.7, 8.75)),
                new Place("Ngaoundere", Place.Kind.TOWN, new Spot(7.32, 13.58)),
                new Place("Meiganga", Place.Kind.TOWN, new Spot(6.52, 14.29)),
                new Place("Garoua", Place.Kind.TOWN, new Spot(9.3, 13.4)),
                new Place("N'Djamena", Place.Kind.TOWN, new Spot(12.11, 15.05)),
                new Place("Moundou", Place.Kind.TOWN, new Spot(8.6, 16.1)),
                new Place("Bongor", Place.Kind.TOWN, new Spot(10.28, 15.4)),
                new Place("Mongo", Place.Kind.TOWN, new Spot(12.18, 18.69)),
                new Place("Abeche", Place.Kind.TOWN, new Spot(13.83, 20.83)),
                new Place("Am Timan", Place.Kind.TOWN, new Spot(11.03, 20.28)),
                new Place("Bossangoa", Place.Kind.TOWN, new Spot(6.49, 17.45)),
                new Place("Bambari", Place.Kind.TOWN, new Spot(5.77, 20.67)),
                new Place("Ndele", Place.Kind.TOWN, new Spot(8.41, 20.65)),
                new Place("Yaounde", Place.Kind.TOWN, new Spot(3.87, 11.52)),
                new Place("Bertoua", Place.Kind.TOWN, new Spot(4.58, 13.68)),
                new Place("Libreville", Place.Kind.TOWN, new Spot(0.42, 9.5)),
                new Place("Pointe-Noire", Place.Kind.TOWN, new Spot(-4.78, 11.9)),
                new Place("Mayumba", Place.Kind.TOWN, new Spot(-3.4, 10.7)),
                new Place("Franceville", Place.Kind.TOWN, new Spot(-1.63, 13.58)),
                new Place("Dolisie", Place.Kind.TOWN, new Spot(-4.2, 12.67)),
                new Place("Matadi", Place.Kind.TOWN, new Spot(-5.6, 13.6)),
                new Place("Djambala", Place.Kind.TOWN, new Spot(-2.54, 14.75)),
                new Place("Mbandaka", Place.Kind.TOWN, new Spot(0.05, 18.26)),
                new Place("Lisala", Place.Kind.TOWN, new Spot(2.15, 21.51)),
                new Place("Ouesso", Place.Kind.TOWN, new Spot(1.61, 16.2)),
                new Place("Isiro", Place.Kind.TOWN, new Spot(2.77, 27.62)),
                new Place("Buta", Place.Kind.TOWN, new Spot(2.79, 24.73)),
                new Place("Kindu", Place.Kind.TOWN, new Spot(-2.95, 25.93)),
                new Place("Lubutu", Place.Kind.TOWN, new Spot(-0.75, 26.58)),
                new Place("Kananga", Place.Kind.TOWN, new Spot(-5.9, 22.42)),
                new Place("Mbuji-Mayi", Place.Kind.TOWN, new Spot(-6.13, 23.6)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Kenge", Place.Kind.TOWN, new Spot(-4.8, 17.04)),
                new Place("Bandundu", Place.Kind.TOWN, new Spot(-3.32, 17.37)),
                new Place("Kinshasa", Place.Kind.TOWN, new Spot(-4.4, 15.6)),
                new Place("Trindade", Place.Kind.TOWN, new Spot(0.3, 6.67)),
                new Place("Rhumsiki", Place.Kind.OTHER_PILLARS, new Spot(10.52, 13.62)),
                new Place("Sao Tome", Place.Kind.OTHER_PILLARS, new Spot(0.12, 6.57)));
    }
}
