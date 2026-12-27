package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places Northeast China is checked by. */
record NortheastChinaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Hailar", Place.Kind.TOWN, new Spot(49.21, 119.74)),
                new Place("Manzhouli", Place.Kind.TOWN, new Spot(49.58, 117.45)),
                new Place("Xilinhot", Place.Kind.TOWN, new Spot(43.93, 116.08)),
                new Place("Yakeshi", Place.Kind.TOWN, new Spot(49.29, 120.73)),
                new Place("Genhe", Place.Kind.TOWN, new Spot(50.78, 121.52)),
                new Place("Linxi", Place.Kind.TOWN, new Spot(43.61, 118.06)),
                new Place("Mishan", Place.Kind.TOWN, new Spot(45.53, 131.87)),
                new Place("Baoqing", Place.Kind.TOWN, new Spot(46.33, 132.2)),
                new Place("Hulin", Place.Kind.TOWN, new Spot(45.77, 132.97)),
                new Place("Siping", Place.Kind.TOWN, new Spot(43.17, 124.35)),
                new Place("Horqin, Kailu", Place.Kind.TOWN, new Spot(43.6, 121.3)),
                new Place("Tongyu", Place.Kind.TOWN, new Spot(44.8, 123.07)),
                new Place("Zhangwu", Place.Kind.TOWN, new Spot(42.39, 122.54)),
                new Place("Jiagedaqi", Place.Kind.TOWN, new Spot(50.42, 124.12)),
                new Place("Mohe town", Place.Kind.TOWN, new Spot(52.97, 122.54)),
                new Place("Arxan", Place.Kind.TOWN, new Spot(47.18, 119.94)),
                new Place("Yichun", Place.Kind.TOWN, new Spot(47.73, 128.9)),
                new Place("Jiamusi", Place.Kind.TOWN, new Spot(46.8, 130.32)),
                new Place("Fujin", Place.Kind.TOWN, new Spot(47.25, 132.03)),
                new Place("Tongjiang", Place.Kind.TOWN, new Spot(47.64, 132.51)),
                new Place("Harbin", Place.Kind.TOWN, new Spot(45.76, 126.64)),
                new Place("Qiqihar", Place.Kind.TOWN, new Spot(47.35, 123.92)),
                new Place("Daqing", Place.Kind.TOWN, new Spot(46.59, 125.1)),
                new Place("Changchun", Place.Kind.TOWN, new Spot(43.88, 125.32)),
                new Place("Baicheng", Place.Kind.TOWN, new Spot(45.62, 122.84)),
                new Place("Shenyang", Place.Kind.TOWN, new Spot(41.8, 123.43)),
                new Place("Tongliao", Place.Kind.TOWN, new Spot(43.65, 122.24)),
                new Place("Panjin", Place.Kind.TOWN, new Spot(41.12, 122.07)),
                new Place("Chaoyang", Place.Kind.TOWN, new Spot(41.57, 120.45)),
                new Place("Chifeng", Place.Kind.TOWN, new Spot(42.26, 118.89)),
                new Place("Jinzhou", Place.Kind.TOWN, new Spot(41.1, 121.13)),
                new Place("Mudanjiang", Place.Kind.TOWN, new Spot(44.55, 129.63)),
                new Place("Jilin city", Place.Kind.TOWN, new Spot(43.84, 126.55)),
                new Place("Tonghua", Place.Kind.TOWN, new Spot(41.73, 125.94)),
                new Place("Yanji", Place.Kind.TOWN, new Spot(42.89, 129.51)),
                new Place("Erdaobaihe", Place.Kind.TOWN, new Spot(42.42, 128.11)),
                new Place("Tianchi, west bank", Place.Kind.TOWN, new Spot(42.02, 128.02)),
                new Place("Dalian", Place.Kind.TOWN, new Spot(38.97, 121.55)),
                new Place("Dandong", Place.Kind.TOWN, new Spot(40.13, 124.36)),
                new Place("Benxi", Place.Kind.TOWN, new Spot(41.29, 123.77)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Anshan", Place.Kind.TOWN, new Spot(41.11, 122.99)));
    }
}
