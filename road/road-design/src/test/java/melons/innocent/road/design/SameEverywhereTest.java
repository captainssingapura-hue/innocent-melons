package melons.innocent.road.design;

import melons.innocent.math.exactness.EachWay;
import melons.innocent.math.exactness.Inexact;
import melons.innocent.road.core.Eased;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standard;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Roads laid out the same on every machine: nothing called that need not be, the same fingerprints each way Java may
 * run, and the same as they have had since this version of the working out was made.
 */
class SameEverywhereTest {

    /**
     * What each version made of the small network. If this fails and the change was meant, a road anywhere may come out
     * other than it did: raise {@link Layout#VERSION}, and put what it makes here.
     */
    private static final Map<Integer, String> KEPT = Map.of(1,
            "main ed9a0aa3c3d62514 ramp 4058ef351cdb80eb spur c66aee35fd9bc40f");

    private final Wound wound = new Wound();

    @Test
    void nothingCalledThatNeedNotBeTheSame() {
        assertEquals(List.of(), Stream.of(Eased.class, Network.class, Standard.class, Layout.class)
                .flatMap(one -> new Inexact().in(one).stream()).toList());
    }

    @Test
    void theSameFingerprintsEachWayJavaMayRun() {
        final Map<String, String> said = new EachWay().said(Wound.class);
        said.forEach((way, prints) -> assertEquals(wound.prints(), prints, way));
    }

    @Test
    void theSameAsThisVersionHasAlwaysMade() {
        assertEquals(List.of(), wound.network().problems());
        assertEquals(KEPT.get(Layout.VERSION), wound.prints());
    }

    @Test
    void aRoadTheSameWithOnlyThoseItHangsFrom() {
        final Network whole = wound.network();
        final Layout all = wound.layout(whole.roads());
        final Layout some = wound.layout(whole.roads().stream().filter(road -> !road.name().equals("spur")).toList());
        assertEquals(2, some.lines().size());
        assertEquals(all.lines().get("ramp").fingerprint(), some.lines().get("ramp").fingerprint());
    }
}
