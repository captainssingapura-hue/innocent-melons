package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A figure that draws itself only while it says so; and the view from a figure's own eyes as its head is held. */
class OwnFigureAndGazeTest {

    /** What grounds a flight and can be had as it stood, stepping nothing; its head held as said, if at all. */
    private record Standing(Optional<Gaze> held) implements Grounding {

        @Override
        public Optional<Aloft> walked(final Aloft before, final Step told, final double seconds) {
            return Optional.empty();
        }

        @Override
        public boolean afoot() {
            return false;
        }

        @Override
        public double rise(final double across, final double along) {
            return 0;
        }

        @Override
        public double strode() {
            return 0;
        }

        @Override
        public Optional<Grounding> still() {
            return Optional.of(this);
        }

        @Override
        public Optional<Gaze> gaze(final double blend) {
            return held;
        }
    }

    /** A figure that would draw itself, drawing or not. */
    private record Worn(boolean draws) implements SelfDrawn {

        @Override
        public void carded(final Card card, final Laid laid) {
        }

        @Override
        public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        }

        @Override
        public Vec3 eyes(final Flier flier) {
            return flier.shown().feet();
        }

        @Override
        public double head() {
            return 170;
        }

        @Override
        public void uncarded() {
        }
    }

    private Flown flown(final Grounding grounding, final boolean draws) {
        return new Flown(new Scripted(":1"), Optional.empty(), Optional.of(new Skies(new Asked(1))), (x, z) -> 0,
                new Bot(), new Aloft(new Vec3(0, 100, 0), 0, 3), (from, to) -> to, grounding, Optional.of(new Worn(
                        draws)));
    }

    @Test
    void aFigureThatIsNotDrawingIsNeitherDrawnNorHandedOverAndTheFlightsOwnBotIsDrawnAsIfThereWereNone() {
        final Flown plain = flown(new Standing(Optional.empty()), false);
        plain.stepped(1.0 / 120);
        assertTrue(!plain.figures(1).isEmpty(), "the bot is drawn");
        assertTrue(((FlownPicture) plain.pictured(1).orElseThrow()).figure().isEmpty(), "and no other with it");
        final Flown worn = flown(new Standing(Optional.empty()), true);
        worn.stepped(1.0 / 120);
        assertTrue(worn.figures(1).isEmpty(), "worn, it is drawn in the bot's place");
        assertTrue(((FlownPicture) worn.pictured(1).orElseThrow()).figure().isPresent());
    }

    @Test
    void theViewFromItsOwnEyesIsTakenFromHowItsHeadIsHeld() {
        // on its back: its face up, the crown of its head toward ahead
        final Gaze up = new Gaze(new Vec3(0, 70, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1));
        final Camera lying = new Chasing().own(up);
        assertEquals(1, lying.ahead().y(), 1e-9, "it looks up");
        assertEquals(1, lying.up().z(), 1e-9, "the crown of its head is up in the picture");
        assertEquals(0, lying.right().dot(lying.ahead()), 1e-9);
        assertEquals(0, lying.eye().minus(up.eyes()).length(), 1);
        // seated, its head turned a quarter to its right: it looks that way, level
        final Camera seated = new Chasing().own(new Gaze(new Vec3(0, 130, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0)));
        assertEquals(1, seated.ahead().x(), 1e-9);
        assertEquals(1, seated.up().y(), 1e-9);
    }
}
