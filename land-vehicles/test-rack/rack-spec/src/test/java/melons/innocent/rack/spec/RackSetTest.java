package melons.innocent.rack.spec;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A rack set for a vehicle it takes, whatever its axles; and every reason said where it does not take one. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RackSetTest {

    private final Stance pickup = new Stance("a pickup", List.of(new Foot("front", 94, 0, 43.6, 31.5),
            new Foot("rear", 93.5, -369, 43.6, 31.5)), List.of(new Hold("front", 55, -136, 35, 10)));
    /** A tractor with a sleeper: one axle ahead, two behind close together, two tyres side by side on each. */
    private final Stance truck = new Stance("a truck", List.of(new Foot("front", 104, 0, 52, 30),
            new Foot("first drive", 93, -520, 52, 62), new Foot("second drive", 93, -650, 52, 62)),
            List.of(new Hold("front", 43, -150, 70, 8), new Hold("rear", 43, -585, 80, 8)));

    private RackSet on(final RackSize size, final Stance stance) {
        return new RackSet(size.figures(), stance);
    }

    @Test
    void aPickupOnTheLightOneAndATruckOnTheHeavy() {
        assertEquals(List.of(), on(RackSize.LIGHT, pickup).problems());
        assertEquals(List.of(), on(RackSize.HEAVY, truck).problems());
    }

    @Test
    void everyReasonATruckIsNotForTheLightOne() {
        final List<String> wrong = on(RackSize.LIGHT, truck).problems();
        assertTrue(wrong.contains("first drive wheels: the tyre does not fit in the pan"), wrong.toString());
        assertTrue(wrong.contains("second drive wheels: off the bed's end"), wrong.toString());
        assertTrue(wrong.contains("rear stands: 80.0 cm up, and they go from 15 to 70"), wrong.toString());
    }

    @Test
    void noStandInAPostsWay() {
        final Stance near = new Stance("near", pickup.feet(), List.of(new Hold("front", 60, -30, 35, 10)));
        assertEquals(List.of("front post and front stand are in each other's way"),
                on(RackSize.LIGHT, near).problems());
    }

    @Test
    void postsAsFarAsTheyGoAndNoFarther() {
        final RackSet level = on(RackSize.LIGHT, pickup);
        final Heights most = new Heights(2).left(0, 20).right(1, -20);
        assertEquals(List.of(), level.at(most).problems());
        assertEquals(1, level.at(most.right(0, 20.5)).problems().size());
        assertThrows(IllegalArgumentException.class, () -> level.at(new Heights(3)));
    }

    /** Each a third of what its oil could hold: a loaded pickup's heaviest wheel is some 1.6 t, a truck's end 5 t. */
    @Test
    void strongEnoughForWhatEachIsFor() {
        assertEquals(5_600, RackSize.LIGHT.figures().post().carries(), 50);
        assertEquals(16_200, RackSize.HEAVY.figures().post().carries(), 100);
    }

    @Test
    void itsAxlesFromTheFrontEachByItsOwnName() {
        assertThrows(IllegalArgumentException.class, () -> new Stance("back", pickup.feet().reversed(), List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Stance("alike", List.of(new Foot("axle", 80, 0, 40, 30),
                new Foot("axle", 80, -300, 40, 30)), List.of()));
    }
}
