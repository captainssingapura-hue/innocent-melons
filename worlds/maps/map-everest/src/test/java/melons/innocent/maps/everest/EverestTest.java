package melons.innocent.maps.everest;

import melons.innocent.demos.everest.OnEverest;
import melons.innocent.grounds.real.KeptLand;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Sited;
import melons.innocent.maps.land.Spot;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Another place's map, of the same making: what is built in the walk is on it, and its highest peak is where Everest
 * is. Passed over where the elevation files have not been fetched.
 */
class EverestTest {

    private Everest everest() throws IOException {
        Assumptions.assumeTrue(new KeptLand(new Place("everest")).had(), "Everest's leaves have not been filled");
        return new Everest();
    }

    @Test
    void whatIsBuiltInTheWalkIsOnTheMap() throws IOException {
        final Everest everest = everest();
        final Base base = everest.chart().base();
        final List<Sited.Asked> walked = new OnEverest(everest.map().real(), new Tower()).composed();
        assertEquals(walked.stream().map(Sited.Asked::said).toList(), base.composed().stream().map(Sited.Asked::said)
                .toList());
        assertEquals(walked.getFirst().across(), base.composed().getFirst().across(), 1e-6);
        assertEquals(walked.getFirst().along(), base.composed().getFirst().along(), 1e-6);
    }

    @Test
    void itsHighestPeakIsWhereEverestIs() throws IOException {
        final Everest everest = everest();
        final List<Spot> named = everest.map().signed().named();
        Assumptions.assumeTrue(!named.isEmpty(), "the peaks' names have not been fetched");
        assertEquals(8_849, named.getFirst().metres().orElseThrow(), 5);
        assertEquals(27.9881, everest.map().real().place().north(named.getFirst().z()), 0.003);
        assertEquals(86.9250, everest.map().real().place().east(named.getFirst().x()), 0.003);
    }
}
