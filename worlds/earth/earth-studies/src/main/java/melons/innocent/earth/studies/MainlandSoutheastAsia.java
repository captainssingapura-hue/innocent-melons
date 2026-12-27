package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/**
 * The mainland of Southeast Asia in regions, from the hills of Arakan to Singapore. Where it meets the study of China
 * its lines are the same. Its edges are how far it goes, and no country's border.
 */
record MainlandSoutheastAsia() {

    /** It as it stands. */
    Study study() {
        return new Study("Mainland of Southeast Asia in regions", "From the hills of Arakan to the Red River and "
                + "down to Singapore. Thailand is divided after Moormann and Rojanasoonthon, Burma into its usual five "
                + "parts and these further; the rest is our own. Where the lines run and the climate are from general "
                + "knowledge. Its edges are only how far it goes, and no country's border.", new Spot(15, 101), 3000,
                Stream.concat(china(), new MainlandSoutheastAsiaBorders().all().stream()).toList(),
                new MainlandSoutheastAsiaRegions().all(), new MainlandSoutheastAsiaPlaces().all(), List.of(
                "Moormann and Rojanasoonthon, 1968, as told by Thailand's Land Development Department: "
                + "https://webeng.ldd.go.th/pv/?cd=227",
                "Geography of Myanmar: https://en.wikipedia.org/wiki/Geography_of_Myanmar"));
    }

    /** The lines it has in common with the study of China. */
    private Stream<Border> china() {
        final List<String> names = List.of("slopes east", "gaoligong", "yunnan west", "valleys south", "yunnan south",
                "red lower", "vietnam");
        return Stream.concat(new TibetanPlateauBorders().all().stream(), new SouthChinaBorders().all().stream())
                .filter(border -> names.contains(border.name()));
    }
}
