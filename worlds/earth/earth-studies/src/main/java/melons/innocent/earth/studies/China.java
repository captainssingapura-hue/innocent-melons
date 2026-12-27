package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/**
 * China in regions, divided after two published schemes. It is written part by part, and is one study all the same: a
 * line between two parts is in one of them only. Its edges are how far it goes, and no country's border.
 */
record China() {

    /** It as it stands. */
    Study study() {
        final List<Border> borders = all(new NortheastChinaBorders().all(), new NorthChinaBorders().all(),
                new NorthwestChinaBorders().all(), new SouthChinaBorders().all(),
                new TibetanPlateauBorders().all());
        final List<Region> regions = all(new NortheastChinaRegions().all(), new NorthChinaRegions().all(),
                new NorthwestChinaRegions().all(), new SouthChinaRegions().all(),
                new TibetanPlateauRegions().all());
        final List<Place> places = all(new NortheastChinaPlaces().all(), new NorthChinaPlaces().all(),
                new NorthwestChinaPlaces().all(), new SouthChinaPlaces().all(),
                new TibetanPlateauPlaces().all());
        return new Study("China in regions", "All of China and some of what is round it, divided after Li Bingyuan and "
                + "others and after Zheng Du. Where the lines run, the ground and the climate are from general "
                + "knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(37, 104), 6200, borders, regions, places, read());
    }

    @SafeVarargs
    private final <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }

    private List<String> read() {
        return List.of("Li Bingyuan and others, Research on geomorphological regionalization of China, 2013: "
                        + "https://www.geog.com.cn/EN/10.11821/xb201303001",
                "Zheng Du, A study on the eco-geographic regional system of China, 1999: "
                        + "https://www.fao.org/4/ae344e/AE344E09.htm",
                "He Zhao and Wei Zhang, on the glaciers of the Tianchi area, 2024: "
                        + "https://www.mdpi.com/2076-3417/14/7/3019/html",
                "Waltham, Fengcong, fenglin, cone karst and tower karst, 2009: a summary of it only");
    }
}
