package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The Brazilian Highlands in regions, with the Pantanal, the coast, Uruguay and eastern Paraguay. Its edges are
 * how far it goes, and no country's border.
 */
record BrazilianHighlands() {

    /** It as it stands. */
    Study study() {
        return new Study("The old rock and tablelands of Brazil in regions", "After Ross's twenty-eight units of "
                + "the relief of Brazil, 1989, of which search summaries and our own knowledge were used and "
                + "not his map; his small ones are put together. Where the lines run and the climate are from "
                + "general knowledge. Its edges are only how far it goes, and no country's border.",
                new Spot(-16, -48), 4000, new BrazilianBorders().all(),
                new BrazilianRegions().all(),
                new BrazilianPlaces().all(), List.of(
                "The relief of Brazil after Ross, in Portuguese: "
                + "https://www.todamateria.com.br/relevo-brasileiro/",
                "Brazilian Highlands: https://en.wikipedia.org/wiki/Brazilian_Highlands"));
    }
}
