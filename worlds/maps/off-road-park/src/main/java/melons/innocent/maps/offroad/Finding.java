package melons.innocent.maps.offroad;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import melons.innocent.grounds.works.under.SupportingText;

/** Finds the groundworks for the park's rally loop on its land, and writes them down in the directory told. */
record Finding() {

    private static final String SAID = "Found along the loop by Finding, and kept; its surface is from the road.";

    /** All of them, as they are written. */
    String text() {
        final ParkLand land = new ParkLand();
        final SupportingText text = new SupportingText();
        return String.join("\n", new RallyLoop(land.relief(), land.datum()).found().stream().map(one -> text.text(one,
                SAID)).toList());
    }

    public static void main(final String[] args) throws IOException {
        Files.writeString(Path.of(args[0], RallyLoop.WORKS), new Finding().text());
    }
}
