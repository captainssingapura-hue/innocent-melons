package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the mountains of Central Asia is checked by. */
record CentralAsianMountainsPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Garrygala", Place.Kind.TOWN, new Spot(38.44, 56.29)),
                new Place("Oskemen", Place.Kind.TOWN, new Spot(49.95, 82.62)),
                new Place("Ridder", Place.Kind.TOWN, new Spot(50.34, 83.51)),
                new Place("Katonkaragay", Place.Kind.TOWN, new Spot(49.17, 85.61)),
                new Place("Zaisan", Place.Kind.TOWN, new Spot(47.47, 84.87)),
                new Place("Kurchum", Place.Kind.TOWN, new Spot(48.57, 83.65)),
                new Place("Tekeli", Place.Kind.TOWN, new Spot(44.86, 78.76)),
                new Place("Karakol", Place.Kind.TOWN, new Spot(42.49, 78.39)),
                new Place("Cholpon-Ata", Place.Kind.TOWN, new Spot(42.65, 77.08)),
                new Place("Naryn", Place.Kind.TOWN, new Spot(41.43, 75.99)),
                new Place("At-Bashy", Place.Kind.TOWN, new Spot(41.17, 75.8)),
                new Place("Talas", Place.Kind.TOWN, new Spot(42.52, 72.24)),
                new Place("Toktogul", Place.Kind.TOWN, new Spot(41.87, 72.94)),
                new Place("Fergana", Place.Kind.TOWN, new Spot(40.39, 71.78)),
                new Place("Namangan", Place.Kind.TOWN, new Spot(41, 71.67)),
                new Place("Osh", Place.Kind.TOWN, new Spot(40.52, 72.8)),
                new Place("Khujand", Place.Kind.TOWN, new Spot(40.28, 69.63)),
                new Place("Ayni", Place.Kind.TOWN, new Spot(39.39, 68.54)),
                new Place("Batken", Place.Kind.TOWN, new Spot(40.06, 70.82)),
                new Place("Gulcha", Place.Kind.TOWN, new Spot(40.31, 73.44)),
                new Place("Dushanbe", Place.Kind.TOWN, new Spot(38.56, 68.77)),
                new Place("Termez", Place.Kind.TOWN, new Spot(37.23, 67.28)),
                new Place("Bokhtar", Place.Kind.TOWN, new Spot(37.84, 68.78)),
                new Place("Kulob", Place.Kind.TOWN, new Spot(37.91, 69.78)),
                new Place("Khorog", Place.Kind.TOWN, new Spot(37.49, 71.55)),
                new Place("Rushan", Place.Kind.TOWN, new Spot(37.95, 71.55)),
                new Place("Murghab", Place.Kind.TOWN, new Spot(38.17, 73.97)),
                new Place("Karakul", Place.Kind.TOWN, new Spot(39.01, 73.55)),
                new Place("Charyn, red clay cut into towers", Place.Kind.OTHER_PILLARS, new Spot(43.35, 79.08)),
                new Place("Kugitang caves", Place.Kind.OTHER_LIMESTONE, new Spot(37.85, 66.45)));
    }
}
