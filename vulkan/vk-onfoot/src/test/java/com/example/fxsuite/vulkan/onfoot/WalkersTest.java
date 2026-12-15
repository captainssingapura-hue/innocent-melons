package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Bot;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Holding;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.Swinging;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import melons.innocent.physics.existences.Movements;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a walk on the core's walker is tried with. The few: the four kinds of figure abreast, each a walker of its
 * own set down a metre and a half further to the figure's right and asked the same at every tick, so they go
 * where it goes and keep their places on feet of their own; each holds its own, bare hands, a sword, a melon and
 * no hands at all; and put to a march, all of them march. The single: one figure of the kind said, with melons
 * and small boxes loose, which come down and come to rest as loose things do. The crowd: as many as said, in
 * ranks. Said in a walk's words, a sword, a melon and a gun are kinds of hold and the marches are ways of going.
 */
class WalkersTest {

    private final Drawn drawn = new Drawn(new Bot());

    private Stage walked(final Trial trial, final String held, final Gaits gait, final int ticks, final Wish wish) {
        final Stage stage = new OnBlocks();
        stage.sized(drawn.sizes(trial.lead()));
        stage.beside(drawn.beside(trial));
        stage.marching(gait.leaf());
        stage.holding(held.isEmpty() ? trial.lead().holds() : new Held(held).kinds());
        stage.set(new Spot(0, 0, 0), 0);
        stage.strewn(trial.strewn().stream().map(loose -> new Strewn(loose.rigid(),
                new Placed(new Spot(loose.right(), loose.up(), loose.ahead())))).toList());
        for (int tick = 0; tick < ticks; tick++) {
            stage.ticked(wish);
        }
        return stage;
    }

    private Trial few() {
        return new Trials("few", "bare", 24).of();
    }

