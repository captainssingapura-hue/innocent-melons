package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places Alaska is checked by. */
record AlaskanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Utqiagvik", Place.Kind.TOWN, new Spot(71.2, 203.3)),
                new Place("Deadhorse", Place.Kind.TOWN, new Spot(70.2, 211.5)),
                new Place("Umiat", Place.Kind.TOWN, new Spot(69.37, 207.86)),
                new Place("Anaktuvuk Pass", Place.Kind.TOWN, new Spot(68.14, 208.26)),
                new Place("Wiseman", Place.Kind.TOWN, new Spot(67.45, 209.9)),
                new Place("Fort Yukon", Place.Kind.TOWN, new Spot(66.56, 214.73)),
                new Place("Eagle rim", Place.Kind.TOWN, new Spot(64.6, 218.4)),
                new Place("Central rim", Place.Kind.TOWN, new Spot(65.4, 214.5)),
                new Place("Fairbanks", Place.Kind.TOWN, new Spot(64.8, 212.15)),
                new Place("Nenana", Place.Kind.TOWN, new Spot(64.5, 210.8)),
                new Place("Galena", Place.Kind.TOWN, new Spot(64.74, 203.1)),
                new Place("McGrath", Place.Kind.TOWN, new Spot(62.95, 204.4)),
                new Place("Sleetmute", Place.Kind.TOWN, new Spot(61.7, 202.83)),
                new Place("Nome", Place.Kind.TOWN, new Spot(64.51, 194.6)),
                new Place("Deering", Place.Kind.TOWN, new Spot(66.07, 197.3)),
                new Place("Bethel", Place.Kind.TOWN, new Spot(60.79, 198.2)),
                new Place("Emmonak", Place.Kind.TOWN, new Spot(62.77, 195.5)),
                new Place("Goodnews rim", Place.Kind.TOWN, new Spot(59.4, 198.9)),
                new Place("Levelock", Place.Kind.TOWN, new Spot(59.11, 203.2)),
                new Place("Dillingham", Place.Kind.TOWN, new Spot(59.05, 201.5)),
                new Place("Denali Park", Place.Kind.TOWN, new Spot(63.6, 210.4)),
                new Place("Talkeetna", Place.Kind.TOWN, new Spot(62.32, 209.9)),
                new Place("Glennallen", Place.Kind.TOWN, new Spot(62.11, 214.45)),
                new Place("Kenai flats", Place.Kind.TOWN, new Spot(60.6, 209.3)),
                new Place("Thompson Pass", Place.Kind.TOWN, new Spot(61.13, 214.3)),
                new Place("Kodiak", Place.Kind.TOWN, new Spot(57.79, 207.55)),
                new Place("Chignik lakes", Place.Kind.TOWN, new Spot(56.25, 201.25)),
                new Place("Unalaska", Place.Kind.TOWN, new Spot(53.86, 193.45)),
                new Place("Adak", Place.Kind.TOWN, new Spot(51.87, 183.36)),
                new Place("Savoonga", Place.Kind.TOWN, new Spot(63.69, 189.55)));
    }
}
