package melons.innocent.core.touch;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Contacts;
import melons.innocent.physics.existences.Shapes;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** A table of a few lines, with shapes standing for what is touched: which line answers for what. */
class TouchingTest {

    private final Node tyre = new Contacts.Tyre();
    private final Node road = new Contacts.RoadTyre();
    private final Node winter = new Contacts.WinterTyre();
    private final Node wet = new Conditions.Wet();
    private final Node dry = new Conditions.Dry();
    private final Node box = new Shapes.Box();
    private final Node any = box.lineage().getLast();

    private Line line(final Node touches, final Node touched, final Node state, final double grip) {
        return new Line(touches, touched, state, new Hold(grip, 0.1, 0.7, 0.1, 0.01, 0), "made up");
    }

    private final Touching table = new Touching(List.of(line(tyre, any, new Conditions.Bare(), 1), line(winter, any,
            new Conditions.Bare(), 0.9), line(tyre, any, wet, 0.7), line(tyre, box, wet, 0.6)));

    private Optional<Double> grip(final Node touches, final Node touched, final Node state) {
        return table.line(touches, touched, state).map(line -> line.hold().grip());
    }

    @Test
    void whatHasNoLineOfItsOwnIsAnsweredByItsBranch() {
        assertEquals(Optional.of(1.0), grip(road, box, dry));
        assertEquals(Optional.of(0.9), grip(winter, box, dry));
        assertEquals(Optional.of(0.7), grip(road, new Shapes.Dome(), wet));
    }

    @Test
    void theStateIsLookedForFirstThenWhatIsTouchedThenWhatTouches() {
        assertEquals(Optional.of(0.6), grip(winter, box, wet));
        assertEquals(Optional.of(0.7), grip(winter, new Shapes.Dome(), wet));
    }

    @Test
    void whatNoLineIsForIsNotGuessedAt() {
        assertEquals(Optional.empty(), grip(new Contacts.Shoe(), box, dry));
        assertEquals(Optional.empty(), grip(road, box, new Conditions.Icy()));
        assertThrows(IllegalArgumentException.class, () -> table.hold(road, box, new Conditions.Icy()));
    }

    @Test
    void twoLinesForTheSameAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new Touching(List.of(line(tyre, any, wet, 0.7), line(tyre,
                any, wet, 0.6))));
    }
}
