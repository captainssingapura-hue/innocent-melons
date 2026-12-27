package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/** The places South China is checked by. */
record SouthChinaPlaces() {

    /** All of them. */
    List<Place> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Place> first() {
        return List.of(
                new Place("Hanzhong", Place.Kind.TOWN, new Spot(33.07, 107.03)),
                new Place("Ankang", Place.Kind.TOWN, new Spot(32.68, 109.03)),
                new Place("Shiyan", Place.Kind.TOWN, new Spot(32.63, 110.8)),
                new Place("Kangding", Place.Kind.TOWN, new Spot(30.05, 101.96)),
                new Place("Jiuzhaigou", Place.Kind.TOWN, new Spot(33.2, 103.9)),
                new Place("Deqin", Place.Kind.TOWN, new Spot(28.48, 98.91)),
                new Place("Chengdu", Place.Kind.TOWN, new Spot(30.66, 104.07)),
                new Place("Chongqing", Place.Kind.TOWN, new Spot(29.56, 106.55)),
                new Place("Mianyang", Place.Kind.TOWN, new Spot(31.47, 104.68)),
                new Place("Yibin", Place.Kind.TOWN, new Spot(28.77, 104.62)),
                new Place("Jinzhai", Place.Kind.TOWN, new Spot(31.68, 115.88)),
                new Place("Yuexi, Anhui", Place.Kind.TOWN, new Spot(30.85, 116.36)),
                new Place("Nanjing", Place.Kind.TOWN, new Spot(32.06, 118.78)),
                new Place("Shanghai", Place.Kind.TOWN, new Spot(31.23, 121.47)),
                new Place("Hefei", Place.Kind.TOWN, new Spot(31.86, 117.28)),
                new Place("Wuhan", Place.Kind.TOWN, new Spot(30.58, 114.3)),
                new Place("Yueyang", Place.Kind.TOWN, new Spot(29.37, 113.1)),
                new Place("Nanchang", Place.Kind.TOWN, new Spot(28.68, 115.88)),
                new Place("Xiangyang", Place.Kind.TOWN, new Spot(32.04, 112.14)),
                new Place("Changsha", Place.Kind.TOWN, new Spot(28.2, 112.97)),
                new Place("Hengyang", Place.Kind.TOWN, new Spot(26.89, 112.6)),
                new Place("Ji'an", Place.Kind.TOWN, new Spot(27.11, 114.98)),
                new Place("Ganzhou", Place.Kind.TOWN, new Spot(25.85, 114.93)),
                new Place("Huangshan city", Place.Kind.TOWN, new Spot(29.72, 118.33)),
                new Place("Wenzhou", Place.Kind.TOWN, new Spot(28, 120.67)),
                new Place("Nanping", Place.Kind.TOWN, new Spot(26.64, 118.17)),
                new Place("Shaoguan", Place.Kind.TOWN, new Spot(24.8, 113.6)),
                new Place("Chenzhou", Place.Kind.TOWN, new Spot(25.77, 113.02)),
                new Place("Enshi", Place.Kind.TOWN, new Spot(30.28, 109.48)),
                new Place("Zhangjiajie city", Place.Kind.TOWN, new Spot(29.12, 110.48)),
                new Place("Huaihua", Place.Kind.TOWN, new Spot(27.55, 110)),
                new Place("Guiyang", Place.Kind.TOWN, new Spot(26.65, 106.63)),
                new Place("Zunyi", Place.Kind.TOWN, new Spot(27.7, 106.92)),
                new Place("Bijie", Place.Kind.TOWN, new Spot(27.3, 105.28)),
                new Place("Libo", Place.Kind.TOWN, new Spot(25.41, 107.88)),
                new Place("Xingyi", Place.Kind.TOWN, new Spot(25.09, 104.9)),
                new Place("Baise", Place.Kind.TOWN, new Spot(23.9, 106.62)),
                new Place("Guilin", Place.Kind.TOWN, new Spot(25.27, 110.29)),
                new Place("Liuzhou", Place.Kind.TOWN, new Spot(24.32, 109.41)),
                new Place("Nanning", Place.Kind.TOWN, new Spot(22.82, 108.32)));
    }

