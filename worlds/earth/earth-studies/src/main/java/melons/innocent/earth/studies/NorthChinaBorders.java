package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The lines North China is divided by: drawn from general knowledge, good to some 20 to 40 km. */
record NorthChinaBorders() {

    /** All of them. */
    List<Border> all() {
        return Stream.of(first(), second(), third()).flatMap(List::stream).toList();
    }

    private List<Border> first() {
        return List.of(
                new Border("mongolia", Follows.EDGE, 0, new Line(49.6, 115.6, 45.4, 115.6, 45.1, 114.6, 44.8, 113.6,
                45, 112, 44.4, 111.5, 43.7, 111.9, 43.4, 111, 42.6, 110, 42.45, 108.5, 42.4, 107.3).spots()),
                new Border("alxa north", Follows.GRADUAL, 80, new Line(42.4, 107.3, 41.4, 106.5,
                40.6, 106.5).spots()),
                new Border("ulan buh", Follows.GRADUAL, 20, new Line(40.6, 106.5, 40.3, 107).spots()),
                new Border("erenhot", Follows.GRADUAL, 150, new Line(43.7, 111.9, 42.5, 112.2, 41.3, 112.2).spots()),
                new Border("plateau rim", Follows.FOOT, 0, new Line(42.9, 117, 42.2, 117.2, 41.7, 116.5,
                41.35, 115.7, 41, 114.6, 41, 113.9).spots()),
                new Border("yin north", Follows.GRADUAL, 60, new Line(40.6, 106.5, 41.1, 106.6, 41.6, 107.5,
                41.5, 108.6, 41.35, 109.8, 41.35, 111, 41.3, 112.2, 41.2, 113.2, 41, 113.9).spots()),
                new Border("yin south", Follows.FOOT, 0, new Line(40.6, 106.5, 40.95, 107, 41.1, 107.6, 41, 108.4,
                40.75, 109.2, 40.7, 110, 40.75, 110.5, 40.85, 111.3, 40.9, 111.75, 40.7, 112.1).spots()),
                new Border("yin southeast", Follows.GRADUAL, 40, new Line(40.7, 112.1, 40.65, 112.9, 40.7, 113.6,
                41, 113.9).spots()),
                new Border("hetao east", Follows.FOOT, 0, new Line(40.7, 112.1, 40.4, 111.9, 40.1, 111.6,
                39.95, 111.3).spots()),
                new Border("yellow yinchuan", Follows.RIVER, 0, new Line(37.85, 105.95, 38, 106.2, 38.2, 106.3,
                38.5, 106.5, 38.9, 106.65, 39.3, 106.75).spots()),
                new Border("yellow wuhai", Follows.RIVER, 0, new Line(39.3, 106.75, 39.7, 106.75,
                40.3, 107).spots()),
                new Border("yellow hetao", Follows.RIVER, 0, new Line(40.3, 107, 40.75, 107.4, 40.65, 108.4,
                40.5, 109.2, 40.5, 110, 40.3, 110.8, 40.25, 111.1, 39.95, 111.3).spots()),
                new Border("yellow hequ", Follows.RIVER, 0, new Line(39.95, 111.3, 39.6, 111.4,
                39.4, 111.15).spots()),
                new Border("helan east", Follows.FOOT, 0, new Line(39.3, 106.75, 39.2, 106.45, 38.9, 106.15,
                38.5, 106, 38.1, 105.9, 37.9, 105.75, 37.85, 105.95).spots()));
    }

