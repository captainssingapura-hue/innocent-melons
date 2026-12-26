package melons.innocent.building.scene;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Solids made of corners alone: boxes, wedges whose corners are there twice, and what has no room in it. */
class BulgingTest {

    /** Eight corners, the four of {@code foot} and the same {@code high} over them. */
    private List<Spot> over(final List<Spot> foot, final double high) {
        final List<Spot> corners = new ArrayList<>(foot);
        foot.forEach(spot -> corners.add(spot.plus(new Spot(0, high, 0))));
        return corners;
    }

    @Test
    void aBoxHasSixFacesOfFourCornersWhateverOrderItsCornersAreGivenIn() {
        final List<List<Spot>> faces = new Bulging(over(List.of(new Spot(0, 0, 0), new Spot(30, 0, 20),
                new Spot(40, 0, 0), new Spot(0, 0, 20)), 10)).faces();
        assertEquals(5 + 1, faces.size());
        assertTrue(faces.stream().allMatch(face -> face.size() == 4));
    }

    @Test
    void aWedgeWithACornerThereTwiceHasFiveFaces() {
        final Spot twice = new Spot(40, 0, 0);
        final List<List<Spot>> faces = new Bulging(over(List.of(new Spot(0, 0, 0), twice, twice, new Spot(0, 0, 20)),
                10)).faces();
        assertEquals(List.of(3L, 2L), List.of(faces.stream().filter(face -> face.size() == 4).count(),
                faces.stream().filter(face -> face.size() == 3).count()));
    }

    @Test
    void whatLiesAllInOnePlaneHasNoRoomInIt() {
        assertTrue(new Bulging(over(List.of(new Spot(0, 0, 0), new Spot(40, 0, 0), new Spot(0, 0, 20),
                new Spot(40, 0, 20)), 0)).faces().size() < 4);
    }
}
