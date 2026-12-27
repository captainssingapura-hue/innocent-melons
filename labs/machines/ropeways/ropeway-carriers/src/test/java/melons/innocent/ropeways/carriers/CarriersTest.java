package melons.innocent.ropeways.carriers;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Side;
import melons.innocent.ropeways.existences.RopewayParts;
import melons.innocent.ropeways.existences.Ropeways;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A chair and a cabin as they are built: part by part, each of a kind, put together from the grip down. */
class CarriersTest {

    private final List<Carrier> all = List.of(new Chair(), new Chair(new ChairSpec(2)), new Chair(new ChairSpec(6)),
            new Cabin(), new Cabin(new CabinSpec(4, 150, 150, 200, 130)));

    @Test
    void everyCarrierIsPutTogetherFromItsGripWithNothingLeftOverAndNothingApart() {
        for (final Carrier carrier : all) {
            final Platform platform = carrier.platform();
            assertEquals(List.of(), platform.problems(), platform.name());
            final Assembled assembled = new Assembly(platform).assembled();
            assertEquals(List.of(), assembled.problems(0.01), platform.name());
            assertEquals("grip", platform.root().name());
            // every part is where its own frame has it: joined at points that are one place on both parts
            for (final Part part : platform.parts()) {
                final Vec3 at = assembled.at(new PartAt(part, Side.MIDDLE));
                assertEquals(0, at.length(), 1e-6, platform.name() + ": " + part.name());
            }
        }
    }

    @Test
    void everyPartIsOfAKindTheRopewaysPartsSay() {
        final RopewayParts.RopewayPart root = new RopewayParts.RopewayPart();
        for (final Carrier carrier : all) {
            for (final Part part : carrier.platform().parts()) {
                assertTrue(part.is(root), carrier.platform().name() + ": " + part.name() + " is of no kind");
            }
        }
        assertEquals(new Ropeways.Chair(), new Chair().kind());
        assertEquals(new Ropeways.Cabin(), new Cabin().kind());
    }

    @Test
    void aChairHasItsEightPartsAndACabinItsTwelveAndBothHangBelowTheRope() {
        assertEquals(8, new Chair().platform().parts().size());
        assertEquals(12, new Cabin().platform().parts().size());
        assertEquals(200, new ChairSpec().wide(), 1e-9);
        assertTrue(new Chair().floor().y() < -300, "the seat is well under the rope");
        assertEquals(-364, new Cabin().floor().y(), 1e-9);
        assertTrue(new Chair(new ChairSpec(6)).platform().parts().stream().anyMatch(part -> part.is(
                new RopewayParts.Footrest())));
    }
}
