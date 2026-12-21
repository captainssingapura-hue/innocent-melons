package melons.innocent.maps.testroads;

import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.works.under.SupportingText;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Finds the groundworks for the made-up map's roads on level land, and writes them down in the directory told. */
public record Finding() {

    private static final String SAID = "Found along the network by Finding, and kept; its surface is from the road.";

    /** All of them, as they are written. */
    public String text() {
        final TestRoads roads = new TestRoads();
        final LevelLand land = new LevelLand();
        final SupportingText text = new SupportingText();
        return String.join("\n", new RoadGroundworks(roads.map(), roads.usual(), land.relief(), land.datum()).found()
                .stream().map(one -> text.text(one, SAID)).toList());
    }

    public static void main(final String[] args) throws IOException {
        Files.writeString(Path.of(args[0], TestRoads.WORKS), new Finding().text());
    }
}