    @Test
    void theFewGoWhereTheFigureGoesEachKeepingItsPlaceOnFeetOfItsOwn() {
        final Stage stage = walked(few(), "", new Gaits("walk"), 360, new Wish(1, 0, 0, true, false));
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
        final Stage stage = walked(few(), "", new Gaits("walk"), 2, new Wish());
        assertInstanceOf(Swinging.class, stage.standing().hands().right(), "the figure, bare-handed");
        assertInstanceOf(Holding.class, stage.companions().get(0).hands().right(), "the sword has one hand");
        assertInstanceOf(Swinging.class, stage.companions().get(0).hands().left());
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().left(), "the melon both");
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().right());
        assertInstanceOf(Swinging.class, stage.companions().get(2).hands().right(), "the legs none");
        final Standing sword = stage.companions().get(0);
        final Standing melon = stage.companions().get(1);
        final Standing legs = stage.companions().get(2);
        final int bare = new Bot().held(sword.posture(), sword.hands()).size();
        assertEquals(bare + 4, drawn.held(Kind.SWORD, Kind.SWORD.holds(), sword.posture(), sword.hands()).size(),
                "a sword of four parts");
        assertTrue(drawn.held(Kind.MELON, Kind.MELON.holds(), melon.posture(), melon.hands()).size() > bare + 4,
                "a melon of slices");
        assertTrue(drawn.held(Kind.GUN, Kind.GUN.holds(), legs.posture(), legs.hands()).size() < bare,
                "and legs with a gun, no arms");
    }

    @Test
    void putToAMarchAllOfThemMarchAtTheDrillsPaceEachKeepingWhatItHolds() {
        final Stage stage = walked(few(), "", new Gaits("zhengbu"), 480, new Wish(1, 0, 0, true, false));
        assertEquals(112.0 / 60 * 75, stage.standing().going().length(), 0.5);
        for (final Standing beside : stage.companions()) {
            assertEquals(stage.standing().going().length(), beside.going().length(), 1e-6, "all at one pace");
        }
        assertInstanceOf(Swinging.class, stage.standing().hands().left(), "a march leaves its arms free for now");
        assertInstanceOf(Holding.class, stage.companions().get(0).hands().right(), "the sword keeps its hand");
        assertInstanceOf(Holding.class, stage.companions().get(1).hands().left(), "the melon keeps both");
        stage.marching(new Gaits("walk").leaf());
        for (int tick = 0; tick < 480; tick++) {
            stage.ticked(new Wish(1, 0, 0, true, false));
        }
        assertEquals(760, stage.standing().going().length(), 1, "and put back to a walk, they run again");
    }

    @Test
    void theSingleIsOneFigureOfTheKindSaidWithLooseThingsThatComeDownAndComeToRest() {
        final Trial gun = new Trials("single", "gun", 24).of();
        assertEquals(Kind.GUN, gun.lead(), "the figure may be the gun's legs");
        assertInstanceOf(Swinging.class, walked(gun, "", new Gaits("walk"), 2, new Wish()).standing().hands().right(),
                "which hold nothing");
        final Trial single = new Trials("single", "sword", 24).of();
        assertEquals(Kind.SWORD, single.lead());
        assertTrue(single.beside().isEmpty(), "nobody walks with it");
        assertEquals(7, single.strewn().size(), "three melons and four small boxes");
        final Stage stage = walked(single, "", new Gaits("walk"), 960, new Wish());
        assertTrue(stage.companions().isEmpty());
        assertInstanceOf(Holding.class, stage.standing().hands().right(), "its kind has a sword in its hand");
        for (final Trial.Scattered loose : single.strewn()) {
            final Spot at = stage.state().placed(loose.rigid().name()).orElseThrow().at();
            assertTrue(at.up() < 120 && at.up() > 5, loose.rigid().name() + " has come down: " + at);
        }
        assertTrue(stage.state().resting().containsKey("a box on the ground")
                && stage.state().resting().containsKey("a melon on the ground"), "what lay on the ground lies there");
        assertTrue(drawn.thing(single.strewn().get(0).rigid(), new Placed(new Spot(0, 14, 0))).size() > 4,
                "a melon drawn as slices");
        assertEquals(1, drawn.thing(single.strewn().get(3).rigid(), new Placed(new Spot(0, 15, 0))).size(),
                "and a box as a box");
    }

    @Test
    void theCrowdIsAsManyAsSaidInRanksOfSixEveryKindInTurn() {
        final Trial crowd = new Trials("crowd", "bare", 20).of();
        assertEquals(19, crowd.beside().size(), "twenty with the walk's own");
        assertEquals(new Trial.Figure(Kind.SWORD, 150, 0), crowd.beside().get(0));
        assertEquals(new Trial.Figure(Kind.MELON, 0, 150), crowd.beside().get(5), "the seventh begins a rank behind");
        final Stage stage = walked(crowd, "", new Gaits("qibu"), 240, new Wish(1, 0, 0, true, false));
        assertEquals(19, stage.companions().size());
        for (int place = 0; place < 19; place++) {
            final Standing beside = stage.companions().get(place);
            assertEquals(crowd.beside().get(place).right(), beside.feet().across() - stage.standing().feet().across(),
                    1e-6, "each in its file");
            assertEquals(-crowd.beside().get(place).behind(), beside.feet().along()
                    - stage.standing().feet().along(), 1e-6, "and its rank");
        }
    }

    @Test
    void aSwordAMelonAndAGunAreKindsOfHoldAndTheMarchesAreSteppedThroughInTurn() {
        assertEquals(List.of(), new Held("").kinds());
        assertEquals(List.of(new Movements.GenericOneHanded(), new Movements.GenericCarry()),
                new Held("sword+melon").kinds());
        assertEquals(List.of(new Movements.GenericTwoHanded()), new Held(" Gun ").kinds());
        final Stage both = walked(few(), "sword+melon", new Gaits("walk"), 2, new Wish());
        assertEquals(1, both.standing().hands().warned().size(), "the right hand is wanted twice, and it is said");
        final Gaits walk = new Gaits("walk");
        assertEquals(new Movements.GenericWalk(), walk.leaf());
        assertEquals(new Movements.QuickMarch(), walk.next().leaf());
        assertEquals(new Movements.ParadeStep(), walk.next().next().leaf());
        assertEquals(new Movements.BritishQuickMarch(), walk.next().next().next().leaf());
        assertEquals(new Movements.BritishSlowMarch(), new Gaits("slow").leaf());
        assertEquals(walk, new Gaits("slow").next(), "and round to the walk again");
        assertThrows(IllegalArgumentException.class, () -> new Trials("parade", "bare", 24).of());
        assertThrows(IllegalArgumentException.class, () -> new Trials("single", "cat", 24).of());
    }

    @Test
    void hoppingAndJumpingAtALooseBoxTheFigureIsNeverInsideItAndDroppedOverItItStandsOnIt() {
        final Trial single = new Trials("single", "bare", 24).of();
        for (final boolean run : new boolean[] {false, true}) {
            for (int from = 60; from <= 400; from += 40) {
                for (final int held : new int[] {1, 20, 45}) {
                    final Stage stage = new OnBlocks();
                    stage.sized(drawn.sizes(Kind.BARE));
                    stage.set(new Spot(-40, 0, 480 - from), 0);
                    stage.strewn(single.strewn().stream().map(loose -> new Strewn(loose.rigid(),
                            new Placed(new Spot(loose.right(), loose.up(), loose.ahead())))).toList());
                    for (int tick = 0; tick < 480; tick++) {
                        stage.ticked(new Wish());
                    }
                    for (int tick = 0; tick < 300; tick++) {
                        final Spot feet = stage.ticked(new Wish(tick < held + 60 ? 1 : 0, 0, 0, run, tick < held))
                                .feet();
                        // the box let go from high up has come to rest at 40 left and 480 ahead, 30 high
                        assertTrue(Math.abs(feet.along() - 480) >= 14 || Math.abs(feet.across() + 40) >= 14
                                || feet.up() >= 29.9, "inside the box from " + from + ", held " + held + ": " + feet);
                    }
                }
            }
        }
        final Stage stage = walked(single, "", new Gaits("walk"), 480, new Wish());
        stage.set(new Spot(-40, 150, 480), 0);
        Standing now = stage.standing();
        for (int tick = 0; tick < 240; tick++) {
            now = stage.ticked(new Wish());
        }
        assertEquals(30, now.feet().up(), 0.01, "dropped over it, it stands on its top");
        assertEquals("a box let go from high up", now.on().orElseThrow());
    }

    @Test
    void aStageThatHasNobodyBesideItsFigureSaysSo() {
        final Stage stage = new OnBlocks();
        stage.set(new Spot(0, 0, 0), 0);
        stage.ticked(new Wish());
        assertTrue(stage.companions().isEmpty());
    }
}
