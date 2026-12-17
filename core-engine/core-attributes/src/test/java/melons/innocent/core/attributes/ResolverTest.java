package melons.innocent.core.attributes;

import melons.innocent.core.attributes.Words.By;
import melons.innocent.core.attributes.Words.Much;
import melons.innocent.core.attributes.Words.Says;
import melons.innocent.core.attributes.Words.Several;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Attributes resolved: given, usual or derived, by whatever is reached from an identity. */
class ResolverTest {

    private final Words words = new Words();
    private final List<Set<Id>> fetched = new ArrayList<>();

    private Resolver resolver(final Map<Attribute, Slot> slots, final Existence... all) {
        final Map<Id, Existence> there = new HashMap<>();
        List.of(all).forEach(one -> there.put(one.id(), one));
        return new Resolver(new Plan(slots), wanted -> {
            fetched.add(wanted);
            final Map<Id, Existence> found = new HashMap<>(there);
            found.keySet().retainAll(wanted);
            return found;
        });
    }

    private Ask pitch(final String house) {
        return new Id(words.house, house).its("roof pitch");
    }

    @Test
    void aRoofGoesByTheSnowOfTheTownshipThatItsHouseIsIn() {
        final Resolved resolved = resolver(words.slots(), words.township("high", 120), words.township("low", 0),
                words.house("one", "high"), words.house("two", "low")).resolved(List.of(pitch("one"), pitch("two")));
        assertEquals(Optional.of(new Much(45)), resolved.value(pitch("one"), Much.class));
        assertEquals(Optional.of(new Much(25)), resolved.value(pitch("two"), Much.class));
        assertEquals(List.of(), resolved.problems());
        assertEquals("""
                the roof pitch of house one is Much[many=45.0], by pitch by snow
                  the township of house one is township high, given
                  the snowfall of township high is Much[many=120.0], given
                """, resolved.why(pitch("one")));
    }

    @Test
    void whatIsGivenIsNotDerivedAndWhatItWouldHaveReadIsNotReached() {
        final Existence own = new Existence(new Id(words.house, "one"), Map.of(words.pitch, new Much(60)));
        final Resolved resolved = resolver(words.slots(), own).resolved(List.of(pitch("one"),
                own.id().its("lining")));
        assertEquals(Optional.of(new Much(60)), resolved.value(pitch("one"), Much.class));
        assertEquals(Optional.of(new Much(1)), resolved.value(own.id().its("lining"), Much.class), "as is usual");
        assertEquals(List.of(), resolved.problems(), "that it is in no township matters to nobody");
        assertEquals(1, fetched.size());
    }

    @Test
    void everythingThatIsWrongIsSaidAtOnceAndTheRestIsResolved() {
        final Resolved resolved = resolver(words.slots(), words.township("high", 120), words.house("one", "high"),
                words.house("lost", "nowhere"), new Existence(new Id(words.house, "bare"), Map.of())).resolved(List.of(
                pitch("one"), pitch("lost"), pitch("bare"), pitch("none")));
        assertEquals(Optional.of(new Much(45)), resolved.value(pitch("one"), Much.class));
        assertEquals(List.of("the roof pitch of house none: there is no house none",
                "the snowfall of township nowhere: there is no township nowhere",
                "the township of house bare: it has to be given, and is not"), resolved.problems());
        assertEquals("""
                the roof pitch of house lost could not be had: what it is derived from could not be had
                  the snowfall of township nowhere could not be had: there is no township nowhere
                """, resolved.why(pitch("lost")));
    }

