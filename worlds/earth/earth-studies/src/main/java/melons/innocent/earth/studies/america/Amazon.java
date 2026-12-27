package melons.innocent.earth.studies.america;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Study;

import java.util.List;

/**
 * The basin of the Amazon in regions, between the Andes, the Guianas and the old rock of Brazil. Its edges are how
 * far it goes, and no country's border.
 */
record Amazon() {

    /** It as it stands. */
    Study study() {
        return new Study("The Amazon in regions", "After Ross's twenty-eight units of the relief of Brazil, 1989, "
                + "his western Amazon, the river plains and the northern and southern sills, of which search "
                + "summaries and our own knowledge were used; they are gone on with into Peru, Bolivia and "
                + "Colombia. Where the lines run and the climate are from general knowledge. Its edges are only "
                + "how far it goes, and no country's border.",
                new Spot(-5, -63), 3400, new AmazonianBorders().all(),
                new AmazonianRegions().all(),
                new AmazonianPlaces().all(), List.of(
                "The relief of Brazil after Ross, in Portuguese: "
                + "https://www.todamateria.com.br/relevo-brasileiro/",
                "Amazon basin: https://en.wikipedia.org/wiki/Amazon_basin"));
    }
}
