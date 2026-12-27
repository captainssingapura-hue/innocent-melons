package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/** Northeast China in regions, divided after two published schemes. */
record NortheastChina() {

    /** It as it stands. */
    Study study() {
        return new Study("Northeast China in regions",
                "Fourteen regions, divided after Li Bingyuan and others and after Zheng Du. Where the "
                        + "lines run, the ground and the climate are from general knowledge.",
                new Spot(46, 125), 1900, new NortheastChinaBorders().all(), new NortheastChinaRegions().all(),
                new NortheastChinaPlaces().all(), List.of(
                "Li Bingyuan and others, Research on geomorphological regionalization of China, 2013: "
                        + "https://www.geog.com.cn/EN/10.11821/xb201303001",
                "Zheng Du, A study on the eco-geographic regional system of China, 1999: "
                        + "https://www.fao.org/4/ae344e/AE344E09.htm",
                "He Zhao and Wei Zhang, on the glaciers of the Tianchi area, 2024: "
                        + "https://www.mdpi.com/2076-3417/14/7/3019/html"));
    }
}
