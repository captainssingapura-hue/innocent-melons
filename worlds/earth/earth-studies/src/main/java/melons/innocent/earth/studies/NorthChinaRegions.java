package melons.innocent.earth.studies;

import java.util.List;
import java.util.stream.Stream;

/** The regions of North China. Ground, warmth, rain and ice are from general knowledge, and rough. */
record NorthChinaRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first(), second()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("North China plain", "Li, Zheng",
                        new Line(37.5, 116).spots(),
                        "river silt, deep, most of it the Yellow River's; sea silt at the coast",
                        new Climate(-7, 0.5, 26.5, 620),
                        "none",
                        List.of("flat plain", "old river beds", "river mouth marsh"),
                        List.of(), 0xe6cc80),
                new Region("Central Shandong mountains", "Zheng; one with the east in Li",
                        new Line(35.9, 117.9).spots(),
                        "very old granite and gneiss; limestone round it",
                        new Climate(-3, -1, 26, 750),
                        "none",
                        List.of("ridges and valleys", "low rounded hills", "flat tops with cliffs round them"),
                        List.of(), 0xa2b27e),
                new Region("Eastern Shandong hills", "Zheng; one with the centre in Li",
                        new Line(36.8, 120.6).spots(),
                        "granite and very old rock; a clay plain in the middle",
                        new Climate(-3.5, -0.5, 25, 720),
                        "none",
                        List.of("low rounded hills", "granite peaks", "rocky coast"),
                        List.of(), 0xbeaac4),
                new Region("Shanxi mountains and basins", "Li",
                        new Line(38, 112.9).spots(),
                        "limestone and sandstone over very old rock; loess in the basins",
                        new Climate(-13, -3, 22.5, 480),
                        "none; frozen ground on the highest tops",
                        List.of("ridges and valleys", "valley basins", "cliffs in steps", "loess tablelands"),
                        List.of(), 0xb09c86),
                new Region("Fen and Wei plains", "Zheng",
                        new Line(34.6, 109).spots(),
                        "river silt and loess, deep, in a sunken trough",
                        new Climate(-3.5, 0, 26.5, 540),
                        "none",
                        List.of("flat plain", "river terraces", "loess tablelands"),
                        List.of(), 0xf0dc90),
                new Region("Hills and basins of western Henan", "own; mountains of the southwest in Li",
                        new Line(34.5, 112).spots(),
                        "quartzite and limestone hills; loess and red beds between",
                        new Climate(-1, 0.5, 26.5, 620),
                        "none",
                        List.of("ridges and valleys", "valley basins", "loess tablelands"),
                        List.of(), 0xc8a49c));
    }

    private List<Region> second() {
        return List.of(
                new Region("Loess plateau", "Li, Zheng",
                        new Line(36.4, 108.5).spots(),
                        "wind-laid silt, tens of metres deep to more than two hundred, over red beds",
                        new Climate(-10, -3, 22, 440),
                        "none",
                        List.of("loess tablelands", "loess ridges and mounds", "gullies"),
                        List.of("forested ridges"), 0xdcae66),
                new Region("Ordos high plain", "Li",
                        new Line(39.1, 108.6).spots(),
                        "red and grey sandstone, with blown sand over it",
                        new Climate(-12, -8, 22, 300),
                        "none",
                        List.of("high plain", "dunes", "shallow lakes"),
                        List.of("gullies in soft sandstone"), 0xd8c4aa),
                new Region("Hetao and Yinchuan plains", "Zheng, with the high plain north of it; one with Ordos in Li",
                        new Line(40.8, 108.6, 38.6, 106.3).spots(),
                        "silt of the Yellow River, deep, in sunken troughs",
                        new Climate(-13.5, -8, 23, 200),
                        "none",
                        List.of("flat plain", "old river beds"),
                        List.of("dunes"), 0xa4c89a),
                new Region("Yin and Helan mountains", "own, named in Li",
                        new Line(41.1, 110.2, 38.7, 105.95).spots(),
                        "very old gneiss, granite; limestone and sandstone in the Helan",
                        new Climate(-16, -11, 20, 300),
                        "none to speak of",
                        List.of("ridges and valleys", "one steep side and one gentle"),
                        List.of(), 0x9c8f84),
                new Region("Western Inner Mongolian high plain", "Zheng",
                        new Line(42, 110).spots(),
                        "red beds and old worn rock under gravel and thin grass",
                        new Climate(-17, -13, 21.5, 190),
                        "none",
                        List.of("high plain", "low rounded hills", "dry hollows"),
                        List.of(), 0xccb898));
    }
}
