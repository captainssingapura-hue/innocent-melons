package melons.innocent.maps.land;

import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A crest goes round by the ridge, however far about that is, and down no further than the ridge's own saddle. */
class CrestTest {

    private final Arched arched = new Arched();
    private final Relief land = arched.land();
    private final Course.Point west = new Course.Point(-750, arched.ridge(-750));
    private final Course.Point east = new Course.Point(750, arched.ridge(750));

    @Test
    void itGoesAlongTheRidgeAndNotStraightAcross() {
        final Course crest = new Crest(land).between("ridge", west, east, 60);
        for (final Course.Point point : crest.points()) {
            assertEquals(arched.ridge(point.x()), point.z(), 30, "off the ridge, " + point.x() + " m east");
        }
        assertTrue(crest.points().getFirst().off(west) <= 60 && crest.points().getLast().off(east) <= 60);
    }

    @Test
    void itsLowestIsTheSaddle() {
        final Course crest = new Crest(land).between("ridge", west, east, 60);
        final double lowest = crest.points().stream().mapToDouble(point -> land.high(100 * point.x(), 100 * point.z()))
                .min().orElseThrow();
        assertEquals(Arched.SADDLE, lowest / 100, 8);
    }

    @Test
    void easedItIsShorterAndItsEndsStay() {
        final Course crest = new Crest(land).between("ridge", west, east, 60);
        final Course eased = crest.eased(2);
        assertTrue(eased.length() < crest.length());
        assertEquals(crest.points().getFirst(), eased.points().getFirst());
        assertEquals(crest.points().getLast(), eased.points().getLast());
    }
}
