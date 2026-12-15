package melons.innocent.core.subworld;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Levelled;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Room for a flying figure in a small house with a doorway, by the pair of kinds. Where buildings feed flying by
 * their own pieces, the figure has room in the doorway and inside, and none in a wall. The same house taken as a
 * kind nothing is bound for falls back on its plain blocks, and the doorway is shut to it. What is said of the very
 * pair is used before what is said in general, and changes nothing for another kind. Far from everything the index
 * answers and no room is made.
 */
class RoomsTest {

    private final Mesh tens = new Mesh(100_000, 3, 10);
    private final Pairing pairing = new Pairing(new SubWorlds().tree(), new SubEngines().tree());
    private final Pairing.Pair buildingsFlown = new Pairing.Pair(new SubWorlds.GenericBuilding(),
            new SubEngines.GenericFlying());

    private Bounds box(final double a0, final double u0, final double l0, final double a1, final double u1,
                       final double l1) {
        return new Bounds(new Spot(a0, u0, l0), new Spot(a1, u1, l1));
    }

    /** A house 6 m square and 3 m high, walls 20 cm thick, a doorway 1.2 m wide and 2.2 m high in its front. */
    private List<Bounds> house() {
        return List.of(box(1_000, 0, 1_000, 1_240, 300, 1_020), box(1_360, 0, 1_000, 1_600, 300, 1_020),
                box(1_240, 220, 1_000, 1_360, 300, 1_020), box(1_000, 0, 1_580, 1_600, 300, 1_600),
                box(1_000, 0, 1_020, 1_020, 300, 1_580), box(1_580, 0, 1_020, 1_600, 300, 1_580));
    }

    /** A figure 64 cm wide and deep and 188 tall, its feet 10 cm up, its middle at so far across and along. */
    private Bounds figure(final double across, final double along) {
        return box(across - 32, 10, along - 32, across + 32, 198, along + 32);
    }

    private Rooms rooms(final Leaf<?> kind, final Map<Pairing.Pair, Feeding<Room>> bound) {
        final Inner house = new Parted("the house", kind, house());
        return new Rooms(new Levelled(tens).entered(house), Map.of(house.name(), house),
                new Paired<>(pairing, bound, new ByBlocks(100)), new SubEngines.Jetpack());
    }

    @Test
    void fedByItsOwnPiecesAFigureHasRoomInTheDoorwayAndInsideAndNoneInAWall() {
        final Rooms rooms = rooms(new SubWorlds.BlockOfFlats(), Map.of(buildingsFlown, new ByParts()));
        assertTrue(rooms.clear(figure(1_300, 1_010)), "in the doorway, which is 120 wide and 220 high");
        assertTrue(rooms.clear(figure(1_300, 1_300)), "inside");
        assertFalse(rooms.clear(figure(1_120, 1_010)), "in the wall beside the doorway");
        assertEquals(List.of("the house"), List.copyOf(rooms.barring(figure(1_120, 1_010))));
        assertFalse(rooms.clear(figure(1_250, 1_010)), "too far to one side of the doorway to fit");
        assertEquals(1, rooms.made(), "its room made once");
    }

    @Test
    void aKindNothingIsBoundForFallsBackOnItsPlainBlocksAndTheDoorwayIsShut() {
        final Rooms rooms = rooms(new SubWorlds.GenericElevatedRoad(), Map.of(buildingsFlown, new ByParts()));
        assertFalse(rooms.clear(figure(1_300, 1_010)), "the lintel's metre block fills the doorway");
        assertTrue(rooms.clear(figure(1_300, 800)), "a metre and more before the wall it is clear");
    }

    @Test
    void whatIsSaidOfTheVeryPairIsUsedBeforeWhatIsSaidInGeneral() {
        final Feeding<Room> shut = world -> box -> false;
        final Map<Pairing.Pair, Feeding<Room>> bound = Map.of(buildingsFlown, new ByParts(),
                new Pairing.Pair(new SubWorlds.BlockOfFlats(), new SubEngines.Jetpack()), shut);
        assertFalse(rooms(new SubWorlds.BlockOfFlats(), bound).clear(figure(1_300, 1_010)),
                "the very pair says there is no room, in the doorway either");
        assertTrue(rooms(new SubWorlds.GenericBuilding(), bound).clear(figure(1_300, 1_010)),
                "and another kind of building is fed as before");
    }

    @Test
    void farFromEverythingTheIndexAnswersAndNoRoomIsMade() {
        final Rooms rooms = rooms(new SubWorlds.BlockOfFlats(), Map.of(buildingsFlown, new ByParts()));
        assertTrue(rooms.clear(figure(40_000, 40_000)));
        assertTrue(rooms.clear(figure(1_300, 500)), "five metres before its door");
        assertEquals(0, rooms.made());
    }
}
