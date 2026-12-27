package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places New Zealand is checked by. */
record NewZealandPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Auckland", Place.Kind.TOWN, new Spot(-36.88, 174.76)),
                new Place("Whangarei", Place.Kind.TOWN, new Spot(-35.72, 174.32)),
                new Place("Kaitaia", Place.Kind.TOWN, new Spot(-35.11, 173.26)),
                new Place("Dargaville", Place.Kind.TOWN, new Spot(-35.94, 173.87)),
                new Place("Hamilton", Place.Kind.TOWN, new Spot(-37.79, 175.28)),
                new Place("Paeroa", Place.Kind.TOWN, new Spot(-37.38, 175.67)),
                new Place("Raglan", Place.Kind.TOWN, new Spot(-37.81, 174.88)),
                new Place("Whitianga", Place.Kind.TOWN, new Spot(-36.84, 175.69)),
                new Place("Waihi", Place.Kind.TOWN, new Spot(-37.39, 175.84)),
                new Place("Taupo", Place.Kind.TOWN, new Spot(-38.69, 176.09)),
                new Place("Rotorua", Place.Kind.TOWN, new Spot(-38.15, 176.24)),
                new Place("Tauranga", Place.Kind.TOWN, new Spot(-37.7, 176.15)),
                new Place("Ruapehu", Place.Kind.TOWN, new Spot(-39.28, 175.57)),
                new Place("Te Kuiti", Place.Kind.TOWN, new Spot(-38.33, 175.17)),
                new Place("Taumarunui", Place.Kind.TOWN, new Spot(-38.88, 175.26)),
                new Place("Whangamomona", Place.Kind.TOWN, new Spot(-39.14, 174.74)),
                new Place("Stratford", Place.Kind.TOWN, new Spot(-39.34, 174.28)),
                new Place("New Plymouth", Place.Kind.TOWN, new Spot(-39.07, 174.09)),
                new Place("Hawera", Place.Kind.TOWN, new Spot(-39.59, 174.28)),
                new Place("Palmerston North", Place.Kind.TOWN, new Spot(-40.36, 175.61)),
                new Place("Marton", Place.Kind.TOWN, new Spot(-40.07, 175.38)),
                new Place("Levin", Place.Kind.TOWN, new Spot(-40.62, 175.28)),
                new Place("Ruatahuna", Place.Kind.TOWN, new Spot(-38.63, 176.96)),
                new Place("Wellington", Place.Kind.TOWN, new Spot(-41.29, 174.77)),
                new Place("Gisborne", Place.Kind.TOWN, new Spot(-38.66, 178)),
                new Place("Hastings", Place.Kind.TOWN, new Spot(-39.64, 176.84)),
                new Place("Masterton", Place.Kind.TOWN, new Spot(-40.95, 175.66)),
                new Place("Porangahau", Place.Kind.TOWN, new Spot(-40.3, 176.62)),
                new Place("Nelson", Place.Kind.TOWN, new Spot(-41.29, 173.26)),
                new Place("Blenheim", Place.Kind.TOWN, new Spot(-41.52, 173.95)),
                new Place("Murchison", Place.Kind.TOWN, new Spot(-41.8, 172.33)),
                new Place("Kaikoura", Place.Kind.TOWN, new Spot(-42.39, 173.67)),
                new Place("Takaka", Place.Kind.TOWN, new Spot(-40.86, 172.81)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Hokitika", Place.Kind.TOWN, new Spot(-42.72, 170.98)),
                new Place("Greymouth", Place.Kind.TOWN, new Spot(-42.46, 171.21)),
                new Place("Westport", Place.Kind.TOWN, new Spot(-41.77, 171.61)),
                new Place("Mount Cook", Place.Kind.TOWN, new Spot(-43.6, 170.14)),
                new Place("Arthurs Pass", Place.Kind.TOWN, new Spot(-42.94, 171.56)),
                new Place("Glenorchy", Place.Kind.TOWN, new Spot(-44.85, 168.38)),
                new Place("Milford Sound", Place.Kind.TOWN, new Spot(-44.67, 167.93)),
                new Place("Doubtful Sound", Place.Kind.TOWN, new Spot(-45.46, 167.16)),
                new Place("Christchurch", Place.Kind.TOWN, new Spot(-43.53, 172.6)),
                new Place("Ashburton", Place.Kind.TOWN, new Spot(-43.9, 171.75)),
                new Place("Timaru", Place.Kind.TOWN, new Spot(-44.4, 171.23)),
                new Place("Rangiora", Place.Kind.TOWN, new Spot(-43.3, 172.59)),
                new Place("Akaroa", Place.Kind.TOWN, new Spot(-43.8, 172.97)),
                new Place("Twizel", Place.Kind.TOWN, new Spot(-44.26, 170.1)),
                new Place("Alexandra", Place.Kind.TOWN, new Spot(-45.25, 169.38)),
                new Place("Tekapo", Place.Kind.TOWN, new Spot(-44.01, 170.48)),
                new Place("Dunedin", Place.Kind.TOWN, new Spot(-45.87, 170.48)),
                new Place("Oamaru", Place.Kind.TOWN, new Spot(-45.09, 170.96)),
                new Place("Balclutha", Place.Kind.TOWN, new Spot(-46.24, 169.74)),
                new Place("Invercargill", Place.Kind.TOWN, new Spot(-46.4, 168.36)),
                new Place("Gore", Place.Kind.TOWN, new Spot(-46.1, 168.93)),
                new Place("Lumsden", Place.Kind.TOWN, new Spot(-45.74, 168.44)),
                new Place("Oban", Place.Kind.TOWN, new Spot(-46.9, 168.11)),
                new Place("Waitangi", Place.Kind.TOWN, new Spot(-43.958, 183.442)),
                new Place("Punakaiki, limestone in layers", Place.Kind.OTHER_LIMESTONE, new Spot(-42.11, 171.34)),
                new Place("Waitomo caves", Place.Kind.OTHER_LIMESTONE, new Spot(-38.26, 175.1)),
                new Place("Castle Hill, blocks of limestone", Place.Kind.OTHER_LIMESTONE, new Spot(-43.23, 171.72)),
                new Place("Putangirua, pillars of gravel", Place.Kind.OTHER_PILLARS, new Spot(-41.45, 175.23)));
    }
}