    private List<Place> second() {
        return List.of(
                new Place("Laibin", Place.Kind.TOWN, new Spot(23.73, 109.22)),
                new Place("Guangzhou", Place.Kind.TOWN, new Spot(23.13, 113.26)),
                new Place("Xiamen", Place.Kind.TOWN, new Spot(24.48, 118.09)),
                new Place("Shantou", Place.Kind.TOWN, new Spot(23.35, 116.68)),
                new Place("Wuzhou", Place.Kind.TOWN, new Spot(23.48, 111.28)),
                new Place("Zhanjiang", Place.Kind.TOWN, new Spot(21.27, 110.36)),
                new Place("Haikou", Place.Kind.TOWN, new Spot(20.03, 110.32)),
                new Place("Sanya", Place.Kind.TOWN, new Spot(18.27, 109.5)),
                new Place("Taipei", Place.Kind.TOWN, new Spot(25.04, 121.53)),
                new Place("Kaohsiung", Place.Kind.TOWN, new Spot(22.65, 120.32)),
                new Place("Qujing", Place.Kind.TOWN, new Spot(25.49, 103.8)),
                new Place("Mengzi", Place.Kind.TOWN, new Spot(23.4, 103.38)),
                new Place("Kunming", Place.Kind.TOWN, new Spot(25.04, 102.72)),
                new Place("Dali", Place.Kind.TOWN, new Spot(25.6, 100.23)),
                new Place("Xichang", Place.Kind.TOWN, new Spot(27.9, 102.26)),
                new Place("Tengchong", Place.Kind.TOWN, new Spot(25.02, 98.49)),
                new Place("Pu'er", Place.Kind.TOWN, new Spot(22.79, 100.97)),
                new Place("Jinghong", Place.Kind.TOWN, new Spot(22, 100.8)),
                new Place("Lang Son", Place.Kind.TOWN, new Spot(21.85, 106.76)),
                new Place("Yangshuo", Place.Kind.LIMESTONE_TOWERS, new Spot(24.778, 110.49)),
                new Place("Liuzhou, by the city", Place.Kind.LIMESTONE_TOWERS, new Spot(24.3, 109.45)),
                new Place("Mingshi, Daxin", Place.Kind.LIMESTONE_TOWERS, new Spot(22.86, 106.86)),
                new Place("Huangyao", Place.Kind.LIMESTONE_TOWERS, new Spot(24.24, 111.2)),
                new Place("Yingde, Yingxi", Place.Kind.LIMESTONE_TOWERS, new Spot(24.3, 112.9)),
                new Place("Zhaoqing, Seven Stars", Place.Kind.LIMESTONE_TOWERS, new Spot(23.08, 112.47)),
                new Place("Yangchun", Place.Kind.LIMESTONE_TOWERS, new Spot(22.25, 111.75)),
                new Place("Puzhehei", Place.Kind.LIMESTONE_TOWERS, new Spot(24.13, 104.1)),
                new Place("Ha Long bay", Place.Kind.LIMESTONE_TOWERS, new Spot(20.9, 107.05)),
                new Place("Shilin, stone forest", Place.Kind.OTHER_LIMESTONE, new Spot(24.82, 103.33)),
                new Place("Libo, cones", Place.Kind.OTHER_LIMESTONE, new Spot(25.28, 107.95)),
                new Place("Xingyi, cones", Place.Kind.OTHER_LIMESTONE, new Spot(25, 104.95)),
                new Place("Shibing", Place.Kind.OTHER_LIMESTONE, new Spot(27.15, 108.1)),
                new Place("Wulong, gorges", Place.Kind.OTHER_LIMESTONE, new Spot(29.45, 107.8)),
                new Place("Zhangjiajie, sandstone", Place.Kind.OTHER_PILLARS, new Spot(29.33, 110.45)),
                new Place("Danxia, red sandstone", Place.Kind.OTHER_PILLARS, new Spot(25.03, 113.73)),
                new Place("Wuyi, red sandstone", Place.Kind.OTHER_PILLARS, new Spot(27.68, 117.95)),
                new Place("Huangshan, granite", Place.Kind.OTHER_PILLARS, new Spot(30.13, 118.16)),
                new Place("Sanqing, granite", Place.Kind.OTHER_PILLARS, new Spot(28.92, 118.07)));
    }
}
