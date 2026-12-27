package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Japan is checked by. */
record JapanPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second(), third(), fourth()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Hakodate", Place.Kind.TOWN, new Spot(41.8, 140.75)),
                new Place("Kutchan", Place.Kind.TOWN, new Spot(42.9, 140.76)),
                new Place("Muroran", Place.Kind.TOWN, new Spot(42.35, 140.98)),
                new Place("Sapporo", Place.Kind.TOWN, new Spot(43.06, 141.4)),
                new Place("Iwamizawa", Place.Kind.TOWN, new Spot(43.2, 141.77)),
                new Place("Tomakomai", Place.Kind.TOWN, new Spot(42.64, 141.62)),
                new Place("Asahikawa", Place.Kind.TOWN, new Spot(43.77, 142.37)),
                new Place("Wakkanai", Place.Kind.TOWN, new Spot(45.4, 141.72)),
                new Place("Nayoro", Place.Kind.TOWN, new Spot(44.35, 142.46)),
                new Place("Furano", Place.Kind.TOWN, new Spot(43.34, 142.38)),
                new Place("Asahi peak", Place.Kind.TOWN, new Spot(43.66, 142.85)),
                new Place("Hidaka town", Place.Kind.TOWN, new Spot(42.87, 142.44)),
                new Place("Abashiri", Place.Kind.TOWN, new Spot(44.01, 144.25)),
                new Place("Kitami", Place.Kind.TOWN, new Spot(43.8, 143.9)),
                new Place("Teshikaga", Place.Kind.TOWN, new Spot(43.49, 144.46)),
                new Place("Obihiro", Place.Kind.TOWN, new Spot(42.92, 143.2)),
                new Place("Kushiro", Place.Kind.TOWN, new Spot(43, 144.4)),
                new Place("Nakashibetsu", Place.Kind.TOWN, new Spot(43.55, 144.97)),
                new Place("Nemuro", Place.Kind.TOWN, new Spot(43.33, 145.58)),
                new Place("Miyako", Place.Kind.TOWN, new Spot(39.64, 141.95)),
                new Place("Tono", Place.Kind.TOWN, new Spot(39.33, 141.53)),
                new Place("Kesennuma", Place.Kind.TOWN, new Spot(38.91, 141.57)),
                new Place("Morioka", Place.Kind.TOWN, new Spot(39.7, 141.15)),
                new Place("Sendai", Place.Kind.TOWN, new Spot(38.25, 140.9)),
                new Place("Hachinohe", Place.Kind.TOWN, new Spot(40.5, 141.49)),
                new Place("Furukawa", Place.Kind.TOWN, new Spot(38.57, 140.96)),
                new Place("Ichinoseki", Place.Kind.TOWN, new Spot(38.93, 141.12)),
                new Place("Iwaki", Place.Kind.TOWN, new Spot(37.05, 140.88)),
                new Place("Tamura", Place.Kind.TOWN, new Spot(37.44, 140.58)),
                new Place("Hanawa", Place.Kind.TOWN, new Spot(36.96, 140.41)),
                new Place("Koriyama", Place.Kind.TOWN, new Spot(37.4, 140.36)),
                new Place("Yamagata", Place.Kind.TOWN, new Spot(38.25, 140.34)),
                new Place("Yokote", Place.Kind.TOWN, new Spot(39.31, 140.57)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Aizuwakamatsu", Place.Kind.TOWN, new Spot(37.49, 139.93)),
                new Place("Fukushima", Place.Kind.TOWN, new Spot(37.76, 140.47)),
                new Place("Towada lake shore", Place.Kind.TOWN, new Spot(40.5, 140.97)),
                new Place("Akita", Place.Kind.TOWN, new Spot(39.72, 140.12)),
                new Place("Hirosaki", Place.Kind.TOWN, new Spot(40.6, 140.46)),
                new Place("Sakata", Place.Kind.TOWN, new Spot(38.91, 139.84)),
                new Place("Odate", Place.Kind.TOWN, new Spot(40.27, 140.56)),
                new Place("Oguni", Place.Kind.TOWN, new Spot(38.06, 139.74)),
                new Place("Niigata", Place.Kind.TOWN, new Spot(37.9, 139.03)),
                new Place("Nagaoka", Place.Kind.TOWN, new Spot(37.45, 138.84)),
                new Place("Joetsu", Place.Kind.TOWN, new Spot(37.13, 138.24)),
                new Place("Sado", Place.Kind.TOWN, new Spot(38.02, 138.37)),
                new Place("Minakami", Place.Kind.TOWN, new Spot(36.77, 138.97)),
                new Place("Tadami", Place.Kind.TOWN, new Spot(37.35, 139.32)),
                new Place("Nikko", Place.Kind.TOWN, new Spot(36.75, 139.6)),
                new Place("Kusatsu", Place.Kind.TOWN, new Spot(36.62, 138.6)),
                new Place("Tokyo", Place.Kind.TOWN, new Spot(35.69, 139.76)),
                new Place("Maebashi", Place.Kind.TOWN, new Spot(36.38, 139.07)),
                new Place("Utsunomiya", Place.Kind.TOWN, new Spot(36.56, 139.88)),
                new Place("Mito", Place.Kind.TOWN, new Spot(36.37, 140.46)),
                new Place("Choshi", Place.Kind.TOWN, new Spot(35.73, 140.82)),
                new Place("Tateyama", Place.Kind.TOWN, new Spot(34.99, 139.86)),
                new Place("Nagano", Place.Kind.TOWN, new Spot(36.65, 138.19)),
                new Place("Matsumoto", Place.Kind.TOWN, new Spot(36.24, 137.98)),
                new Place("Kofu", Place.Kind.TOWN, new Spot(35.66, 138.57)),
                new Place("Suwa", Place.Kind.TOWN, new Spot(36.04, 138.11)),
                new Place("Fuji town", Place.Kind.TOWN, new Spot(35.16, 138.68)),
                new Place("Chichibu", Place.Kind.TOWN, new Spot(35.99, 139.08)),
                new Place("Shimoda", Place.Kind.TOWN, new Spot(34.68, 138.94)),
                new Place("Takayama", Place.Kind.TOWN, new Spot(36.15, 137.25)),
                new Place("Kamikochi", Place.Kind.TOWN, new Spot(36.25, 137.63)),
                new Place("Gujo", Place.Kind.TOWN, new Spot(35.75, 136.96)),
                new Place("Shirakawa", Place.Kind.TOWN, new Spot(36.26, 136.9)));
    }

    private List<Place> third() {
        return List.of(
                new Place("Iida", Place.Kind.TOWN, new Spot(35.51, 137.82)),
                new Place("Kiso-Fukushima", Place.Kind.TOWN, new Spot(35.84, 137.69)),
                new Place("Ikawa", Place.Kind.TOWN, new Spot(35.22, 138.24)),
                new Place("Toyama", Place.Kind.TOWN, new Spot(36.7, 137.21)),
                new Place("Kanazawa", Place.Kind.TOWN, new Spot(36.57, 136.65)),
                new Place("Fukui", Place.Kind.TOWN, new Spot(36.06, 136.22)),
                new Place("Wajima", Place.Kind.TOWN, new Spot(37.39, 136.9)),
                new Place("Nagoya", Place.Kind.TOWN, new Spot(35.17, 136.9)),
                new Place("Gifu", Place.Kind.TOWN, new Spot(35.41, 136.76)),
                new Place("Hamamatsu", Place.Kind.TOWN, new Spot(34.71, 137.72)),
                new Place("Tsu", Place.Kind.TOWN, new Spot(34.72, 136.5)),
                new Place("Shizuoka", Place.Kind.TOWN, new Spot(34.98, 138.38)),
                new Place("Owase", Place.Kind.TOWN, new Spot(34.07, 136.19)),
                new Place("Shingu", Place.Kind.TOWN, new Spot(33.73, 135.99)),
                new Place("Koya", Place.Kind.TOWN, new Spot(34.21, 135.59)),
                new Place("Osaka", Place.Kind.TOWN, new Spot(34.68, 135.51)),
                new Place("Kyoto", Place.Kind.TOWN, new Spot(35, 135.77)),
                new Place("Nara", Place.Kind.TOWN, new Spot(34.68, 135.83)),
                new Place("Hikone", Place.Kind.TOWN, new Spot(35.27, 136.25)),
                new Place("Kobe", Place.Kind.TOWN, new Spot(34.7, 135.2)),
                new Place("Matsue", Place.Kind.TOWN, new Spot(35.46, 133.05)),
                new Place("Tottori", Place.Kind.TOWN, new Spot(35.5, 134.23)),
                new Place("Tsuyama", Place.Kind.TOWN, new Spot(35.07, 134)),
                new Place("Miyoshi", Place.Kind.TOWN, new Spot(34.81, 132.85)),
                new Place("Maizuru", Place.Kind.TOWN, new Spot(35.47, 135.38)),
                new Place("Hagi", Place.Kind.TOWN, new Spot(34.4, 131.4)),
                new Place("Akiyoshidai", Place.Kind.TOWN, new Spot(34.24, 131.3)),
                new Place("Okayama", Place.Kind.TOWN, new Spot(34.66, 133.92)),
                new Place("Hiroshima", Place.Kind.TOWN, new Spot(34.39, 132.46)),
                new Place("Takamatsu", Place.Kind.TOWN, new Spot(34.33, 134.04)),
                new Place("Matsuyama", Place.Kind.TOWN, new Spot(33.84, 132.77)),
                new Place("Himeji", Place.Kind.TOWN, new Spot(34.82, 134.69)),
                new Place("Tokushima", Place.Kind.TOWN, new Spot(34.08, 134.54)));
    }

    private List<Place> fourth() {
        return List.of(
                new Place("Kochi", Place.Kind.TOWN, new Spot(33.56, 133.54)),
                new Place("Uwajima", Place.Kind.TOWN, new Spot(33.22, 132.57)),
                new Place("Muroto", Place.Kind.TOWN, new Spot(33.3, 134.16)),
                new Place("Kumakogen", Place.Kind.TOWN, new Spot(33.66, 132.9)),
                new Place("Fukuoka", Place.Kind.TOWN, new Spot(33.59, 130.4)),
                new Place("Saga", Place.Kind.TOWN, new Spot(33.26, 130.3)),
                new Place("Nagasaki", Place.Kind.TOWN, new Spot(32.76, 129.88)),
                new Place("Tsushima", Place.Kind.TOWN, new Spot(34.2, 129.29)),
                new Place("Kumamoto", Place.Kind.TOWN, new Spot(32.8, 130.72)),
                new Place("Aso", Place.Kind.TOWN, new Spot(32.95, 131.12)),
                new Place("Oita", Place.Kind.TOWN, new Spot(33.23, 131.6)),
                new Place("Hitoyoshi", Place.Kind.TOWN, new Spot(32.21, 130.76)),
                new Place("Shiiba", Place.Kind.TOWN, new Spot(32.47, 131.15)),
                new Place("Nobeoka", Place.Kind.TOWN, new Spot(32.58, 131.66)),
                new Place("Saiki", Place.Kind.TOWN, new Spot(32.96, 131.88)),
                new Place("Kagoshima", Place.Kind.TOWN, new Spot(31.6, 130.55)),
                new Place("Miyazaki", Place.Kind.TOWN, new Spot(31.92, 131.41)),
                new Place("Miyakonojo", Place.Kind.TOWN, new Spot(31.72, 131.06)),
                new Place("Yakushima", Place.Kind.TOWN, new Spot(30.35, 130.5)),
                new Place("Naha", Place.Kind.TOWN, new Spot(26.22, 127.7)),
                new Place("Nago", Place.Kind.TOWN, new Spot(26.6, 128)),
                new Place("Amami", Place.Kind.TOWN, new Spot(28.36, 129.48)),
                new Place("Ishigaki", Place.Kind.TOWN, new Spot(24.42, 124.2)),
                new Place("Hachijo", Place.Kind.TOWN, new Spot(33.11, 139.79)),
                new Place("Akiyoshidai, cone karst", Place.Kind.OTHER_LIMESTONE, new Spot(34.25, 131.31)),
                new Place("Takachiho gorge, columns of ash rock", Place.Kind.OTHER_PILLARS, new Spot(32.7, 131.3)),
                new Place("Sounkyo, columns of ash rock", Place.Kind.OTHER_PILLARS, new Spot(43.73, 142.95)),
                new Place("Tojinbo, columns of lava", Place.Kind.OTHER_PILLARS, new Spot(36.24, 136.13)));
    }
}
