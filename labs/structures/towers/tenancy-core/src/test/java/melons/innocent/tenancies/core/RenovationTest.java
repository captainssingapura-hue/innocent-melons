package melons.innocent.tenancies.core;

import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolved;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Blocks;
import melons.innocent.shophouses.core.Signs;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A tenancy fitted out as renovation is: within its room, round what it may not touch, from its own attributes alone,
 * and refused in words where it would not be so.
 */
class RenovationTest {

    private final Restaurant restaurant = new Restaurant();
    private final Tenancy kind = restaurant.kind();

    private Resolved resolved(final Existence one) {
        return new Resolver(new Plan(kind.all()), wanted -> wanted.contains(one.id()) ? Map.of(one.id(), one)
                : Map.of()).resolved(List.of(new Ask(one.id(), kind.faces()), new Ask(one.id(), kind.solid())));
    }

    @Test
    void theRestaurantsFitOutLiesWithinItsRoomAndRunsIntoNothingItMayNotTouch() {
        assertEquals(List.of(), restaurant.renovation(restaurant.stair()).problems());
    }

    @Test
    void itIsWorkedOutInTheGraphFromItsOwnAttributesAloneAndReadsNoOtherExistence() {
        kind.all().values().forEach(slot -> {
            if (slot.source() instanceof Source.Derived derived) {
                assertTrue(derived.by().stages().stream().allMatch(Own.class::isInstance), derived.by().name());
            }
        });
        assertEquals(List.of(), new Plan(kind.all()).problems());
        final Existence one = restaurant.existence("the restaurant");
        final Resolved resolved = resolved(one);
        assertEquals(List.of(), resolved.problems());
        final Faces faces = resolved.value(new Ask(one.id(), kind.faces()), Faces.class).orElseThrow();
        final Blocks solid = resolved.value(new Ask(one.id(), kind.solid()), Blocks.class).orElseThrow();
        assertEquals(faces.panels().size(), solid.all().size(), "every piece it builds is solid");
        assertEquals(faces, restaurant.renovation(restaurant.stair()).faces(), "the same as the renovation says");
        assertFalse(faces.sheets().getFirst().patches().isEmpty(), "its name is written on its board");
    }

    @Test
    void itsOwnUpperFloorIsCutRoundTheShearWallsAndLeftOpenOverItsStair() {
        final List<Bounds> floor = restaurant.renovation(restaurant.stair()).works().stream()
                .filter(work -> work.name().startsWith("floor 2")).map(work -> work.panel().box()).toList();
        assertTrue(floor.size() > 3, "in pieces: " + floor.size());
        final Cut cut = new Cut();
        for (final Bounds wall : restaurant.kept()) {
            assertTrue(floor.stream().noneMatch(piece -> cut.into(piece, wall)), "round " + wall);
        }
        final Bounds hole = new Flights((Stair.Straight) restaurant.stair(), new Levels(List.of(0.0, 420.0)))
                .hole(0);
        assertTrue(floor.stream().noneMatch(piece -> cut.into(piece, hole)), "open over its stair");
        final double area = floor.stream().mapToDouble(piece -> (piece.most().across() - piece.least().across())
                * (piece.most().along() - piece.least().along())).sum();
        final double walls = 2 * 20 * 650;
        assertEquals(1_350 * 1_200 - walls - 120 * 420, area, 1, "all the rest of its plan");
    }

    @Test
    void itsStairRisesByRisersAndTreadsAWalkerClimbsAndArrivesAtItsUpperFloor() {
        final Flights flights = new Flights((Stair.Straight) restaurant.stair(), new Levels(List.of(0.0, 420.0)));
        assertEquals(24, flights.risers(0));
        assertEquals(17.5, flights.riser(0), 1e-9);
        final List<Panel> treads = restaurant.renovation(restaurant.stair()).works().stream()
                .filter(work -> work.name().contains("tread")).map(Work::panel).toList();
        assertEquals(23, treads.size());
        for (int step = 0; step < treads.size(); step++) {
            final Bounds tread = treads.get(step).box();
            assertEquals(28, tread.most().along() - tread.least().along(), 1e-9);
            assertEquals(17.5 * (step + 1), tread.most().up(), 1e-9);
        }
        assertEquals(420 - 17.5, treads.getLast().box().most().up(), 1e-9, "a last riser up onto the floor");
        assertEquals(flights.hole(0).most().along(), treads.getLast().box().most().along(), 1e-9,
                "and the floor begins where the last tread ends");
    }

    @Test
    void aStairSetAcrossAShearWallIsRefusedInWords() {
        final List<String> problems = restaurant.renovation(new Stair.Straight(225, -480, 120, 28)).problems();
        assertFalse(problems.isEmpty());
        assertTrue(problems.stream().anyMatch(one -> one.startsWith("the flight 1 tread")
                && one.contains("runs into what it may not touch, the kept box 7")), String.join("\n", problems));
    }

    @Test
    void aStairRunningOutOfItsRoomAndAWayInTooNarrowAreRefusedInWords() {
        final List<String> out = restaurant.renovation(new Stair.Straight(-400, 0, 120, 28)).problems();
        assertTrue(out.stream().anyMatch(one -> one.endsWith("lies outside its room")), String.join("\n", out));
        final Renovation narrow = new Renovation(new Room(restaurant.room()), new Kept(restaurant.kept()),
                new Levels(List.of(0.0)), new Front.Glazed(90, 0, 300), new Stair.None(),
                new Signage(new Signs.Board("", 1, 1, 1)), new Fitout.Bare());
        assertEquals(List.of("its way in is 90.0 cm wide, and a way in is 110.0 cm wide at least"),
                narrow.problems());
    }

    @Test
    void itsAddressIsItsOwnAndSaysNothingOfAnyBuilding() {
        assertEquals(new Id(kind.kind(), "the restaurant"), restaurant.existence("the restaurant").id());
    }
}
