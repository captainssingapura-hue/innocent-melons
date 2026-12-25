package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Below;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The motorcycle's ride, as a film's track has it, sounds bit for bit as it last was meant to: ridden
 * from the keys for four seconds, its track written as a film's is, every byte of the file hashed, against the hash it
 * had before.
 */
class TheRideFilmedSoundsAsItDidTest {

    private static final Below NOTHING = (x, z) -> -1e7;
    /** The hash of the track's bytes, worked out once a shut throttle no longer made it bang. */
    private static final int BEFORE = -1_653_554_255;

    @Test
    void theRidesFilmedTrackIsByteForByteAsItWasBeforeTheCarsWereHeard(@TempDir final Path folder)
            throws IOException {
        System.setProperty("ride.rider", "false");
        // another test of the ride may have left its sound off
        System.setProperty("ride.sound", "true");
        final Riding riding = new Riding(new Ridge().road());
        final Ridden ridden = new Ridden(new Scripted("W:3;:1"), Optional.empty(), Optional.empty(), riding,
                new Aboard(new Cover()), riding.first(200), machine -> { }, NOTHING);
        final Path track = folder.resolve("track.wav");
        ridden.recording(track);
        while (!ridden.over()) {
            ridden.stepped(1.0 / Ridable.RATE);
        }
        ridden.ended();
        final int hash = Arrays.hashCode(Files.readAllBytes(track));
        System.out.println("the ride's filmed track, " + Files.size(track) + " bytes, hashes to " + hash);
        assertEquals(BEFORE, hash, "the ride's track, byte for byte");
    }
}
