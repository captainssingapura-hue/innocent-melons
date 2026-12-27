package melons.innocent.earth.studies.asia;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Place;

import java.util.List;
import java.util.stream.Stream;

/** The places the south of Arabia is checked by. */
record SouthArabianPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Jeddah", Place.Kind.TOWN, new Spot(21.54, 39.17)),
                new Place("Hodeidah", Place.Kind.TOWN, new Spot(14.8, 42.95)),
                new Place("Aden", Place.Kind.TOWN, new Spot(12.8, 45.02)),
                new Place("Yanbu", Place.Kind.TOWN, new Spot(24.09, 38.06)),
                new Place("Taif", Place.Kind.TOWN, new Spot(21.28, 40.42)),
                new Place("Abha", Place.Kind.TOWN, new Spot(18.22, 42.5)),
                new Place("Sanaa", Place.Kind.TOWN, new Spot(15.35, 44.2)),
                new Place("Taiz", Place.Kind.TOWN, new Spot(13.58, 44.02)),
                new Place("Medina", Place.Kind.TOWN, new Spot(24.47, 39.8)),
                new Place("Hail", Place.Kind.TOWN, new Spot(27.52, 41.69)),
                new Place("Bisha", Place.Kind.TOWN, new Spot(20, 42.6)),
                new Place("Najran", Place.Kind.TOWN, new Spot(17.57, 44.23)),
                new Place("Riyadh", Place.Kind.TOWN, new Spot(24.69, 46.72)),
                new Place("Buraydah", Place.Kind.TOWN, new Spot(26.33, 43.97)),
                new Place("Layla", Place.Kind.TOWN, new Spot(22.28, 46.73)),
                new Place("Kuwait", Place.Kind.TOWN, new Spot(29.35, 47.95)),
                new Place("Dammam", Place.Kind.TOWN, new Spot(26.42, 50.08)),
                new Place("Doha", Place.Kind.TOWN, new Spot(25.28, 51.5)),
                new Place("Hafar al-Batin", Place.Kind.TOWN, new Spot(28.43, 45.97)),
                new Place("Dubai", Place.Kind.TOWN, new Spot(25.2, 55.3)),
                new Place("Abu Dhabi", Place.Kind.TOWN, new Spot(24.42, 54.45)),
                new Place("Shaybah", Place.Kind.TOWN, new Spot(22.52, 53.96)),
                new Place("Sharurah", Place.Kind.TOWN, new Spot(17.47, 47.1)),
                new Place("Nizwa", Place.Kind.TOWN, new Spot(22.93, 57.53)),
                new Place("Fujairah", Place.Kind.TOWN, new Spot(25.13, 56.34)),
                new Place("Muscat", Place.Kind.TOWN, new Spot(23.6, 58.45)),
                new Place("Haima", Place.Kind.TOWN, new Spot(19.95, 56.28)),
                new Place("Duqm", Place.Kind.TOWN, new Spot(19.67, 57.7)),
                new Place("Seiyun", Place.Kind.TOWN, new Spot(15.94, 48.79)),
                new Place("Al Ghaydah", Place.Kind.TOWN, new Spot(16.21, 52.18)),
                new Place("Thumrait", Place.Kind.TOWN, new Spot(17.67, 54.03)),
                new Place("Hadibu", Place.Kind.TOWN, new Spot(12.64, 54)));
    }
}
