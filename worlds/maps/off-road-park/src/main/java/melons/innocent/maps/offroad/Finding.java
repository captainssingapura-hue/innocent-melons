package melons.innocent.maps.offroad;

import melons.innocent.grounds.works.under.SupportingText;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Finds the groundworks for the park's tracks on its land, and writes them down in the directory told. */
record Finding() {

    private static final String SAID = "Found along the track by Finding, and kept; its surface is from the road.";

    /** All of a track's, as they are written. */
    String text(final Track track) {
        final SupportingText text = new SupportingText();
        return String.join("\n", track.found().stream().map(one -> text.text(one, SAID)).toList());
    }

    public static void main(final String[] args) throws IOException {
        for (final Track track : new ParkLand().tracks()) {
            Files.writeString(Path.of(args[0], track.works()), new Finding().text(track));
        }
    }
}
