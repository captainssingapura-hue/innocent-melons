package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Played;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.gauges.Gauges;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TickerTest {

    /** A wall clock a test moves: waiting for a moment is being there. */
    private static final class Moved implements Wall {

        private long now = 1_000_000_000L;

        @Override
        public long now() {
            return now;
        }

        @Override
        public void waited(final long moment) {
            now = Math.max(now, moment);
        }

        void on(final long nanos) {
            now += nanos;
        }
    }

    @Test
    void aSecondOfTheWallClockIsOneHundredAndTwentyTicksEachOneStepOfTheRun() {
        final Moved wall = new Moved();
        final Counted run = new Counted(new Played(), false);
        final Ticker ticker = new Ticker(run, new Gauges(wall::now), wall);
        final long began = wall.now();
        for (int one = 0; one < 120; one++) {
            ticker.ticked();
        }
        assertEquals(120, run.steps());
        assertEquals(began + 1_000_000_000L, wall.now());
    }

    @Test
    void ticksFallenBehindAreMadeUpAtOnceATenthOfASecondsAtMostAndTheRestLetGo() {
        final Moved wall = new Moved();
        final Counted run = new Counted(new Played(), false);
        final Gauges gauges = new Gauges(wall::now);
        final Ticker ticker = new Ticker(run, gauges, wall);
        ticker.ticked();
        wall.on(52_000_000L);
        ticker.ticked();
        assertEquals(1 + 6, run.steps(), "fifty-two thousandths on: the tick due and five more, at once");
        wall.on(1_000_000_000L);
        ticker.ticked();
        assertEquals(7 + 12, run.steps(), "a second late: twelve made");
        assertEquals(7 + 12 + 108, ticker.ticks(), "and a hundred and eight let go");
        assertTrue(gauges.said().getFirst().contains("let 108 ticks go"), gauges.toString());
    }

    @Test
    void pausedItStandsWhereItIsAndGoesOnFromThereAsIfNoTimeHadGoneBy() {
        final Moved wall = new Moved();
        final Counted run = new Counted(new Played(), false);
        final Gauges gauges = new Gauges(wall::now);
        final Ticker ticker = new Ticker(run, gauges, wall);
        ticker.ticked();
        wall.on(8_333_333L / 2);
        ticker.paused(true);
        for (int one = 0; one < 1_000; one++) {
            ticker.ticked();
        }
        assertEquals(1, run.steps(), "five seconds, and no step");
        assertEquals(0.5, ticker.held(0), 1e-6, "and half way on to the next all the while");
        ticker.hold().let();
        ticker.paused(false);
        assertEquals(0.5, ticker.held(0), 1e-6);
        ticker.hold().let();
        ticker.ticked();
        assertEquals(2, run.steps());
        assertEquals(2, ticker.ticks(), "none let go");
        assertTrue(gauges.said().stream().noneMatch(line -> line.contains("let")), gauges.toString());
    }

    @Test
    void pausedItTakesOneStepWhereThatIsAskedForAndNoneOfItsTicksIsLostForIt() {
        final Moved wall = new Moved();
        final Counted run = new Counted(new Played(), false);
        final Ticker ticker = new Ticker(run, new Gauges(wall::now), wall);
        ticker.ticked();
        ticker.paused(true);
        ticker.once();
        ticker.ticked();
        assertEquals(2, run.steps());
        ticker.paused(false);
        ticker.ticked();
        assertEquals(3, run.steps());
    }

    @Test
    void aPictureIsDrawnAsFarOnAsTheWallClockIsIntoTheTickAfterTheLastMade() {
        final Moved wall = new Moved();
        final Ticker ticker = new Ticker(new Counted(new Played(), false), new Gauges(wall::now), wall);
        ticker.ticked();
        assertEquals(0, ticker.held(0), 1e-9);
        ticker.hold().let();
        wall.on(8_333_333L / 2);
        assertEquals(0.5, ticker.held(0), 1e-6);
        ticker.hold().let();
        wall.on(8_333_333L);
        assertEquals(1, ticker.held(0), 1e-9, "never further than the next tick");
        ticker.hold().let();
    }

    @Test
    void aTickThatFailsEndsTheSimulationAndWhatFailedItIsThrownOnThePicturesThread() throws InterruptedException {
        final IllegalStateException astray = new IllegalStateException("the replay has gone astray at step 5");
        final Counted run = new Counted(new Played(), false).failing(step -> {
            if (step == 5) {
                throw astray;
            }
        });
        try (Ticker ticker = new Ticker(run, new Gauges())) {
            ticker.begun();
            final long until = System.nanoTime() + 5_000_000_000L;
            while (!ticker.over() && System.nanoTime() < until) {
                Thread.sleep(5);
            }
            assertTrue(ticker.over());
            assertSame(astray, assertThrows(IllegalStateException.class, ticker::checked));
        }
    }

    @Test
    void whatIsPressedIsSteppedOnceAndTheMouseSummedThoughThePicturesHandItOverAtAnotherRate()
            throws InterruptedException {
        final Played played = new Played();
        final Counted run = new Counted(played, false);
        final Ticker ticker = new Ticker(run, new Gauges());
        try (ticker) {
            ticker.begun();
            for (int picture = 0; picture < 30; picture++) {
                ticker.hold().held();
                played.told(Set.of("W"), List.of("SPACE"), 1.5, 0.25, 1);
                ticker.hold().let();
                Thread.sleep(33);
            }
            Thread.sleep(60);
        }
        final List<Step> told = run.told();
        assertEquals(30, told.stream().mapToLong(step -> step.pressed().stream().filter("SPACE"::equals).count())
                .sum());
        assertEquals(45, told.stream().mapToDouble(Step::turn).sum(), 1e-9);
        assertEquals(7.5, told.stream().mapToDouble(Step::tilt).sum(), 1e-9);
        assertEquals(30, told.stream().mapToDouble(Step::scrolled).sum(), 1e-9);
        assertTrue(told.size() > 100, "ticks went on at their own rate: " + told.size());
    }

    @Test
    void everyPictureReadsItsRunOfOneMomentWhetherTheRunIsHeldOrHandsOverAValue() {
        for (final boolean hands : new boolean[] {false, true}) {
            final Counted run = new Counted(new Played(), hands);
            try (Ticker ticker = new Ticker(run, new Gauges())) {
                ticker.begun();
                final Held held = ticker.hold();
                final long until = System.nanoTime() + 1_500_000_000L;
                int pictures = 0;
                while (System.nanoTime() < until) {
                    held.held();
                    final double blend = ticker.held(0);
                    final Pictured pictured = run.pictured(blend).orElseGet(() -> new Asking(run, blend));
                    if (hands) {
                        held.let();
                    }
                    final Camera camera = pictured.camera();
                    final long later = System.nanoTime() + 200_000;
                    while (System.nanoTime() < later) {
                        Thread.onSpinWait();
                    }
                    final double stands = pictured.figures().getFirst().stands().at(0, 3);
                    final double blended = pictured.figures().getFirst().stands().at(1, 3);
                    held.let();
                    assertEquals(camera.eye().x(), stands, "one step for the camera and the figure");
                    assertEquals(camera.eye().y(), blended, "one share of the way on");
                    pictures++;
                }
                assertTrue(pictures > 1000 && run.steps() > 120, pictures + " pictures, " + run.steps() + " steps");
            }
        }
    }
}
