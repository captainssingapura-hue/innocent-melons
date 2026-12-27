package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/** South China in regions, divided after two published schemes. */
record SouthChina() {

    /** It as it stands. */
    Study study() {
        return new Study("South China in regions",
                "Twenty-two regions, divided after Li Bingyuan and others and after Zheng Du. Where "
                        + "the lines run, the ground and the climate are from general knowledge.",
                new Spot(27, 110), 2700, new SouthChinaBorders().all(), new SouthChinaRegions().all(),
                new SouthChinaPlaces().all(), List.of(
                "Li Bingyuan and others, Research on geomorphological regionalization of China, 2013: "
                        + "https://www.geog.com.cn/EN/10.11821/xb201303001",
                "Zheng Du, A study on the eco-geographic regional system of China, 1999: "
                        + "https://www.fao.org/4/ae344e/AE344E09.htm",
                "Waltham, Fengcong, fenglin, cone karst and tower karst, 2009: a summary of it only"));
    }
}
