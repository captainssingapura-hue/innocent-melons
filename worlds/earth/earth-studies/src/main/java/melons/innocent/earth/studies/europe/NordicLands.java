package melons.innocent.earth.studies.europe;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.Stream;

/**
 * The Nordic lands in regions, with Kola and Karelia, which are of the same old rock, and with Iceland. Its edges
 * are how far it goes, and no country's border.
 */
record NordicLands() {

    /** It as it stands. */
    Study study() {
        return new Study("The Nordic lands in regions", "After the way Rudberg and others tell the relief of "
                + "Sweden and Finland: the fells, the hills of Norrland, the plains worn flat before the oldest "
                + "seas and the lake country; read in part and in search summaries only. Norway, Denmark and "
                + "Iceland are cut by us. Where the lines run and the climate are from general knowledge. Its "
                + "edges are only how far it goes, and no country's border.",
                new Spot(64, 12), 3400, all(new ScandinavianBorders().all(), new FinnishBorders().all()),
                all(new ScandinavianRegions().all(), new FinnishRegions().all()),
                all(new ScandinavianPlaces().all(), new FinnishPlaces().all()), List.of(
                "Relief types and terrains of Sweden, report of 1989: "
                + "https://www.skb.se/publikation/3309/TR89-03_OCR.pdf",
                "Sub-Cambrian peneplain: https://en.wikipedia.org/wiki/Sub-Cambrian_peneplain",
                "Geography of Finland: https://en.wikipedia.org/wiki/Geography_of_Finland"));
    }

    @SafeVarargs
    private <T> List<T> all(final List<T>... parts) {
        return Stream.of(parts).flatMap(List::stream).toList();
    }
}
