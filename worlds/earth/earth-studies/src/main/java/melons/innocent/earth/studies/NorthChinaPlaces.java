package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places North China is checked by. */
record NorthChinaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Beijing", Place.Kind.TOWN, new Spot(39.9, 116.4)),
                new Place("Tianjin", Place.Kind.TOWN, new Spot(39.13, 117.2)),
                new Place("Shijiazhuang", Place.Kind.TOWN, new Spot(38.04, 114.5)),
                new Place("Baoding", Place.Kind.TOWN, new Spot(38.87, 115.46)),
                new Place("Handan", Place.Kind.TOWN, new Spot(36.6, 114.5)),
                new Place("Zhengzhou", Place.Kind.TOWN, new Spot(34.75, 113.65)),
                new Place("Kaifeng", Place.Kind.TOWN, new Spot(34.8, 114.3)),
                new Place("Xuzhou", Place.Kind.TOWN, new Spot(34.27, 117.18)),
                new Place("Dongying", Place.Kind.TOWN, new Spot(37.43, 118.67)),
                new Place("Tangshan", Place.Kind.TOWN, new Spot(39.63, 118.18)),
                new Place("Fuyang", Place.Kind.TOWN, new Spot(32.9, 115.8)),
                new Place("Lianyungang", Place.Kind.TOWN, new Spot(34.6, 119.17)),
                new Place("Heze", Place.Kind.TOWN, new Spot(35.24, 115.45)),
                new Place("Xinxiang", Place.Kind.TOWN, new Spot(35.3, 113.9)),
                new Place("Tai'an", Place.Kind.TOWN, new Spot(36.2, 117.1)),
                new Place("Yiyuan", Place.Kind.TOWN, new Spot(36.18, 118.17)),
                new Place("Mengyin", Place.Kind.TOWN, new Spot(35.71, 117.94)),
                new Place("Linyi", Place.Kind.TOWN, new Spot(35.05, 118.35)),
                new Place("Qingdao", Place.Kind.TOWN, new Spot(36.07, 120.38)),
                new Place("Yantai", Place.Kind.TOWN, new Spot(37.46, 121.45)),
                new Place("Weihai", Place.Kind.TOWN, new Spot(37.51, 122.12)),
                new Place("Rizhao", Place.Kind.TOWN, new Spot(35.42, 119.52)),
                new Place("Laiyang", Place.Kind.TOWN, new Spot(36.98, 120.71)),
                new Place("Chengde", Place.Kind.TOWN, new Spot(40.95, 117.94)),
                new Place("Xinglong", Place.Kind.TOWN, new Spot(40.42, 117.5)),
                new Place("Weichang", Place.Kind.TOWN, new Spot(41.94, 117.75)),
                new Place("Datong", Place.Kind.TOWN, new Spot(40.08, 113.3)),
                new Place("Taiyuan", Place.Kind.TOWN, new Spot(37.87, 112.55)),
                new Place("Changzhi", Place.Kind.TOWN, new Spot(36.19, 113.11)),
                new Place("Zhangjiakou", Place.Kind.TOWN, new Spot(40.81, 114.88)),
                new Place("Jincheng", Place.Kind.TOWN, new Spot(35.49, 112.85)),
                new Place("Xinzhou", Place.Kind.TOWN, new Spot(38.42, 112.73)),
                new Place("Xi'an", Place.Kind.TOWN, new Spot(34.27, 108.93)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Weinan", Place.Kind.TOWN, new Spot(34.5, 109.5)),
                new Place("Yuncheng", Place.Kind.TOWN, new Spot(35.02, 111)),
                new Place("Linfen", Place.Kind.TOWN, new Spot(36.09, 111.52)),
                new Place("Luoyang", Place.Kind.TOWN, new Spot(34.65, 112.43)),
                new Place("Dengfeng", Place.Kind.TOWN, new Spot(34.45, 113.03)),
                new Place("Yan'an", Place.Kind.TOWN, new Spot(36.6, 109.48)),
                new Place("Lanzhou", Place.Kind.TOWN, new Spot(36.06, 103.83)),
                new Place("Qingyang, Xifeng", Place.Kind.TOWN, new Spot(35.73, 107.64)),
                new Place("Tianshui", Place.Kind.TOWN, new Spot(34.58, 105.72)),
                new Place("Guyuan", Place.Kind.TOWN, new Spot(36, 106.28)),
                new Place("Dingxi", Place.Kind.TOWN, new Spot(35.58, 104.62)),
                new Place("Suide", Place.Kind.TOWN, new Spot(37.5, 110.26)),
                new Place("Linxian", Place.Kind.TOWN, new Spot(37.95, 110.99)),
                new Place("Ordos, Dongsheng", Place.Kind.TOWN, new Spot(39.82, 109.99)),
                new Place("Uxin", Place.Kind.TOWN, new Spot(38.6, 108.85)),
                new Place("Otog", Place.Kind.TOWN, new Spot(39.1, 107.98)),
                new Place("Yanchi", Place.Kind.TOWN, new Spot(37.78, 107.4)),
                new Place("Hohhot", Place.Kind.TOWN, new Spot(40.84, 111.75)),
                new Place("Baotou", Place.Kind.TOWN, new Spot(40.65, 109.84)),
                new Place("Linhe", Place.Kind.TOWN, new Spot(40.75, 107.39)),
                new Place("Wuyuan", Place.Kind.TOWN, new Spot(41.1, 108.27)),
                new Place("Yinchuan", Place.Kind.TOWN, new Spot(38.48, 106.23)),
                new Place("Guyang", Place.Kind.TOWN, new Spot(41.03, 110.06)),
                new Place("Wuchuan", Place.Kind.TOWN, new Spot(41.09, 111.45)),
                new Place("Jining, Ulanqab", Place.Kind.TOWN, new Spot(41.03, 113.11)),
                new Place("Bailingmiao", Place.Kind.TOWN, new Spot(41.7, 110.44)),
                new Place("Siziwang", Place.Kind.TOWN, new Spot(41.53, 111.7)),
                new Place("Abag", Place.Kind.TOWN, new Spot(44.02, 114.95)),
                new Place("Sonid Right", Place.Kind.TOWN, new Spot(42.74, 112.65)),
                new Place("Zhenglan", Place.Kind.TOWN, new Spot(42.25, 116)),
                new Place("Zhangbei", Place.Kind.TOWN, new Spot(41.15, 114.71)),
                new Place("Zhangshiyan cliffs, Taihang", Place.Kind.OTHER_PILLARS, new Spot(37.47, 114.1)));
    }
}
