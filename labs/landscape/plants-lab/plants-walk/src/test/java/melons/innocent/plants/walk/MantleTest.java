package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Standpoint;
import com.example.fxsuite.vulkan.term.Worn;
import melons.innocent.plants.tree.Kind;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The way through a wood that lies on a land: on even ground looked straight down on, all that the picture says is let
 * by
 * is let by; on a slope, the way is as much longer as the line is shallower to the slope, so one that faces whoever
 * looks
 * hides less than one that falls away; a line over a crest hides less than one along level ground; and nothing is
 * hidden
 * where the picture says no tree stands.
 */
@Tag("slow")
class MantleTest {

    private static final double WIDE = 100_000;
    private static final double MOST = 100_000;
    private static final int SPOTS = 200;
    private static final double LETS = 0.7;
    private final Mantle mantle = new Mantle(List.of(new WoodDrawn.Grown(Kind.OAK, Kind.OAK.tree(1))), List.of(1.0),
            WIDE,
            WIDE, MOST);
    private final Reckoning veils = new Reckoning(mantle.surface(Mantle.Apart.NOTHING,
            false).veils().orElseThrow().node().folded());

    private Layers land(final double lets, final DoubleBinaryOperator high) {
        final int[] picture = new int[SPOTS * SPOTS];
        for (int spot = 0; spot < picture.length; spot++) {
            final double x = ((spot % SPOTS + 0.5) / SPOTS - 0.5) * WIDE;
            final double z = ((spot / SPOTS + 0.5) / SPOTS - 0.5) * WIDE;
            picture[spot] = (int) Math.round(255 * lets) << 16 | (int) Math.round(65_535 * high.applyAsDouble(x, z) /
                    MOST);
        }
        return new Layers(SPOTS, List.of(picture));
    }

    /** What is hidden of a line that comes into the top of the wood over the middle, so steeply down going along. */
    private double hides(final double lets, final DoubleBinaryOperator high, final double steep) {
        final Vec3 way = new Vec3(0, -Math.sin(Math.toRadians(steep)), Math.cos(Math.toRadians(steep)));
        final Vec3 faces = new Vec3(0, 1, -(high.applyAsDouble(0, 100) - high.applyAsDouble(0, -100)) / 200).unit();
        final Vec3 at = new Vec3(0, high.applyAsDouble(0, 0) + mantle.thick(), 0);
        final Vec3 from = way.times(80_000);
        final Sample sample = new Standpoint().given(new Seen().sample(at, 0), at.minus(from)).with("from", from.x(),
                from
                .y(), from.z()).with("faces", faces.x(), faces.y(), faces.z()).with("frame.sunTowards", 0, -1, 0);
        return veils.at(new Worn().given(sample, land(lets, high)))[0];
    }

    /** How deep in wood a line went, by what it hides. */
    private double deep(final double hides) {
        return Math.log(1 - hides) / Math.log(LETS);
    }

    @Test
    void straightDownOnEvenGroundAllIsLetByThatThePictureSays() {
        assertEquals(1 - LETS, hides(LETS, (x, z) -> 50_000, 90), 0.03);
    }

    @Test
    void whereNoTreeStandsNothingIsHidden() {
        assertEquals(0, hides(1, (x, z) -> 50_000, 30), 1e-6);
    }

    @Test
    void theWayThroughIsAsMuchLongerAsTheLineIsShallowerToTheSlope() {
        final double steep = 40;
        final double even = deep(hides(LETS, (x, z) -> 50_000, steep));
        for (final double slope : new double[] {-0.4, -0.2, 0.3, 0.6}) {
            // how fast the line comes to the ground: by how fast it falls, and by how fast the ground rises to it
            final double nearer = Math.tan(Math.toRadians(steep)) / (Math.tan(Math.toRadians(steep)) + slope);
            assertEquals(even * nearer, deep(hides(LETS, (x, z) -> 50_000 + slope * z, steep)), 0.12 * even * nearer,
                    "the ground rising " + slope);
        }
    }

    @Test
    void overACrestALineHidesLessThanAlongLevelGround() {
        final double along = hides(LETS, (x, z) -> 50_000, 1);
        final double over = hides(LETS, (x, z) -> 50_000 - 0.5 * Math.abs(z), 1);
        assertTrue(over < along - 0.1, "over a crest " + over + ", along " + along);
    }
}
