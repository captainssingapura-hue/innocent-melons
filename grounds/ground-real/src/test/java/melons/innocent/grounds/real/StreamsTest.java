package melons.innocent.grounds.real;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Still;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The map's running water laid in a land of our own making, with no file and no card. */
class StreamsTest {

    /** A valley falling toward the south, its floor 25 m east of the line the map draws, with a hump across it. */
    private final DoubleBinaryOperator valley = (across, along) -> 100_000 + Math.abs(across - 2_500) * 0.3 + along
            * 0.02 + (Math.abs(along) < 1_000 ? 60 : 0);

    private List<Still.Lying> laid(final String sort) {
        final Place place = new Place("aotai");
        final List<MappedWaters.At> line = new ArrayList<>();
        for (int metres = 600; metres >= -600; metres -= 75) {
            line.add(new MappedWaters.At(place.north(metres), place.east(0)));
        }
        return new Streams(place, List.of(new MappedWaters.Water(MappedWaters.Lies.RUNNING, sort, "", line),
                new MappedWaters.Water(MappedWaters.Lies.STANDING, "pond", "", line))).waters(valley);
    }

    @Test
    void aStreamDrawnOnAHillsideIsLaidAlongTheValleysFloorAndOnlyRunningWaterIsLaid() {
        final List<Still.Lying> laid = laid("stream");
        assertEquals(1, laid.size(), "one sheet, the pond being no stream");
        final List<Still.Wet> pieces = laid.getFirst().pieces();
        assertEquals(2 * 150, pieces.size(), 4, "a piece either side to each step of 8 m over 1,200 m");
        for (final Still.Wet piece : pieces.subList(20, pieces.size() - 20)) {
            final Spot middle = piece.corners().get(1);
            assertEquals(2_500, middle.across(), 300, "its middle on the floor, 25 m from the map's line");
            assertEquals(120, Math.abs(piece.corners().get(0).across() - middle.across()), 15, "120 cm to a side");
        }
    }

    @Test
    void itsTopIsNeverUnderTheGroundAtItsMiddleAndFillsASmallHollowBehindAHump() {
        final List<Still.Wet> pieces = laid("river").getFirst().pieces();
        double behind = 0;
        for (final Still.Wet piece : pieces) {
            final Spot middle = piece.corners().get(1);
            final double over = middle.up() - valley.applyAsDouble(middle.across(), middle.along());
            assertTrue(over >= 14.9, "over the ground: " + over);
            assertTrue(over <= 15.1 + 150, "and no more than it may fill: " + over);
            assertEquals(middle.up(), piece.corners().get(0).up(), 1e-9, "level across");
            assertEquals(150, piece.deep().get(1), 1e-9, "a river's middle taken as 150 cm deep");
            assertEquals(0, piece.deep().get(0), 1e-9, "and nothing at its edge");
            behind = middle.along() > 1_200 && middle.along() < 3_000 ? Math.max(behind, over) : behind;
        }
        assertTrue(behind > 40, "the water stands deeper behind the hump than the ground alone would have it: " + behind);
    }
}
