package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.bench.subject.GunBot;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.Swinging;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Movements;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A walk's figure and the legs that walk beside it. The legs are a walker of their own, set down a metre and a
 * half to the figure's right and asked the same at every tick: they go where it goes and keep their place beside
 * it, on feet of their own that stay where they are put. What the figure holds is its own: a sword has its right
 * hand, and the legs beside it, which have no hands, are told of none. Said in a walk's words, a sword, a melon
 * and a gun are kinds of hold, in the order they are said.
 */
class WalkersTest {

    private Stage walked(final List<String> held, final int ticks, final Wish wish) {
        final Stage stage = new OnBlocks();
        stage.sized(new Bot().sizes());
        stage.beside(new GunBot().sizes());
        stage.holding(new Held(String.join("+", held)).kinds());
        stage.set(new Spot(0, 0, 0), 0);
        for (int tick = 0; tick < ticks; tick++) {
            stage.ticked(wish);
        }
        return stage;
    }

    @Test
    void theLegsBesideItGoWhereItGoesAndKeepTheirPlaceOnFeetOfTheirOwn() {
        final Stage stage = walked(List.of(), 360, new Wish(1, 0, 0, true, false));
        final Standing figure = stage.standing();
        final Standing legs = stage.companion().orElseThrow();
        assertTrue(figure.feet().along() > 1_500, "it has run on: " + figure.feet().along());
        assertEquals(150, legs.feet().across() - figure.feet().across(), 1e-6, "a metre and a half to its right");
        assertEquals(figure.feet().along(), legs.feet().along(), 1e-6, "and abreast of it");
        final OnFeet theirs = assertInstanceOf(OnFeet.class, legs.posture());
        final OnFeet its = assertInstanceOf(OnFeet.class, figure.posture());
        assertEquals(150, theirs.tread().orElseThrow().left().at().across()
                - its.tread().orElseThrow().left().at().across(), 1e-6, "their feet on their own ground");
        assertEquals(its.strode(), theirs.strode(), 1e-9, "in step with it");
    }

    @Test
    void whatTheFigureHoldsIsItsOwnAndTheLegsAreToldOfNone() {
        final Stage stage = walked(List.of("sword"), 2, new Wish());
        assertInstanceOf(Holding.class, stage.standing().hands().right());
        assertInstanceOf(Swinging.class, stage.standing().hands().left());
        assertInstanceOf(Swinging.class, stage.companion().orElseThrow().hands().right());
    }

    @Test
    void aSwordAMelonAndAGunAreKindsOfHoldInTheOrderTheyAreSaid() {
        assertEquals(List.of(), new Held("").kinds());
        assertEquals(List.of(new Movements.GenericOneHanded(), new Movements.GenericCarry()),
                new Held("sword+melon").kinds());
        assertEquals(List.of(new Movements.GenericTwoHanded()), new Held(" Gun ").kinds());
        final Stage both = walked(List.of("sword", "melon"), 2, new Wish());
        assertEquals(1, both.standing().hands().warned().size(), "the right hand is wanted twice, and it is said");
    }

    @Test
    void aStageThatHasNobodyBesideItsFigureSaysSo() {
        final Stage stage = new OnBlocks();
        stage.set(new Spot(0, 0, 0), 0);
        stage.ticked(new Wish());
        assertTrue(stage.companion().isEmpty());
    }
}
