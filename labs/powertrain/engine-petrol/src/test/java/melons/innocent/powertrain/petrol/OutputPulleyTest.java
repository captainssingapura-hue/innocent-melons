package melons.innocent.powertrain.petrol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Where a twin gives its turning out: at its crankcase's back end, the bike's right, the clutch and the cam chains at
 * its front end, the bike's left; and only a twin does.
 */
class OutputPulleyTest {

    private final EngineRange range = new EngineRange();

    @Test
    void atTheBackEndAwayFromTheClutchAndTheCamChains() {
        final EngineFigures v2 = range.v2();
        assertTrue(new OutputPulley(v2).plane() > v2.length(), "past the crankcase's back end");
        assertTrue(new ClutchCover(v2).face() < 0 && new TimingCover(v2).face() < 0, "those at its front end");
    }

    @Test
    void onlyATwins() {
        for (final EngineFigures e : range.all()) {
            assertEquals(e.twin() ? 1 : 0, new Drives(e).count() - new TimingDrive(e).count(), e.name());
        }
    }
}
