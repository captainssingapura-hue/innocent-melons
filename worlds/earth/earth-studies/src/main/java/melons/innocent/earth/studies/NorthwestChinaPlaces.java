package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Northwest China is checked by. */
record NorthwestChinaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Bayan Haote", Place.Kind.TOWN, new Spot(38.84, 105.67)),
                new Place("Ejin", Place.Kind.TOWN, new Spot(41.97, 101.07)),
                new Place("Badain Jaran town", Place.Kind.TOWN, new Spot(39.21, 101.68)),
                new Place("Wuwei", Place.Kind.TOWN, new Spot(37.93, 102.64)),
                new Place("Zhangye", Place.Kind.TOWN, new Spot(38.93, 100.45)),
                new Place("Jiuquan", Place.Kind.TOWN, new Spot(39.74, 98.5)),
                new Place("Dunhuang", Place.Kind.TOWN, new Spot(40.14, 94.66)),
                new Place("Guazhou", Place.Kind.TOWN, new Spot(40.52, 95.78)),
                new Place("Yumen", Place.Kind.TOWN, new Spot(40.29, 97.04)),
                new Place("Jinchang", Place.Kind.TOWN, new Spot(38.52, 102.19)),
                new Place("Minqin", Place.Kind.TOWN, new Spot(38.62, 103.09)),
                new Place("Mazongshan", Place.Kind.TOWN, new Spot(41.8, 97.03)),
                new Place("Liuyuan", Place.Kind.TOWN, new Spot(41.05, 95.4)),
                new Place("Turpan", Place.Kind.TOWN, new Spot(42.95, 89.19)),
                new Place("Toksun", Place.Kind.TOWN, new Spot(42.79, 88.65)),
                new Place("Shanshan", Place.Kind.TOWN, new Spot(42.87, 90.17)),
                new Place("Hami", Place.Kind.TOWN, new Spot(42.83, 93.51)),
                new Place("Barkol", Place.Kind.TOWN, new Spot(43.6, 93.01)),
                new Place("Yanqi", Place.Kind.TOWN, new Spot(42.06, 86.57)),
                new Place("Bayanbulak", Place.Kind.TOWN, new Spot(43.03, 84.15)),
                new Place("Zhaosu", Place.Kind.TOWN, new Spot(43.15, 81.13)),
                new Place("Wenquan", Place.Kind.TOWN, new Spot(44.97, 81.03)),
                new Place("Yining", Place.Kind.TOWN, new Spot(43.92, 81.32)),
                new Place("Xinyuan", Place.Kind.TOWN, new Spot(43.43, 83.26)),
                new Place("Qapqal", Place.Kind.TOWN, new Spot(43.84, 81.15)),
                new Place("Karamay", Place.Kind.TOWN, new Spot(45.6, 84.87)),
                new Place("Shihezi", Place.Kind.TOWN, new Spot(44.3, 86.04)),
                new Place("Kuytun", Place.Kind.TOWN, new Spot(44.42, 84.9)),
                new Place("Urumqi", Place.Kind.TOWN, new Spot(43.82, 87.6)),
                new Place("Qitai", Place.Kind.TOWN, new Spot(44.02, 89.59)),
                new Place("Fuhai", Place.Kind.TOWN, new Spot(47.11, 87.49)),
                new Place("Burqin", Place.Kind.TOWN, new Spot(47.7, 86.87)),
                new Place("Jeminay", Place.Kind.TOWN, new Spot(47.43, 85.87)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Jinghe", Place.Kind.TOWN, new Spot(44.6, 82.9)),
                new Place("Tacheng", Place.Kind.TOWN, new Spot(46.75, 82.98)),
                new Place("Emin", Place.Kind.TOWN, new Spot(46.53, 83.64)),
                new Place("Toli", Place.Kind.TOWN, new Spot(45.93, 83.6)),
                new Place("Hoboksar", Place.Kind.TOWN, new Spot(46.79, 85.72)),
                new Place("Kanas", Place.Kind.TOWN, new Spot(48.7, 87.02)),
                new Place("Qinghe", Place.Kind.TOWN, new Spot(46.67, 90.38)),
                new Place("Kashgar", Place.Kind.TOWN, new Spot(39.47, 75.99)),
                new Place("Hotan", Place.Kind.TOWN, new Spot(37.11, 79.92)),
                new Place("Aksu", Place.Kind.TOWN, new Spot(41.17, 80.26)),
                new Place("Korla", Place.Kind.TOWN, new Spot(41.73, 86.15)),
                new Place("Kuqa", Place.Kind.TOWN, new Spot(41.72, 82.96)),
                new Place("Luntai", Place.Kind.TOWN, new Spot(41.78, 84.25)),
                new Place("Qiemo", Place.Kind.TOWN, new Spot(38.14, 85.53)),
                new Place("Ruoqiang", Place.Kind.TOWN, new Spot(39.02, 88.17)),
                new Place("Yecheng", Place.Kind.TOWN, new Spot(37.88, 77.42)),
                new Place("Minfeng", Place.Kind.TOWN, new Spot(37.06, 82.69)),
                new Place("Tazhong", Place.Kind.TOWN, new Spot(39, 83.65)),
                new Place("Zhangye red cliffs", Place.Kind.OTHER_PILLARS, new Spot(38.92, 100.13)),
                new Place("Urho, cut by the wind", Place.Kind.OTHER_PILLARS, new Spot(46.13, 85.75)),
                new Place("Yadan west of Dunhuang", Place.Kind.OTHER_PILLARS, new Spot(40.5, 93.1)));
    }
}
