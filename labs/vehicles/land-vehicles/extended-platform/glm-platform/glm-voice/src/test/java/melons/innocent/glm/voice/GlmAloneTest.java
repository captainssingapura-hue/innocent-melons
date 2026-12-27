package melons.innocent.glm.voice;

import melons.innocent.core.tick.Tick;
import melons.innocent.extended.alone.EngineAlone;
import melons.innocent.extended.alone.EngineRuns;
import melons.innocent.extended.running.EngineStand;
import melons.innocent.extended.running.StandAsked;
import melons.innocent.extended.running.StandLoad;
import melons.innocent.extended.running.Stood;
import melons.innocent.extended.travel.Posture;
import melons.innocent.parts.core.PartAt;
import melons.innocent.sound.core.Block;
import melons.innocent.sound.core.Playing;
import melons.innocent.sound.voices.EngineFacts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Each of the range's engines by itself: started and measured on the test stand, and its parts turning. */
class GlmAloneTest {

    private static final double STEP = 1.0 / 120;

    private Stood run(final EngineRuns<?> engine, final StandLoad load, final double throttle) {
        final EngineStand stand = new EngineStand(engine.motor(), engine.brake());
        Stood now = new Stood();
        for (int k = 0; k < 6 / STEP; k++) {
            now = stand.stepped(now, new StandAsked(true, throttle, 0, load), STEP);
        }
        return now;
    }

    @ParameterizedTest
    @EnumSource(GlmAlone.class)
    void itStartsAndIdlesAsItIsHeardTo(final GlmAlone which) {
        final EngineRuns<?> engine = which.runs();
        final Stood idling = run(engine, new StandLoad(), 0);
        assertTrue(idling.engine().fires());
        assertEquals(engine.motor().idle(), idling.engine().revs(), 15);
        assertEquals(engine.spec().idle(), engine.motor().idle());
        assertEquals(engine.spec().limit(), engine.motor().limit());
        assertEquals(which.figures().cylinders(), engine.spec().cylinders().size());
        assertTrue(run(engine, new StandLoad(), 1).engine().revs() <= engine.motor().limit() * 1.03, "limited");
    }

    /** Held at a speed: as strong there as what it is after is said to be. */
    @ParameterizedTest
    @CsvSource({"TWIN, 7750, 100", "FOUR, 5000, 180", "FLAT_FOUR, 6500, 220", "FIVE, 5850, 294", "FIVE, 6990, 294",
        "SIX, 5000, 250", "SIX, 6400, 250", "FLAT_SIX, 6500, 283", "EIGHT, 5800, 382"})
    void itPullsAsWhatItIsAfter(final GlmAlone which, final double revs, final double kilowatts) {
        assertEquals(kilowatts, run(which.runs(), new StandLoad(StandLoad.Way.HELD, revs), 1).kilowatts(), 2);
    }

    @ParameterizedTest
    @CsvSource({"TWIN, 140", "FOUR, 370", "FLAT_FOUR, 380", "FIVE, 480", "SIX, 500", "FLAT_SIX, 450", "EIGHT, 650",
        "TWELVE, 605"})
    void itPullsItsHardest(final GlmAlone which, final double metres) {
        assertEquals(metres, which.runs().motor().pulling().most());
    }

    @ParameterizedTest
    @EnumSource(GlmAlone.class)
    void whatTurnsTurnsAndWhatClosesItInDoesNot(final GlmAlone which) {
        final EngineAlone<?> engine = which.alone();
        final Posture rest = engine.turned(0, 0);
        final Posture some = engine.turned(100, 0);
        // all but its valves: one or another of those is open however it stands
        rest.parts().entrySet().stream().filter(e -> !e.getKey().contains("valve"))
                .forEach(e -> assertTrue(e.getValue().moved().at().length() < 1e-9, e.getKey()));
        assertTrue(some.parts().size() > 3 * which.figures().cylinders());
        assertFalse(engine.built().placed().keySet().stream().filter(p -> engine.closing(p.part()))
                .anyMatch(p -> some.parts().containsKey(p.said())));
        engine.built().placed().forEach((part, at) -> part.shape().form().points()
                .forEach(v -> assertTrue(v.y() + at.y() + engine.raised() > 0, part.said())));
    }

    /** Worked flat out it is neither lost nor driven into its limit, and no crackle stands far over the rest. */
    @ParameterizedTest
    @EnumSource(GlmAlone.class)
    void itIsHeardWithoutCrackling(final GlmAlone which) {
        final EngineRuns<?> engine = which.runs();
        for (final double share : new double[] {0.35, 0.6, 0.9}) {
            heard(engine, engine.motor().limit() * share);
        }
    }

    private <S> void heard(final EngineRuns<S> engine, final double revs) {
        final Playing<EngineFacts, S> playing = new Playing<>(engine.voice(1), new EngineFacts(revs));
        double squares = 0;
        double most = 0;
        int all = 0;
        for (int k = 0; k < 240; k++) {
            final Block block = playing.next(new EngineFacts(revs, 1, 1), new Tick(k, 120));
            if (k >= 120) {
                final double[] samples = new double[block.size()];
                block.copied(samples, 0);
                for (final double sample : samples) {
                    squares += sample * sample;
                }
                all += samples.length;
                most = Math.max(most, block.loudest());
            }
        }
        final double loud = Math.sqrt(squares / all);
        assertTrue(loud > 0.06 && loud < 0.4, engine.title() + " at " + revs + ": " + loud);
        assertTrue(most < 0.95 && most < 4.2 * loud, engine.title() + " at " + revs + ": " + most + " over " + loud);
    }

    /** Its throttle shut and kept so, turned slowly or fast, it beats on evenly. */
    @ParameterizedTest
    @EnumSource(GlmAlone.class)
    void itDoesNotBurpWithItsThrottleShut(final GlmAlone which) {
        final EngineRuns<?> engine = which.runs();
        for (final double times : new double[] {1.4, 2, 3, 5}) {
            shut(engine, engine.motor().idle() * times);
        }
    }

    private <S> void shut(final EngineRuns<S> engine, final double revs) {
        final Playing<EngineFacts, S> playing = new Playing<>(engine.voice(1), new EngineFacts(revs, 1, 1));
        for (int k = 0; k < 600; k++) {
            playing.next(k < 120 ? new EngineFacts(revs, 1, 1) : new EngineFacts(revs, 0, 0), new Tick(k, 120));
        }
        double least = 1;
        double most = 0;
        for (int k = 600; k < 960; k += 24) {
            double loudest = 0;
            for (int i = 0; i < 24; i++) {
                loudest = Math.max(loudest, playing.next(new EngineFacts(revs, 0, 0), new Tick(k + i, 120)).loudest());
            }
            least = Math.min(least, loudest);
            most = Math.max(most, loudest);
        }
        assertTrue(most < 0.2 && most < 2.2 * least, engine.title() + " at " + revs + ": " + least + " to " + most);
    }

    /** The belt to the back wheel is the motorcycle's; what drives that, out of the crankcase, is the engine's. */
    @Test
    void theTwinHasNothingOfTheMotorcycles() {
        final List<String> names = GlmAlone.TWIN.alone().built().placed().keySet().stream().map(PartAt::said).toList();
        assertTrue(names.contains("V2 output pulley"));
        assertFalse(names.contains("V2 rear pulley"));
        assertFalse(names.contains("V2 drive belt"));
    }
}
