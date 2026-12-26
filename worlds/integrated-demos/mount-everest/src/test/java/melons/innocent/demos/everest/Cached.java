package melons.innocent.demos.everest;

import java.nio.file.Files;
import java.nio.file.Path;

/** Whether the elevation cache has the files Everest's land is made of, where they are kept or are said to be. */
record Cached() {

    boolean has() {
        return Files.isRegularFile(Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"), "Copernicus_DSM_COG_10_N27_00_E086_00_DEM.tif"));
    }
}
