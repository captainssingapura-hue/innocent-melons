package melons.innocent.core.onboard;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Flaps that click into places. */
class StagesTest {

    private final Stages stages = new Stages(List.of(0.25, 0.5, 1.0));

    @Test
    void theyGoFarEnoughDownAndNoFurther() {
        assertEquals(0.25, stages.down(0.1, 0));
        assertEquals(0.5, stages.down(0.3, 0.25));
        assertEquals(1, stages.down(0.51, 0));
        assertEquals(0, stages.down(0, 0.25));
    }

    @Test
    void wantedALittleLessTheyStayAndALotLessTheyComeUp() {
        assertEquals(0.5, stages.down(0.24, 0.5));
        assertEquals(0.25, stages.down(0.2, 0.5));
    }

    @Test
    void withNoPlacesTheyStandAnywhere() {
        assertEquals(0.37, new Stages(List.of()).down(0.37, 0.5));
    }
}
