package melons.innocent.earth.studies.america;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/**
 * The regions of the interior plains of Canada. Ground, warmth, rain and ice are from general knowledge, and
 * rough.
 */
record CanadianPlainsRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("Lowland of the Mackenzie", "the northern Interior Plains of Bostock",
                        new Line(65.5, -125, 63, -119).spots(),
                        "clay and stones left by ice over shale and limestone",
                        new Climate(-27, -23, 15.5, 300),
                        "ice sheet",
                        List.of("flat plain", "lakes behind old ice"),
                        List.of("frozen ground in patterns", "bogs", "river delta", "hollows and lakes of "
                                + "thawed ice"), 0xd2c090),
                new Region("Boreal plateaus of the Peace and the Athabasca", "after Bostock",
                        new Line(57, -116).spots(),
                        "clay left by ice over sandstone and shale",
                        new Climate(-21, -12.5, 16.5, 450),
                        "ice sheet",
                        List.of("high plateau", "flat plain"),
                        List.of("bogs", "wide valleys", "frozen ground in patterns"), 0xd1d291),
                new Region("High plain of Alberta", "after Bostock",
                        new Line(52, -112.5).spots(),
                        "clay left by ice over sandstone and shale",
                        new Climate(-12, -6.5, 18, 420),
                        "ice sheet",
                        List.of("high plain", "low mounds left by ice"),
                        List.of("gullies in soft clay", "salt lakes", "dry valleys"), 0xced89e),
                new Region("Plains of Saskatchewan", "after Bostock",
                        new Line(51.5, -104.5).spots(),
                        "clay left by ice and old lakes",
                        new Climate(-17.5, -12.5, 18.5, 420),
                        "ice sheet",
                        List.of("flat plain", "salt lakes"),
                        List.of("wide valleys", "dunes"), 0xcdbd85),
                new Region("Low plain of Manitoba", "after Bostock",
                        new Line(51, -98.3).spots(),
                        "clay of a great old lake over limestone",
                        new Climate(-20, -15, 19, 510),
                        "ice sheet, then a great lake dammed by ice",
                        List.of("flat plain"),
                        List.of("lakes behind old ice", "bogs", "beaches and sandbars"), 0xc8d495));
    }
}
