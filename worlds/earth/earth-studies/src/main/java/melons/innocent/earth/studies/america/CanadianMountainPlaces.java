package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the mountains of western Canada is checked by. */
record CanadianMountainPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Juneau", Place.Kind.TOWN, new Spot(58.38, -134.5)),
                new Place("Whistler", Place.Kind.TOWN, new Spot(50.12, -122.95)),
                new Place("Haines Junction rim", Place.Kind.TOWN, new Spot(60.6, -138.3)),
                new Place("Tofino", Place.Kind.TOWN, new Spot(49.13, -125.85)),
                new Place("Hydaburg", Place.Kind.TOWN, new Spot(55.2, -132.75)),
                new Place("Port Hardy", Place.Kind.TOWN, new Spot(50.7, -127.45)),
                new Place("Prince George", Place.Kind.TOWN, new Spot(53.92, -122.75)),
                new Place("Kamloops", Place.Kind.TOWN, new Spot(50.67, -120.33)),
                new Place("Williams Lake", Place.Kind.TOWN, new Spot(52.13, -122.14)),
                new Place("Revelstoke", Place.Kind.TOWN, new Spot(51, -118.2)),
                new Place("Nelson", Place.Kind.TOWN, new Spot(49.49, -117.29)),
                new Place("Dease Lake", Place.Kind.TOWN, new Spot(58.44, -130.03)),
                new Place("Hazelton", Place.Kind.TOWN, new Spot(55.3, -127.65)),
                new Place("Banff", Place.Kind.TOWN, new Spot(51.18, -115.57)),
                new Place("Jasper", Place.Kind.TOWN, new Spot(52.87, -118.08)),
                new Place("Whitehorse", Place.Kind.TOWN, new Spot(60.75, -135.1)),
                new Place("Dawson", Place.Kind.TOWN, new Spot(64.06, -139.4)),
                new Place("Mayo", Place.Kind.TOWN, new Spot(63.59, -135.9)),
                new Place("Macmillan Pass", Place.Kind.TOWN, new Spot(63.24, -130.03)),
                new Place("Old Crow", Place.Kind.TOWN, new Spot(67.57, -139.83)));
    }
}