    private List<Border> second() {
        return List.of(
                new Border("helan west", Follows.FOOT, 0, new Line(39.3, 106.75, 39.35, 106.3, 38.9, 105.8,
                38.3, 105.7, 37.9, 105.6, 37.85, 105.95).spots()),
                new Border("loess north", Follows.GRADUAL, 60, new Line(39.4, 111.15, 38.9, 110.6, 38.2, 109.7,
                37.6, 108.7, 37.4, 107.6, 37.5, 106.7, 37.85, 105.95).spots()),
                new Border("tengger south", Follows.GRADUAL, 40, new Line(37.85, 105.95, 37.45, 105.1,
                37.35, 104.3, 37.45, 103.6, 37.4, 103.1).spots()),
                new Border("loess west", Follows.GRADUAL, 40, new Line(37.4, 103.1, 37.1, 102.9, 36.3, 102.9,
                35.6, 102.9, 34.9, 103.3, 34.4, 104.3).spots()),
                new Border("luliang", Follows.GRADUAL, 30, new Line(39.95, 111.3, 39.4, 111.8, 38.6, 111.4,
                37.5, 111.2, 36.7, 111, 36, 110.8, 35.65, 110.6).spots()),
                new Border("wei west", Follows.GRADUAL, 40, new Line(34.4, 104.3, 34.5, 105.9,
                34.35, 107.1).spots()),
                new Border("qinling north", Follows.FOOT, 0, new Line(34.35, 107.1, 34.15, 107.8, 34, 108.5,
                34.05, 109.1, 34.3, 109.6, 34.5, 110.1, 34.55, 110.3).spots()),
                new Border("beishan", Follows.FOOT, 0, new Line(34.35, 107.1, 34.6, 107.3, 34.7, 108.1, 34.9, 108.9,
                35.15, 109.6, 35.4, 110.2, 35.65, 110.6).spots()),
                new Border("fen west", Follows.FOOT, 0, new Line(35.65, 110.6, 35.75, 110.95, 36, 111.3,
                36.3, 111.4, 36.6, 111.7).spots()),
                new Border("fen east", Follows.FOOT, 0, new Line(36.6, 111.7, 36.2, 111.8, 35.8, 111.85,
                35.5, 111.7, 35.3, 111.55, 34.95, 111.1, 34.7, 110.5, 34.55, 110.3).spots()),
                new Border("yellow tongguan", Follows.RIVER, 0, new Line(34.55, 110.3, 34.8, 111.2, 35.05, 111.9,
                34.95, 112.3).spots()),
                new Border("yellow luoyang", Follows.RIVER, 0, new Line(34.95, 112.3, 34.85, 112.7,
                34.87, 113.1).spots()),
                new Border("song east", Follows.FOOT, 0, new Line(34.87, 113.1, 34.6, 113.3, 34.2, 113.2,
                33.6, 113.3).spots()),
                new Border("xiao", Follows.GRADUAL, 40, new Line(34.55, 110.3, 34.4, 110.9, 34.2, 112.3,
                33.6, 113.3).spots()));
    }

    private List<Border> third() {
        return List.of(
                new Border("shanxi north", Follows.GRADUAL, 40, new Line(40.1, 115.9, 40.5, 115.3,
                41, 114.6).spots()),
                new Border("taihang", Follows.FOOT, 0, new Line(40.1, 115.9, 39.6, 115.7, 38.9, 114.9, 38.2, 114.2,
                37.4, 114.1, 36.6, 114, 35.9, 113.9, 35.4, 113.4, 35.15, 112.9, 34.95, 112.3).spots()),
                new Border("yanshan south", Follows.FOOT, 0, new Line(40.1, 115.9, 40.25, 116.6, 40.15, 117.3,
                40.05, 118.1, 40, 118.9, 40, 119.8, 39.85, 119.95).spots()),
                new Border("taishan", Follows.FOOT, 0, new Line(36, 116.4, 36.4, 116.5, 36.6, 117, 36.75, 117.7,
                36.7, 118.3, 36.55, 118.8, 36.4, 119.1).spots()),
                new Border("yimeng south", Follows.FOOT, 0, new Line(34.9, 118.8, 34.75, 118.2, 34.75, 117.7,
                35, 117.3, 35.5, 117.1, 35.7, 116.7, 36, 116.4).spots()),
                new Border("yishu", Follows.GRADUAL, 40, new Line(36.4, 119.1, 35.9, 119, 35.4, 118.95,
                34.9, 118.8).spots()),
                new Border("jiaolai", Follows.GRADUAL, 40, new Line(36.4, 119.1, 36.8, 119.3, 37.3, 119.7).spots()),
                new Border("peninsula south", Follows.GRADUAL, 30, new Line(34.9, 118.8, 35.05, 119.3,
                34.95, 119.7).spots()),
                new Border("fangcheng", Follows.GRADUAL, 40, new Line(33.6, 113.3, 33.1, 113.4,
                32.5, 113.4).spots()),
                new Border("huai", Follows.GRADUAL, 60, new Line(32.5, 113.4, 32.4, 114.1, 32.5, 115, 32.55, 116.2,
                32.7, 117, 33, 117.5, 33.2, 118.4, 33.7, 119.5, 34.1, 120.3, 34.4, 121).spots()));
    }
}
