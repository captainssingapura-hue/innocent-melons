package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

import java.util.List;

/**
 * Mongolia in regions, after the regions Grubov divided its plants by. Its edges are how far it goes, and no
 * country's border: the far east of the country is in the study of China, with the plateau it is part of.
 */
record Mongolia() {

    /** It as it stands. */
    Study study() {
        return new Study("Mongolia in regions", "After the regions of Grubov, 1955, of which only the "
                + "names were read, and the landform districts of Ulambadrakh, 2007. The far east is in the "
                + "study of China, with the plateau it is part of. Where the lines run and the climate are from "
                + "general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(46.8, 102.5), 2700, new MongoliaBorders().all(),
                new MongoliaRegions().all(), new MongoliaPlaces().all(), List.of(
                "Geobotanical regions of Mongolia after Grubov, 1955: "
                + "https://floragreif.uni-greifswald.de/2016/03/08/"
                + "geobotanical-region-of-mongolia-basis-of-distribution-data-acc-to-grubov-1955/",
                "Ulambadrakh, Structure-geomorphological districts of Mongolia, 2007: "
                + "https://koreascience.kr/article/JAKO200713742750605.pdf"));
    }
}
