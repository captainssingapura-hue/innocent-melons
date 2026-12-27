package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;
import java.util.stream.Stream;

/**
 * Korea in regions, divided after Park No-sik, many of whose are joined here. The two rivers in the north are those of
 * the study of China. Its edges are how far it goes, and no country's border.
 */
record Korea() {

    /** It as it stands. */
    Study study() {
        return new Study("Korea in regions", "The peninsula and its larger islands, divided after Park No-sik, many of "
                + "whose 53 middle regions are joined here. Where the lines run and the climate are from general "
                + "knowledge. Its edges are only how far it goes, and no country's border.", new Spot(38.2, 127.5), 850,
                Stream.concat(rivers(), new KoreaBorders().all().stream()).toList(), new KoreaRegions().all(),
                new KoreaPlaces().all(), List.of("Park No-sik, The study of physiographic province in Korea, 1970, "
                + "printed again in 2005: https://koreascience.kr/article/JAKO200534516363429.pub"));
    }

    private Stream<Border> rivers() {
        final List<String> names = List.of("yalu", "tumen");
        return new NortheastChinaBorders().all().stream().filter(border -> names.contains(border.name()));
    }
}
