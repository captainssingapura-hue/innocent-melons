package melons.innocent.beijing.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The specification of the 2nd Ring and Chang'an Avenue joined: sound, and each road where the next one is. */
class JoinedTest {

    /** How near is near enough to be built, in centimetres. */
    private static final double NEAR = 10;

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Network network = new Rings().joined();
    private final Layout layout = new Layout(network, standards);

    // known to fail: 59 junctions where 55 are looked for
    @Tag("failing")
    @Test
    void nothingWrongBetweenThem() {
        assertEquals(List.of(), network.problems());
        assertEquals(55, network.junctions().size());
        assertEquals(List.of(), new Soundness(standards).faults(network).stream().map(Fault::said).toList());
    }

    /** Every road comes out where the one it joins is, and at its mouth at a junction: there, and as high. */
    @Test
    void eachWhereTheNextIs() {
        assertEquals(List.of(), layout.joined().stream().filter(one -> one.off() > NEAR || Math.abs(one.over()) > NEAR
                || Math.abs(one.aside()) > 0.1).toList());
        assertEquals(List.of(), layout.arrived().stream().filter(one -> one.off() > NEAR || Math.abs(one.over()) > NEAR
                || Math.abs(one.aside()) > 0.1).toList());
    }

    /** Where the ring comes back to its beginning it is as high, and goes the same way. */
    @Test
    void theRingComesBack() {
        for (final String road : List.of("2nd Ring 1", "2nd Ring 2")) {
            final Alignment line = layout.lines().get(road);
            final Pose start = line.at(0);
            final Pose end = line.end();
            assertTrue(Math.hypot(end.x() - start.x(), end.z() - start.z()) < 2, road);
            assertEquals(start.up(), end.up(), 5, road);
            assertEquals(0, Math.IEEEremainder(end.heading() - start.heading(), 360), 0.05, road);
            assertTrue(network.road(road).orElseThrow().finish() instanceof End.Round, road);
        }
    }
}