    @Test
    void nobodyIsReachedWhoseIdentityNothingLeadsTo() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.pitch, new Slot(Much.class, new Source.Derived(new By("out of the air", List.of(new Says(
                Set.of(words.snow), (self, told) -> List.of(new Id(words.township, "high").its("snowfall")))),
                told -> told.one(0, Much.class)))));
        assertEquals(List.of("the roof pitch of house one: its stage 1 asks for the snowfall of township high, which nothing"
                + " that it was told leads to"), resolver(slots, words.township("high", 120), words.house("one", "high"))
                .resolved(List.of(pitch("one"))).problems());
    }

    @Test
    void aStageAsksForNothingThatItDidNotSayItMight() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.pitch, new Slot(Much.class, new Source.Derived(new By("unsaid", List.of(new Says(Set.of(),
                (self, told) -> List.of(self.its("lining")))), told -> told.one(0, Much.class)))));
        assertEquals(List.of("the roof pitch of house one: its stage 1 asks for the lining of house one, which it never said"
                + " it might"), resolver(slots, words.house("one", "high")).resolved(List.of(pitch("one"))).problems());
    }

    @Test
    void whatRefusesOrComesToTheWrongKindOfValueFailsWithItsReason() {
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.lining, new Slot(Much.class, new Source.Derived(new By("picky", List.of(), told -> {
            throw new IllegalArgumentException("no such lining");
        }))));
        slots.put(words.pitch, new Slot(Much.class, new Source.Derived(new By("a word", List.of(),
                told -> new Kind("steep")))));
        final Id one = new Id(words.house, "one");
        assertEquals(List.of("the lining of house one: picky refuses what it is told: no such lining",
                "the roof pitch of house one: it came to steep, which is no Much"), resolver(slots,
                words.house("one", "high")).resolved(List.of(one.its("lining"), pitch("one"))).problems());
    }

    @Test
    void aStageMayAskForManyOrNoneAndIsToldThemInTheOrderItAskedIn() {
        final Map<Attribute, Slot> slots = words.slots();
        final Attribute beside = new Attribute(words.house, "houses beside it");
        final Attribute row = new Attribute(words.house, "height of its row");
        slots.put(beside, new Slot(Several.class, new Source.Usual(new Several(List.of()))));
        slots.put(row, new Slot(Much.class, new Source.Derived(new By("the mean", List.of(words.own(beside), new Says(
                Set.of(words.lining), (self, told) -> told.one(0, Several.class).all().stream().map(one ->
                one.its("lining")).toList())), told -> new Much(told.all(1, Much.class).stream()
                .mapToDouble(Much::many).reduce(0, (sum, next) -> 10 * sum + next))))));
        final Existence a = new Existence(new Id(words.house, "a"), Map.of(words.lining, new Much(2)));
        final Existence b = new Existence(new Id(words.house, "b"), Map.of(words.lining, new Much(3)));
        final Existence c = new Existence(new Id(words.house, "c"), Map.of(beside, new Several(List.of(b.id(),
                a.id()))));
        final Resolved resolved = resolver(slots, a, b, c).resolved(List.of(c.id().its("height of its row"),
                a.id().its("height of its row")));
        assertEquals(Optional.of(new Much(32)), resolved.value(c.id().its("height of its row"), Much.class));
        assertEquals(Optional.of(new Much(0)), resolved.value(a.id().its("height of its row"), Much.class));
    }

    @Test
    void whatTheSameIsToldIsWorkedOutOnceAndWhoeverIsReachedIsFetchedTogether() {
        final AtomicInteger times = new AtomicInteger();
        final Map<Attribute, Slot> slots = words.slots();
        slots.put(words.pitch, new Slot(Much.class, new Source.Derived(new By("counted", List.of(words.own(words.within),
                words.whose(words.snow)), told -> {
                    times.incrementAndGet();
                    return told.one(1, Much.class);
                }))));
        final List<Existence> all = new ArrayList<>(List.of(words.township("high", 120)));
        final List<Ask> asks = new ArrayList<>();
        for (int at = 0; at < 100; at++) {
            all.add(words.house("number " + at, "high"));
            asks.add(pitch("number " + at));
        }
        final Resolver resolver = resolver(slots, all.toArray(Existence[]::new));
        final Resolved resolved = resolver.resolved(asks);
        assertTrue(asks.stream().allMatch(ask -> resolved.value(ask, Much.class).orElseThrow().many() == 120));
        assertEquals(1, times.get(), "a hundred houses in one township have one roof between them");
        assertEquals(List.of(100, 1), fetched.stream().map(Set::size).toList(), "the houses at once, then the township");
        resolver.resolved(asks);
        assertEquals(2, fetched.size(), "and what is had is not fetched again");
    }
}
