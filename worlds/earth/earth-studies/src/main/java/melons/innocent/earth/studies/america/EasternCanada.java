package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The old shield of Canada in regions, with the lowlands and the Appalachian lands to its south and east. Its
 * edges are how far it goes, and no country's border.
 */
record EasternCanada() {

    /** It as it stands. */
    Study study() {
        return new Study("Eastern Canada in regions", "After Bostock's physiographic regions of Canada, 1967: his "
                + "Shield, Hudson region, lowlands of the Saint Lawrence and Appalachians, of which search "
                + "summaries and our own knowledge were used and not the map itself; his small ones are put "
                + "together. Where the lines run and the climate are from general knowledge. Its edges are only "
                + "how far it goes, and no country's border.",
                new Spot(57, -85), 3600, new CanadianShieldBorders().all(),
                new CanadianShieldRegions().all(),
                new CanadianShieldPlaces().all(), List.of(
                "Physiographic Regions of Canada: https://atlas.gc.ca/phys/en/index.html",
                "Physiographic regions, Canadian Encyclopedia: "
                + "https://thecanadianencyclopedia.ca/en/article/physiographic-regions"));
    }
}
