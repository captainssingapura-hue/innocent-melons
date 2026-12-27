package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places New Guinea is checked by. */
record NewGuineaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Anggi", Place.Kind.TOWN, new Spot(-1.38, 133.9)),
                new Place("Manokwari", Place.Kind.TOWN, new Spot(-0.86, 134.05)),
                new Place("Senopi", Place.Kind.TOWN, new Spot(-0.8, 132.97)),
                new Place("Waisai", Place.Kind.TOWN, new Spot(-0.42, 130.82)),
                new Place("Bintuni", Place.Kind.TOWN, new Spot(-2.12, 133.52)),
                new Place("Fakfak", Place.Kind.TOWN, new Spot(-2.92, 132.3)),
                new Place("Teminabuan", Place.Kind.TOWN, new Spot(-1.45, 132.02)),
                new Place("Wamena", Place.Kind.TOWN, new Spot(-4.1, 138.94)),
                new Place("Enarotali", Place.Kind.TOWN, new Spot(-3.92, 136.37)),
                new Place("Oksibil", Place.Kind.TOWN, new Spot(-4.9, 140.63)),
                new Place("Telefomin", Place.Kind.TOWN, new Spot(-5.13, 141.63)),
                new Place("Mount Hagen", Place.Kind.TOWN, new Spot(-5.86, 144.22)),
                new Place("Goroka", Place.Kind.TOWN, new Spot(-6.08, 145.39)),
                new Place("Mendi", Place.Kind.TOWN, new Spot(-6.15, 143.66)),
                new Place("Tari", Place.Kind.TOWN, new Spot(-5.85, 142.95)),
                new Place("Kainantu", Place.Kind.TOWN, new Spot(-6.29, 145.86)),
                new Place("Timika", Place.Kind.TOWN, new Spot(-4.55, 136.89)),
                new Place("Agats", Place.Kind.TOWN, new Spot(-5.54, 138.14)),
                new Place("Kiunga", Place.Kind.TOWN, new Spot(-6.12, 141.3)),
                new Place("Kikori", Place.Kind.TOWN, new Spot(-7.41, 144.25)),
                new Place("Tanah Merah", Place.Kind.TOWN, new Spot(-6.1, 140.3)),
                new Place("Merauke", Place.Kind.TOWN, new Spot(-8.49, 140.41)),
                new Place("Morehead", Place.Kind.TOWN, new Spot(-8.71, 141.64)),
                new Place("Daru", Place.Kind.TOWN, new Spot(-9.075, 143.192)),
                new Place("Ambunti", Place.Kind.TOWN, new Spot(-4.22, 142.82)),
                new Place("Angoram", Place.Kind.TOWN, new Spot(-4.06, 144.07)),
                new Place("Kasonaweja", Place.Kind.TOWN, new Spot(-2.3, 138.05)),
                new Place("Lae", Place.Kind.TOWN, new Spot(-6.7, 146.98)),
                new Place("Dekai", Place.Kind.TOWN, new Spot(-4.87, 139.48)),
                new Place("Jayapura", Place.Kind.TOWN, new Spot(-2.56, 140.69)),
                new Place("Lumi", Place.Kind.TOWN, new Spot(-3.48, 142.04)),
                new Place("Madang", Place.Kind.TOWN, new Spot(-5.21, 145.78)),
                new Place("Wewak", Place.Kind.TOWN, new Spot(-3.57, 143.65)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Finschhafen", Place.Kind.TOWN, new Spot(-6.6, 147.84)),
                new Place("Saidor", Place.Kind.TOWN, new Spot(-5.625, 146.458)),
                new Place("Port Moresby", Place.Kind.TOWN, new Spot(-9.45, 147.18)),
                new Place("Popondetta", Place.Kind.TOWN, new Spot(-8.77, 148.23)),
                new Place("Wau", Place.Kind.TOWN, new Spot(-7.34, 146.71)),
                new Place("Alotau", Place.Kind.TOWN, new Spot(-10.308, 150.458)),
                new Place("Esaala", Place.Kind.TOWN, new Spot(-9.75, 150.8)),
                new Place("Bwagaoia", Place.Kind.TOWN, new Spot(-10.675, 152.842)),
                new Place("Kimbe", Place.Kind.TOWN, new Spot(-5.56, 150.15)),
                new Place("Rabaul", Place.Kind.TOWN, new Spot(-4.208, 152.158)),
                new Place("Kavieng", Place.Kind.TOWN, new Spot(-2.58, 150.81)),
                new Place("Namatanai", Place.Kind.TOWN, new Spot(-3.67, 152.43)),
                new Place("Lorengau", Place.Kind.TOWN, new Spot(-2.04, 147.27)),
                new Place("Biak", Place.Kind.TOWN, new Spot(-1.17, 136.07)),
                new Place("Serui", Place.Kind.TOWN, new Spot(-1.87, 136.24)),
                new Place("Dobo", Place.Kind.TOWN, new Spot(-5.78, 134.22)),
                new Place("Wayag, Raja Ampat", Place.Kind.LIMESTONE_TOWERS, new Spot(0.17, 130.03)),
                new Place("Kaijende, spires of limestone", Place.Kind.LIMESTONE_TOWERS, new Spot(-5.5, 143.05)),
                new Place("Huon, steps of old reef", Place.Kind.OTHER_LIMESTONE, new Spot(-6.15, 147.6)));
    }
}
