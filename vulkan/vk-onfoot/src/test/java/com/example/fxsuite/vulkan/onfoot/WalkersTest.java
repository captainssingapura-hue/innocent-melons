package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Bot;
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
 * A walk's figure and the row that walks beside it: a bot with a sword, a bot with a melon, and two legs carrying
 * a gun. Each is a walker of its own, set down a metre and a half further to the figure's right and asked the
 * same at every tick: they go where it goes and keep their places, on feet of their own that stay where they are
 * put. What each holds is its own: the bare-handed figure swings both arms, the sword has one hand, the melon
 * both, and the legs are told of hands they have not and take no notice. Put to a march, all of them march, at
 * the drill's pace and in step. Said in a walk's words, a sword, a melon and a gun are kinds of hold and the
 * marches are ways of going, stepped through in turn.
 */
class WalkersTest {

    private Stage walked(final String held, final Gaits gait, final int ticks, final Wish wish) {
        final Stage stage = new OnBlocks();
        stage.sized(new Bot().sizes());
        stage.beside(new Row().beside());
        stage.marching(gait.leaf());
        stage.holding(new Held(held).kinds());
        stage.set(new Spot(0, 0, 0), 0);
        for (int tick = 0; tick < ticks; tick++) {
            stage.ticked(wish);
        }
        return stage;
    }

    @Test
    void theRowBesideItGoesWhereItGoesEachKeepingItsPlaceOnFeetOfItsOwn() {
        final Stage stage = walked("", new Gaits("walk"), 360, new Wish(1, 0, 0, true, false));
        final Standing figure = stage.standing();
        assertTrue(figure.feet().along() > 1_500, "it has run on: " + figure.feet().along());
        assertEquals(3, stage.companions().size());
        final OnFeet its = assertInstanceOf(OnFeet.class, figure.posture());
        for (int place = 0; place < 3; place++) {
            final Standing beside = stage.companions().get(place);
            assertEquals(150.0 * (place + 1), beside.feet().across() - figure.feet().across(), 1e-6,
                    "a metre and a half further to its right");
            assertEquals(figure.feet().along(), beside.feet().along(), 1e-6, "and abreast of it");
            final OnFeet theirs = assertInstanceOf(OnFeet.class, beside.posture());
            assertEquals(150.0 * (place + 1), theirs.tread().orElseThrow().left().at().across()
                    - its.tread().orElseThrow().left().at().across(), 1e-6, "their feet on their own ground");
            assertEquals(its.strode(), theirs.strode(), 1e-9, "in step with it");
        }
    }

    @Test
    void eachHoldsItsOwnBareHandsASwordAMelonAndNoHandsAtAll() {
        final Stage stage = walked("", new Gaits("walk"), 2, new Wish());
        assertInstanceOf(Swinging.class, stage.standing().hands().right(), "the figure, bare-handed");
        assertInstanceOf(Holding.class, stage.companions().get(0).hands().right(), "the sword has one hand");
        assertInstanceOf(Swinging.class, stage.companions().get(0).hands().left());
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().left(), "the melon both");
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().right());
        assertInstanceOf(Swinging.class, stage.companions().get(2).hands().right(), "the legs none");
        final Row row = new Row();
        final Standing sword = stage.companions().get(0);
        final Standing melon = stage.companions().get(1);
        final Standing legs = stage.companions().get(2);
        final int bare = new Bot().held(sword.posture(), sword.hands()).size();
        assertEquals(bare + 4, row.held(0, sword.posture(), sword.hands()).size(), "a sword of four parts");
        assertTrue(row.held(1, melon.posture(), melon.hands()).size() > bare + 4, "a melon of slices");
        assertTrue(row.held(2, legs.posture(), legs.hands()).size() < bare, "and legs with a gun, no arms");
    }

    @Test
    void putToAMarchAllOfThemMarchAtTheDrillsPaceEachKeepingWhatItHolds() {
        final Stage stage = walked("", new Gaits("zhengbu"), 480, new Wish(1, 0, 0, true, false));
        assertEquals(112.0 / 60 * 75, stage.standing().going().length(), 0.5);
        for (final Standing beside : stage.companions()) {
            assertEquals(stage.standing().going().length(), beside.going().length(), 1e-6, "all at one pace");
        }
        assertInstanceOf(Swinging.class, stage.standing().hands().left(), "a march leaves its arms free for now");
        assertInstanceOf(Holding.class, stage.companions().get(0).hands().right(), "the sword keeps its hand");
        assertInstanceOf(Swinging.class, stage.companions().get(0).hands().left(), "and the other arm is free");
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().left(), "the melon keeps both");
        stage.marching(new Gaits("walk").leaf());
        for (int tick = 0; tick < 480; tick++) {
            stage.ticked(new Wish(1, 0, 0, true, false));
        }
        assertEquals(760, stage.standing().going().length(), 1, "and put back to a walk, they run again");
    }

    @Test
    void aSwordAMelonAndAGunAreKindsOfHoldAndTheMarchesAreSteppedThroughInTurn() {
        assertEquals(List.of(), new Held("").kinds());
        assertEquals(List.of(new Movements.GenericOneHanded(), new Movements.GenericCarry()),
                new Held("sword+melon").kinds());
        assertEquals(List.of(new Movements.GenericTwoHanded()), new Held(" Gun ").kinds());
        final Stage both = walked("sword+melon", new Gaits("walk"), 2, new Wish());
        assertEquals(1, both.standing().hands().warned().size(), "the right hand is wanted twice, and it is said");
        final Gaits walk = new Gaits("walk");
        assertEquals(new Movements.GenericWalk(), walk.leaf());
        assertEquals(new Movements.QuickMarch(), walk.next().leaf());
        assertEquals(new Movements.ParadeStep(), walk.next().next().leaf());
        assertEquals(new Movements.BritishQuickMarch(), walk.next().next().next().leaf());
        assertEquals(new Movements.BritishSlowMarch(), new Gaits("slow").leaf());
        assertEquals(walk, new Gaits("slow").next(), "and round to the walk again");
    }

    @Test
    void aStageThatHasNobodyBesideItsFigureSaysSo() {
        final Stage stage = new OnBlocks();
        stage.set(new Spot(0, 0, 0), 0);
        stage.ticked(new Wish());
        assertTrue(stage.companions().isEmpty());
    }
}
