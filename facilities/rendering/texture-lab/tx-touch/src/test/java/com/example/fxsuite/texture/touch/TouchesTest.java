package com.example.fxsuite.texture.touch;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.touch.Line;
import melons.innocent.core.touch.Touching;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Contacts;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the lines about the lab's materials say, taken all together. */
class TouchesTest {

    private final Touching table = new Touches().table();
    private final Taxonomy contacts = new Contacts().tree();
    private final Taxonomy materials = new Materials().tree();
    private final Taxonomy conditions = new Conditions().tree();
    private final Node dry = new Conditions.Dry();

    @Test
    void everythingThatTouchesHasAnAnswerForEveryMaterialInEveryState() {
        final List<String> none = new ArrayList<>();
        for (final Leaf<?> touches : contacts.leaves()) {
            for (final Leaf<?> touched : materials.leaves()) {
                for (final Leaf<?> state : conditions.leaves()) {
                    if (table.line(touches, touched, state).isEmpty()) {
                        none.add(touches.name() + " on " + touched.name() + ", " + state.name());
                    }
                }
            }
        }
        assertEquals(List.of(), none);
    }

    @Test
    void whatLiesOverAMaterialNeverMakesAnythingHoldBetterOnIt() {
        final List<String> better = new ArrayList<>();
        for (final Leaf<?> touches : contacts.leaves()) {
            for (final Leaf<?> touched : materials.leaves()) {
                for (final Leaf<?> state : conditions.leaves()) {
                    final double over = table.hold(touches, touched, state).grip() - table.hold(touches, touched, dry)
                            .grip();
                    if (over > 0) {
                        better.add(touches.name() + " on " + touched.name() + ", " + state.name() + ": " + over);
                    }
                }
            }
        }
        assertEquals(List.of(), better);
    }

    @Test
    void aRoadTyreAndAShoeHoldAllTheyDoOnDryAsphaltAndConcrete() {
        for (final Node hard : List.of(new Materials.Asphalt(), new Materials.Concrete())) {
            assertEquals(1, table.hold(new Contacts.RoadTyre(), hard, dry).grip());
            assertEquals(1, table.hold(new Contacts.Shoe(), hard, dry).grip());
        }
    }

    @Test
    void eachTyreIsBestWhereItIsMeantFor() {
        final Node road = new Contacts.RoadTyre();
        final Node offRoad = new Contacts.OffRoadTyre();
        final Node winter = new Contacts.WinterTyre();
        assertEquals(road, best(new Materials.Asphalt(), dry, road, offRoad, winter));
        assertEquals(offRoad, best(new Materials.Mud(), dry, road, offRoad, winter));
        assertEquals(offRoad, best(new Materials.Turf(), new Conditions.Wet(), road, offRoad, winter));
        assertEquals(winter, best(new Materials.Snow(), dry, road, offRoad, winter));
        assertEquals(winter, best(new Materials.Asphalt(), new Conditions.Icy(), road, offRoad, winter));
    }

    private Node best(final Node touched, final Node state, final Node... tyres) {
        Node best = tyres[0];
        for (final Node tyre : tyres) {
            best = table.hold(tyre, touched, state).grip() > table.hold(best, touched, state).grip() ? tyre : best;
        }
        return best;
    }

    @Test
    void softGroundIsHarderToRollOverThanHardAndLetsAWheelDeeperIn() {
        final Node tyre = new Contacts.OffRoadTyre();
        Hold before = table.hold(tyre, new Materials.Asphalt(), dry);
        for (final Node softer : List.of(new Materials.Topsoil(), new Materials.Gravel(), new Materials.Mud())) {
            final Hold here = table.hold(tyre, softer, dry);
            assertTrue(here.rolling() > before.rolling(), softer.name());
            assertTrue(here.sinks() > before.sinks(), softer.name());
            before = here;
        }
    }

    @Test
    void everyLineIsOfTheTreesItIsAskedWith() {
        for (final Line line : new Touches().lines()) {
            assertTrue(contacts.has(line.touches()) && materials.has(line.touched()) && conditions.has(line.state()),
                    line.toString());
        }
    }
}
