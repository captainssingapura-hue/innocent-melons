package melons.innocent.terrain.meadow;

import melons.innocent.math.exactness.EachWay;
import melons.innocent.math.exactness.Inexact;
import melons.innocent.terrain.GroundPrint;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The meadow the same on every machine: the same ground each way Java may run, and the same as it has been. */
class SameEverywhereTest {

    /**
     * What each version made of the meadow. If this fails, the land comes out other than it did: if the meadow itself
     * was changed, put what it is now here; if how ground is worked out was, raise {@link GroundPrint#VERSION} too.
     */
    private static final Map<Integer, String> KEPT = Map.of(1, "a75669c7f3461b92");

    /** Says the meadow's fingerprint. */
    static final class Printing {

        public static void main(final String[] args) {
            System.out.println(new Printing().print());
        }

        String print() {
            return new GroundPrint(MeadowFeatures.INSTANCE.features().ground(), 25_000).fingerprint().toString();
        }
    }

    @Test
    void nothingCalledThatNeedNotBeTheSame() {
        assertEquals(List.of(), new Inexact().in(MeadowMap.class));
    }

    @Test
    void theSameGroundEachWayJavaMayRun() {
        new EachWay().said(Printing.class).forEach((way, print) -> assertEquals(new Printing().print(), print, way));
    }

    @Test
    void theSameAsThisVersionHasAlwaysMade() {
        assertEquals(KEPT.get(GroundPrint.VERSION), new Printing().print());
    }
}
