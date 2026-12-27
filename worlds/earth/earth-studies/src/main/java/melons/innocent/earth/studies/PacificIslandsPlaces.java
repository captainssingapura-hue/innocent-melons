package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places the islands of the Pacific is checked by. */
record PacificIslandsPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Melekeok", Place.Kind.TOWN, new Spot(7.5, 134.62)),
                new Place("Colonia Yap", Place.Kind.TOWN, new Spot(9.52, 138.12)),
                new Place("Hagatna", Place.Kind.TOWN, new Spot(13.47, 144.75)),
                new Place("Saipan", Place.Kind.TOWN, new Spot(15.19, 145.74)),
                new Place("Palikir", Place.Kind.TOWN, new Spot(6.92, 158.16)),
                new Place("Tofol", Place.Kind.TOWN, new Spot(5.33, 163)),
                new Place("Arawa", Place.Kind.TOWN, new Spot(-6.22, 155.55)),
                new Place("Gizo", Place.Kind.TOWN, new Spot(-8.108, 156.842)),
                new Place("Buala", Place.Kind.TOWN, new Spot(-8.15, 159.58)),
                new Place("Honiara", Place.Kind.TOWN, new Spot(-9.45, 159.96)),
                new Place("Auki", Place.Kind.TOWN, new Spot(-8.77, 160.71)),
                new Place("Kirakira", Place.Kind.TOWN, new Spot(-10.46, 161.92)),
                new Place("Lata", Place.Kind.TOWN, new Spot(-10.73, 165.82)),
                new Place("Tigoa", Place.Kind.TOWN, new Spot(-11.642, 160.092)),
                new Place("Port Vila", Place.Kind.TOWN, new Spot(-17.74, 168.32)),
                new Place("Luganville", Place.Kind.TOWN, new Spot(-15.51, 167.17)),
                new Place("Isangel", Place.Kind.TOWN, new Spot(-19.54, 169.28)),
                new Place("Noumea", Place.Kind.TOWN, new Spot(-22.26, 166.45)),
                new Place("Kone", Place.Kind.TOWN, new Spot(-21.06, 164.86)),
                new Place("Hienghene", Place.Kind.TOWN, new Spot(-20.7, 164.93)),
                new Place("We Lifou", Place.Kind.TOWN, new Spot(-20.92, 167.25)),
                new Place("Tadine", Place.Kind.TOWN, new Spot(-21.55, 167.88)),
                new Place("Suva", Place.Kind.TOWN, new Spot(-18.12, 178.44)),
                new Place("Nadi", Place.Kind.TOWN, new Spot(-17.8, 177.42)),
                new Place("Labasa", Place.Kind.TOWN, new Spot(-16.43, 179.37)),
                new Place("Nuku'alofa", Place.Kind.TOWN, new Spot(-21.15, 184.8)),
                new Place("Neiafu", Place.Kind.TOWN, new Spot(-18.65, 186.02)),
                new Place("Apia", Place.Kind.TOWN, new Spot(-13.85, 188.24)),
                new Place("Pago Pago", Place.Kind.TOWN, new Spot(-14.28, 189.3)),
                new Place("Hilo", Place.Kind.TOWN, new Spot(19.71, 204.91)),
                new Place("Kahului", Place.Kind.TOWN, new Spot(20.88, 203.53)),
                new Place("Kona", Place.Kind.TOWN, new Spot(19.64, 204.01)),
                new Place("Honolulu", Place.Kind.TOWN, new Spot(21.32, 202.15)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Lihue", Place.Kind.TOWN, new Spot(21.98, 200.64)),
                new Place("Taiohae", Place.Kind.TOWN, new Spot(-8.91, 219.9)),
                new Place("Atuona", Place.Kind.TOWN, new Spot(-9.79, 220.96)),
                new Place("Papeete", Place.Kind.TOWN, new Spot(-17.56, 210.44)),
                new Place("Uturoa", Place.Kind.TOWN, new Spot(-16.74, 208.56)),
                new Place("Avarua", Place.Kind.TOWN, new Spot(-21.21, 200.22)),
                new Place("Tubuai", Place.Kind.TOWN, new Spot(-23.37, 210.52)),
                new Place("Rock Islands of Palau", Place.Kind.LIMESTONE_TOWERS, new Spot(7.25, 134.4)),
                new Place("Hienghene, black limestone", Place.Kind.LIMESTONE_TOWERS, new Spot(-20.69, 164.96)),
                new Place("Vavau", Place.Kind.OTHER_LIMESTONE, new Spot(-18.68, 185.97)));
    }
}
