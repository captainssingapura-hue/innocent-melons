package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Words.By;
import melons.innocent.core.attributes.Words.Much;
import melons.innocent.core.attributes.Words.Says;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plans made by chance, resolved and also worked out by the plainest way there is, each value by calling for what it
 * is derived from: the same comes out, in whatever order things are asked for.
 */
class ReferenceTest {

    private static final int KINDS = 4;
    private static final int EACH = 9;

    /** A plan and its existences, by chance: each kind's first attribute leads to somebody of the next. */
    private record World(Map<Attribute, Slot> slots, Map<Id, Existence> all, List<Ask> asks) {

        private ValueObject plainly(final Ask ask) {
            final ValueObject given = all.get(ask.of()).given().get(ask.what());
            if (given != null) {
                return given;
            }
            return switch (slots.get(ask.what()).source()) {
                case Source.Given none -> throw new IllegalStateException(ask.toString());
                case Source.Usual(final var value) -> value;
                case Source.Derived(final var by) -> {
                    Told told = new Told();
                    for (final Stage stage : by.stages()) {
                        told = told.and(stage.asks(ask.of(), told).stream().map(this::plainly).toList());
                    }
                    yield by.computed(told);
                }
            };
        }
    }

    private World world(final Random chance) {
        final Map<Attribute, Slot> slots = new HashMap<>();
        final Map<Id, Existence> all = new HashMap<>();
        final List<Ask> asks = new ArrayList<>();
        for (int at = 0; at < KINDS; at++) {
            final Kind kind = new Kind("kind " + at);
            final Attribute next = new Attribute(kind, "next");
            slots.put(next, new Slot(Id.class, new Source.Given()));
            final List<Attribute> so = new ArrayList<>();
            for (int which = 0; which < EACH; which++) {
                final Attribute one = new Attribute(kind, "much " + which);
                slots.put(one, new Slot(Much.class, source(chance, so, next, at)));
                so.add(one);
            }
            for (int number = 0; number < 5; number++) {
                final Id id = new Id(kind, "number " + number);
                final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(next, new Id(new Kind("kind "
                        + Math.max(0, at - 1)), "number " + chance.nextInt(5))));
                so.stream().filter(one -> chance.nextInt(8) == 0 || slots.get(one).source() instanceof Source.Given)
                        .forEach(one -> given.put(one, new Much(chance.nextInt(100))));
                all.put(id, new Existence(id, given));
                so.forEach(one -> asks.add(new Ask(id, one)));
            }
        }
        return new World(slots, all, asks);
    }

    /** Given, usual, or derived from some of the kind's attributes before it and some of those of whoever is next. */
    private Source source(final Random chance, final List<Attribute> before, final Attribute next, final int at) {
        if (before.isEmpty() || chance.nextInt(6) == 0) {
            return chance.nextBoolean() ? new Source.Given() : new Source.Usual(new Much(chance.nextInt(10)));
        }
        final List<Attribute> own = some(chance, before);
        final List<Stage> stages = new ArrayList<>(List.of(new Says(Set.copyOf(own), (self, told) -> own.stream()
                .map(one -> new Ask(self, one)).toList())));
        if (at > 0) {
            final Attribute theirs = new Attribute(new Kind("kind " + (at - 1)), "much " + chance.nextInt(EACH));
            stages.add(new Says(Set.of(next), (self, told) -> List.of(new Ask(self, next))));
            // whether it asks at all goes by what it was told
            stages.add(new Says(Set.of(theirs), (self, told) -> told.all(0, Much.class).getFirst().many() % 2 == 0
                    ? List.of(new Ask(told.one(1, Id.class), theirs)) : List.of()));
        }
        final int by = chance.nextInt(7) + 2;
        return new Source.Derived(new By("by " + by, stages, told -> new Much(told.stages().stream()
                .flatMap(List::stream).filter(Much.class::isInstance).mapToDouble(one -> ((Much) one).many())
                .reduce(by, (sum, one) -> (sum * by + one) % 1_009))));
    }

    private List<Attribute> some(final Random chance, final List<Attribute> of) {
        final List<Attribute> some = new ArrayList<>(of);
        Collections.shuffle(some, chance);
        return List.copyOf(some.subList(0, 1 + chance.nextInt(Math.min(3, some.size()))));
    }

    @Test
    void whatIsResolvedIsWhatThePlainestWayComesToInWhateverOrderItIsAskedFor() {
        int derived = 0;
        for (int seed = 0; seed < 300; seed++) {
            final Random chance = new Random(seed);
            final World world = world(chance);
            final Plan plan = new Plan(world.slots());
            assertEquals(List.of(), plan.problems());
            final Existences existences = wanted -> {
                final Map<Id, Existence> found = new HashMap<>(world.all());
                found.keySet().retainAll(wanted);
                return found;
            };
            final Resolved once = new Resolver(plan, existences).resolved(world.asks());
            final List<Ask> shuffled = new ArrayList<>(world.asks());
            Collections.shuffle(shuffled, chance);
            final Resolver bit = new Resolver(plan, existences);
            for (final Ask ask : shuffled) {
                final Optional<ValueObject> plain = Optional.of(world.plainly(ask));
                assertEquals(plain, once.value(ask, ValueObject.class), seed + ": " + ask);
                assertEquals(plain, bit.resolved(List.of(ask)).value(ask, ValueObject.class), seed + ": " + ask);
                derived += once.outcomes().get(ask) instanceof Outcome.Had(final var value, final var from)
                        && from instanceof Outcome.Derived ? 1 : 0;
            }
        }
        assertTrue(derived > 20_000, "a good many of them derived: " + derived);
    }

    @Test
    void aChainOfAHundredThousandIsNotTooLong() {
        final Kind kind = new Kind("chain");
        final int many = 100_000;
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(new Attribute(kind, "0"), new Slot(Much.class, new Source.Usual(new Much(0))));
        for (int link = 1; link < many; link++) {
            final Attribute before = new Attribute(kind, String.valueOf(link - 1));
            slots.put(new Attribute(kind, String.valueOf(link)), new Slot(Much.class, new Source.Derived(new By("one more",
                    List.of(new Says(Set.of(before), (self, told) -> List.of(new Ask(self, before)))), told ->
                    new Much(told.one(0, Much.class).many() + 1)))));
        }
        final Id one = new Id(kind, "one");
        final Ask last = one.its(String.valueOf(many - 1));
        assertEquals(Optional.of(new Much(many - 1)), new Resolver(new Plan(slots), wanted -> Map.of(one,
                new Existence(one, Map.of()))).resolved(List.of(last)).value(last, Much.class));
    }

    @Test
    void aTownOfFiftyThousandHousesIsResolvedInAMomentAndHasItsValuesOnce() {
        final Words words = new Words();
        final Map<Id, Existence> all = new HashMap<>();
        for (int at = 0; at < 100; at++) {
            final Existence township = words.township("t" + at, at);
            all.put(township.id(), township);
        }
        final List<Ask> asks = new ArrayList<>();
        for (int at = 0; at < 50_000; at++) {
            final Existence house = words.house("h" + at, "t" + at % 100);
            all.put(house.id(), house);
            asks.add(house.id().its("roof pitch"));
        }
        final long began = System.nanoTime();
        final Resolved resolved = new Resolver(new Plan(words.slots()), wanted -> all).resolved(asks);
        System.out.printf("ATTRIBUTES %d resolved in %.0f ms%n", resolved.outcomes().size(), (System.nanoTime() - began)
                / 1e6);
        assertEquals(100_100, resolved.outcomes().size());
        assertEquals(List.of(), resolved.problems());
    }
}
