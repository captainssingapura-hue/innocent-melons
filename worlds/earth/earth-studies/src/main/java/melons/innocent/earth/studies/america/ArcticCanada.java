package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/** The Arctic islands of Canada in regions, from Banks Island to Baffin Island and Ellesmere Island. */
record ArcticCanada() {

    /** It as it stands. */
    Study study() {
        return new Study("The Arctic islands of Canada in regions", "After Bostock's physiographic regions of "
                + "Canada, 1967: his Arctic Lowlands, Innuitian region and the eastern Arctic of the Shield, of "
                + "which search summaries and our own knowledge were used and not the map itself. Where the "
                + "lines run and the climate are from general knowledge.",
                new Spot(73, -92), 2600, new ArcticIslandBorders().all(),
                new ArcticIslandRegions().all(),
                new ArcticIslandPlaces().all(), List.of(
                "Physiographic Regions of Canada: https://atlas.gc.ca/phys/en/index.html"));
    }
}
