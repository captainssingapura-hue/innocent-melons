package melons.innocent.earth.heights;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Unmeasured;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Earth's heights as they are kept on this computer: ETOPO 2022, the published relief of the whole Earth, land, the
 * top of its ice and the bed of the sea, a height to each half minute of latitude and longitude. The file it
 * is published in is fetched by hand, for it is large; from it the heights are made once.
 *
 * @param folder where both are kept
 */
public record EarthHeights(Path folder) {

    private static final String PUBLISHED = "ETOPO_2022_v1_30s_N90W180_surface.nc";
    private static final String MADE = "earth.heights";
    private static final int WIDE = 43_200;
    private static final int STEPS = 6;

    /** Those in the folder {@code -Dearth.heights=} says, or in the user's home. */
    public EarthHeights() {
        this(Path.of(System.getProperty("earth.heights", System.getProperty("user.home")
                + "/.innocent-melons/elevation/etopo-2022-30s")));
    }

    /** How high the Earth is; not measured, where the heights were not made here. */
    public Relief relief() {
        final Path made = folder.resolve(MADE);
        return Files.isRegularFile(made) ? new Heights(new Steps(new Opened(made).bytes(Arena.global()).all(), WIDE,
                STEPS)) : new Unmeasured();
    }

    /** The heights made out of the published file. */
    void make() throws IOException {
        final Path published = folder.resolve(PUBLISHED);
        if (!Files.isRegularFile(published)) {
            throw new IllegalStateException("fetch the published heights first, into " + published);
        }
        new Made(published, STEPS).in(folder.resolve(MADE));
    }
}
