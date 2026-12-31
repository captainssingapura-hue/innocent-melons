package melons.innocent.demos.resort;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Surveyed;
import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Sited;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A lift's stations on the resort's own land, sited as buildings: proved by geometry, with no card. */
class StationsSitedTest {

    @Test
    void eachStationsGroundworkLevelsItsGroundDigsItsBayAndBearsItsPosts() throws IOException {
        final ResortOpen open = new ResortOpen();
        assumeTrue(new Surveyed(open.place()).had() && new KeptLand(open.place()).had(),
                "its heights are not in the cache, or its leaves have not been filled");
        final RealLand land = new ResortBase().land();
        final ResortLifts lifts = new ResortLifts(open.place(), land.relief());
        final List<Sited.Asked> asked = lifts.stations(lifts.ropeways(List.of("帅索")));
        assertEquals(2, asked.size());
        final Sited sited = new Composed(new ResortBase().base(land, lifts.kinds(), asked)).sited();
        assertEquals(2, sited.plots().size());
        for (final Sited.Plot plot : sited.plots()) {
            assertEquals(List.of(), new Borne(sited.bears(plot), sited.anchors(plot), sited.relief(), plot.site())
                    .problems(), plot.name() + " is borne");
            final double level = plot.site().foot();
            // on the platform beside the bay the land is no higher than the floor; in the bay it is a metre lower
            final Spot beside = plot.site().onLand(600, 0);
            assertTrue(sited.relief().high(beside.across(), beside.along()) <= level + 1, plot.name()
                    + ": the land under its platform is levelled");
            final Spot bay = plot.site().onLand(0, 100);
            final double dug = level - sited.relief().high(bay.across(), bay.along());
            assertTrue(dug >= 100, plot.name() + ": its bay is dug a metre and more: " + dug);
            final double before = land.relief().high(bay.across(), bay.along());
            assertTrue(before > sited.relief().high(bay.across(), bay.along()), plot.name() + ": dug out of the"
                    + " land as it lay");
        }
    }
}
