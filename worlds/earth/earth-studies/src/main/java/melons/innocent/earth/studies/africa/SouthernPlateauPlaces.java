package melons.innocent.earth.studies.africa;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the lands south of the Cunene and the Limpopo is checked by. */
record SouthernPlateauPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Swakopmund", Place.Kind.TOWN, new Spot(-22.67, 14.55)),
                new Place("Luderitz", Place.Kind.TOWN, new Spot(-26.62, 15.2)),
                new Place("Sossusvlei", Place.Kind.TOWN, new Spot(-24.75, 15.35)),
                new Place("Windhoek", Place.Kind.TOWN, new Spot(-22.56, 17.08)),
                new Place("Keetmanshoop", Place.Kind.TOWN, new Spot(-26.58, 18.13)),
                new Place("Ondangwa", Place.Kind.TOWN, new Spot(-17.91, 15.98)),
                new Place("Maun", Place.Kind.TOWN, new Spot(-19.98, 23.42)),
                new Place("Nata", Place.Kind.TOWN, new Spot(-20.21, 26.18)),
                new Place("Ghanzi", Place.Kind.TOWN, new Spot(-21.7, 21.65)),
                new Place("Tshabong", Place.Kind.TOWN, new Spot(-26.03, 22.4)),
                new Place("Upington rim", Place.Kind.TOWN, new Spot(-27.9, 21.2)),
                new Place("Messina", Place.Kind.TOWN, new Spot(-22.35, 30.04)),
                new Place("Francistown rim", Place.Kind.TOWN, new Spot(-21.95, 27.6)),
                new Place("Skukuza", Place.Kind.TOWN, new Spot(-24.99, 31.59)),
                new Place("Polokwane", Place.Kind.TOWN, new Spot(-23.9, 29.45)),
                new Place("Thabazimbi", Place.Kind.TOWN, new Spot(-24.59, 27.41)),
                new Place("Johannesburg", Place.Kind.TOWN, new Spot(-26.2, 28.05)),
                new Place("Bloemfontein", Place.Kind.TOWN, new Spot(-29.12, 26.22)),
                new Place("Kroonstad", Place.Kind.TOWN, new Spot(-27.65, 27.23)),
                new Place("Mokhotlong", Place.Kind.TOWN, new Spot(-29.29, 29.05)),
                new Place("Thaba-Tseka", Place.Kind.TOWN, new Spot(-29.52, 28.6)),
                new Place("Pietermaritzburg", Place.Kind.TOWN, new Spot(-29.6, 30.38)),
                new Place("Mthatha", Place.Kind.TOWN, new Spot(-31.59, 28.78)),
                new Place("Dundee", Place.Kind.TOWN, new Spot(-28.17, 30.23)),
                new Place("Mbabane rim", Place.Kind.TOWN, new Spot(-26.9, 30.9)),
                new Place("De Aar", Place.Kind.TOWN, new Spot(-30.65, 24.01)),
                new Place("Calvinia rim", Place.Kind.TOWN, new Spot(-31.3, 19.9)),
                new Place("Kimberley", Place.Kind.TOWN, new Spot(-28.74, 24.4)),
                new Place("Beaufort West", Place.Kind.TOWN, new Spot(-32.36, 22.58)),
                new Place("Graaff-Reinet", Place.Kind.TOWN, new Spot(-32.25, 24.53)),
                new Place("Cape Town", Place.Kind.TOWN, new Spot(-33.93, 18.6)),
                new Place("Oudtshoorn", Place.Kind.TOWN, new Spot(-33.6, 22.2)),
                new Place("Gqeberha", Place.Kind.TOWN, new Spot(-33.9, 25.55)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Port Nolloth", Place.Kind.TOWN, new Spot(-29.25, 16.9)),
                new Place("Garies", Place.Kind.TOWN, new Spot(-30.57, 17.98)),
                new Place("Vingerklip", Place.Kind.OTHER_PILLARS, new Spot(-20.4, 15.45)),
                new Place("Spitzkoppe", Place.Kind.OTHER_PILLARS, new Spot(-21.83, 15.2)),
                new Place("Valley of Desolation", Place.Kind.OTHER_PILLARS, new Spot(-32.27, 24.49)));
    }
}
