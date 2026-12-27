package melons.innocent.earth.studies.polar;

import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Line;
import melons.innocent.earth.studies.Region;

import java.util.List;
import java.util.stream.Stream;

/** The regions of East Antarctica. Ground, warmth, rain and ice are from general knowledge, and rough. */
record EastAntarcticRegions() {

    /** All of them. */
    List<Region> all() {
        return Stream.of(first()).flatMap(List::stream).toList();
    }

    private List<Region> first() {
        return List.of(
                new Region("High ice of East Antarctica", "in common use",
                        new Line(-82, 60, -78, 110).spots(),
                        "ice, up to four kilometres thick, on old rock",
                        new Climate(-30, -55, -66, 40),
                        "ice sheet, still",
                        List.of("domes and plains of ice"),
                        List.of("flat tops with cliffs round them", "lakes under the ice"), 0x9db6b8),
                new Region("Shelves and coast slope of Queen Maud Land", "in common use",
                        new Line(-70.6, 0).spots(),
                        "ice; old rock under it",
                        new Climate(-5, -18, -25, 250),
                        "ice sheet, still",
                        List.of("floating shelves of ice", "ice cliffs at the sea"),
                        List.of("domes and plains of ice"), 0x96b3b1),
                new Region("Mountains of Queen Maud Land", "in common use",
                        new Line(-72.3, 3, -71.9, 24).spots(),
                        "granite and very old changed rock",
                        new Climate(-10, -22, -30, 120),
                        "ice sheet, still",
                        List.of("peaks standing out of ice", "sharp ridges and deep valleys"),
                        List.of("bare blue ice", "walls and needles of granite"), 0x779d91),
                new Region("Enderby Land", "in common use",
                        new Line(-68.5, 50, -66.758, 48.375).spots(),
                        "very old changed rock",
                        new Climate(-4, -14, -20, 350),
                        "ice sheet, still",
                        List.of("domes and plains of ice", "ice cliffs at the sea"),
                        List.of("peaks standing out of ice"), 0x89a99c),
                new Region("Trough of the Lambert Glacier and its mountains", "in common use",
                        new Line(-72, 67).spots(),
                        "ice in a deep old rift; old rock and sandstone",
                        new Climate(-6, -19, -26, 200),
                        "ice sheet, still",
                        List.of("glaciers", "peaks standing out of ice"),
                        List.of("floating shelves of ice", "lakes on the ice"), 0xcadce5),
                new Region("Coast slope of Wilkes Land", "in common use",
                        new Line(-68.5, 100, -68.5, 130, -65.758, 92.392).spots(),
                        "ice; old rock below the sea in part",
                        new Climate(-4, -13, -19, 550),
                        "ice sheet, still",
                        List.of("domes and plains of ice", "ice cliffs at the sea"),
                        List.of("low bare hills of rock", "floating shelves of ice"), 0x779c7d));
    }
}
