package melons.innocent.core.attributes;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** What is wrong with a plan is known before there is any existence. */
class PlanTest {

    private final Words words = new Words();

    @Test
    void aPlanWithNothingWrongHasNoProblems() {
        assertEquals(List.of(), new Plan(words.slots()).problems());
    }

    @Test
    void whatIsDerivedFromAnAttributeThatThereIsNotIsSaid() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.remove(words.snow);
        assertEquals(List.of("the roof pitch of a house is derived from the snowfall of a township, and there is no such"
                + " attribute"), new Plan(slots).problems());
    }

    @Test
    void aCircleIsSaidWithTheWayRoundIt() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.snow, new Slot(Words.Much.class, new Source.Derived(new Words.By("by roofs", List.of(
                new Words.Says(Set.of(words.pitch), (self, told) -> List.of())), told -> new Words.Much(0)))));
        assertEquals(List.of("the roof pitch of a house, which reads the snowfall of a township, which reads the roof pitch"
                + " of a house: a circle"), new Plan(slots).problems());
    }

    @Test
    void anAttributeThatReadsItselfOnAnotherOfItsKindIsACircleToo() {
        final Map<Attribute, Slot> slots = new HashMap<>(words.slots());
        slots.put(words.lining, new Slot(Words.Much.class, new Source.Derived(new Words.By("as next door", List.of(
                words.own(words.lining)), told -> told.one(0, Words.Much.class)))));
        assertEquals(List.of("the lining of a house, which reads the lining of a house: a circle"),
                new Plan(slots).problems());
        assertThrows(IllegalArgumentException.class, () -> new Resolver(new Plan(slots), wanted -> Map.of()),
                "and nothing is resolved by it");
    }

    @Test
    void whatIsUsualIsOfTheRightKindOfValue() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.lining, new Slot(Words.Much.class, new Source.Usual(new Kind("plain"))));
        assertEquals(List.of("the lining of a house is usually plain, which is no Much"), new Plan(slots).problems());
    }
}
