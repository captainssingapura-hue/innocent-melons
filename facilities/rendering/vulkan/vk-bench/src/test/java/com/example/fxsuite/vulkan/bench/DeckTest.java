package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Recordings;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Take;
import com.example.fxsuite.vulkan.bench.play.Where;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a run is recorded by: a stretch of it saved while it goes on, with all that was before it; found again only in
 * a scene of the same; told again step for step, the place's dials turned as they were and put back afterwards.
 */
class DeckTest {

    @TempDir
    Path folder;

    @Test
    void whatIsRecordedIsKeptFromWhereItBeganWithAllBeforeItWhileTheRunGoesOn() {
        final Deck deck = deck();
        try (Keeping keeping = new Keeping(folder.resolve("run.walk"), "somewhere")) {
            deck.begun(keeping, "the park");
            stepped(keeping, 1, 200, "W");
            deck.record();
            assertTrue(deck.recording());
            stepped(keeping, 201, 500, "S");
            deck.recorded();
            assertFalse(deck.recording());
            stepped(keeping, 501, 600, "D");
            deck.whole();
        }
        final List<Take> takes = deck.takes();
        assertEquals(2, takes.size());
        final Take take = takes.stream().filter(one -> one.from() > 0).findFirst().orElseThrow();
        assertEquals(List.of(200L, 500L, "the park"), List.of(take.from(), take.to(), take.about()));
        final Replayed again = new Replayed(take.file());
        assertEquals(500, again.length());
        assertEquals(Set.of("W"), again.step(200, 1).held());
        assertEquals(Set.of("S"), again.step(500, 1).held());
        assertEquals(new Where(480, 0, 0), again.check(480).orElseThrow());
        assertEquals(600, takes.stream().filter(one -> one.from() == 0).findFirst().orElseThrow().to());
    }

    @Test
    void aTakeIsFoundOnlyInASceneOfTheSameAndNoMoreOnceDeleted() {
        final Deck deck = deck();
        final Deck other = deck();
        try (Keeping keeping = new Keeping(folder.resolve("run.walk"), "somewhere")) {
            deck.begun(keeping, "the park");
            other.begun(keeping, "the ridge");
            stepped(keeping, 1, 10, "W");
            deck.whole();
        }
        assertEquals(1, deck.takes().size());
        assertEquals(List.of(), other.takes());
        deck.deleted(deck.takes().getFirst());
        assertEquals(List.of(), deck.takes());
    }

    @Test
    void thePlacesDialsAreTurnedAsTheyWereBeforeTheSameStepsAndPutBackAfterwards() {
        final Dial ground = new Dial("Ground", List.of("Dry", "Wet", "Snow"), 1);
        final Dial asking = new Dial("Go to", List.of("The start", "The top"));
        final Deck deck = deck();
        final Played played = new Played();
        try (Keeping keeping = new Keeping(folder.resolve("run.walk"), "somewhere")) {
            deck.begun(keeping, "the park");
            final Noting noting = new Noting(played, keeping);
            noting.dials(List.of(ground, asking));
            for (int step = 1; step <= 30; step++) {
                if (step == 11) {
                    ground.set(2);
                    asking.chosen(1);
                }
                keeping.kept(step, noting.step(step, 1), new Where(step, 0, 0));
            }
            deck.whole();
        }
        ground.set(0);
        final Turning turning = new Turning(new Replayed(deck.takes().getFirst().file()));
        turning.dials(List.of(ground, asking));
        turning.step(1, 1);
        assertEquals(1, ground.step());
        for (int step = 2; step <= 10; step++) {
            turning.step(step, 1);
        }
        assertEquals(List.of(1, 1L), List.of(ground.step(), asking.asks()));
        turning.step(11, 1);
        assertEquals(List.of(2, 2L, 1), List.of(ground.step(), asking.asks(), asking.step()));
        turning.back();
        assertEquals(0, ground.step());
        // for a film that is drawn finer than the run was, what is only of that is left as it stands
        final Turning finely = new Turning(new Replayed(deck.takes().getFirst().file()), true);
        final Dial off = new Dial("How far off", 0, 100, 90).ofFineness();
        finely.dials(List.of(off, asking));
        finely.step(1, 1);
        finely.step(11, 1);
        assertEquals(List.of(90.0, 3L), List.of(off.value(), asking.asks()));
    }

    @Test
    void whileATakeIsGoneThroughNothingElseIsBegunAndTheRunIsPausedAfterIt() {
        final Deck deck = deck();
        try (Keeping keeping = new Keeping(folder.resolve("run.walk"), "somewhere")) {
            deck.begun(keeping, "the park");
            stepped(keeping, 1, 10, "W");
            deck.whole();
            final Take again = deck.takes().getFirst();
            deck.paused(true);
            deck.wanted(again);
            assertEquals(Optional.of(again), deck.taken());
            assertFalse(deck.paused(), "it is played, not paused");
            deck.record();
            deck.wanted(again);
            assertFalse(deck.recording());
            assertEquals(Optional.empty(), deck.taken());
            deck.end();
            assertTrue(deck.ending());
            deck.over("Left");
            assertTrue(deck.paused() && !deck.again() && !deck.ending());
            assertEquals("Left", deck.said());
        }
    }

    private void stepped(final Keeping keeping, final long from, final long to, final String key) {
        for (long step = from; step <= to; step++) {
            keeping.kept(step, new Step(Set.of(key), List.of(), 0, 0, false, 0, 0, false), new Where(step, 0, 0));
        }
    }

    /** One whose takes are written at once. */
    private Deck deck() {
        assertTrue(Files.isDirectory(folder));
        return new Deck(new Recordings(folder.resolve("takes")), Runnable::run);
    }
}
