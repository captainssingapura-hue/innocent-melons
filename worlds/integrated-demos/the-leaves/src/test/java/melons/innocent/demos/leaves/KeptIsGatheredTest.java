package melons.innocent.demos.leaves;

import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.kept.WholeCentimetres;
import melons.innocent.grounds.leaves.LandLeaves;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What is kept of every land on this computer is what would be gathered now: else {@link FillLeaves} is to be run. */
@Tag("slow")
class KeptIsGatheredTest {

    @Test
    void noLandIsBehindWhatItIsMadeOf() {
        final KeptLeaves kept = new KeptLeaves();
        final Path heights = Path.of(System.getProperty("elevation.cache", Path.of(System.getProperty("user.home"),
                ".innocent-melons", "elevation").toString()));
        Assumptions.assumeTrue(Files.isDirectory(kept.folder()) && Files.isDirectory(heights),
                "nothing is kept, or nothing was downloaded");
        final List<String> behind = new ArrayList<>();
        new RealLands().all().forEach((called, gathered) -> {
            final LandLeaves now = new WholeCentimetres(gathered.get()).leaves();
            final String name = now.extent().name();
            if (!kept.had(name) || !kept.leaves(name).equals(now)) {
                behind.add(called);
            }
        });
        assertEquals(List.of(), behind, "run FillLeaves for these");
    }
}
