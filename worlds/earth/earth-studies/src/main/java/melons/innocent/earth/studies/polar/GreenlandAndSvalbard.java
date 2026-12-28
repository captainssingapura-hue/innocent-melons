package melons.innocent.earth.studies.polar;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * Greenland in regions, with Jan Mayen, Svalbard and Franz Josef Land. The ice's edge is where it stood in the
 * last years of the twentieth century, roughly.
 */
record GreenlandAndSvalbard() {

    /** It as it stands. */
    Study study() {
        return new Study("Greenland and Svalbard in regions", "After the parts in common use: the ice sheet and "
                + "the land round it, side by side. How they are cut is ours. Where the lines run and the "
                + "climate are from general knowledge.",
                new Spot(74, -28), 4200, new GreenlandicBorders().all(),
                new GreenlandicRegions().all(),
                new GreenlandicPlaces().all(), List.of(
                "Greenland: https://en.wikipedia.org/wiki/Greenland",
                "Greenland ice sheet: https://en.wikipedia.org/wiki/Greenland_ice_sheet"));
    }
}
