package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * What resolves attributes by a plan. Whatever is asked for is had from its one source; what is derived goes through
 * its stages one after another, each waiting until all it asked for is had; and what it comes to is worked out once
 * for all for whom the same was told. Nothing calls upon itself, so there is no chain too long for it. What fails
 * takes with it what was derived from it and no more, so that everything that is wrong is said at once.
 *
 * <p>Every value comes out the same in whatever order the work is done: a plan has no circle, each thing is derived
 * from what comes before it in the plan, and nothing but what it was told goes into it.
 */
public final class Resolver {

    /** A value being derived: how far it has come. */
    private static final class Working {

        private final Ask ask;
        private final Derivation by;
        private final List<List<Ask>> asked = new ArrayList<>();
        private Told told = new Told();
        /** How many of the things that its last stage asked for are not had yet. */
        private int waiting;

        private Working(final Ask ask, final Derivation by) {
            this.ask = ask;
            this.by = by;
        }
    }

    /** What a derivation comes to goes by itself and what it was told, and nothing else. */
    private record Same(Derivation by, Told told) {
    }

    private final Plan plan;
    private final Existences existences;
    private final Map<Id, Optional<Existence>> fetched = new HashMap<>();
    private final Map<Ask, Outcome> outcomes = new LinkedHashMap<>();
    private final Map<Ask, List<Working>> waiters = new HashMap<>();
    private final Map<Same, ValueObject> computed = new HashMap<>();
    private final Set<Ask> begun = new LinkedHashSet<>();
    private final List<Ask> yet = new ArrayList<>();
    private final Deque<Working> ready = new ArrayDeque<>();

    /** One that has resolved nothing yet. A {@code plan} with anything wrong with it is refused. */
    public Resolver(final Plan plan, final Existences existences) {
        if (!plan.problems().isEmpty()) {
            throw new IllegalArgumentException("nothing is resolved by a plan with something wrong with it: "
                    + plan.problems());
        }
        this.plan = plan;
        this.existences = existences;
    }

    /** All of {@code wanted}, and all it takes, resolved; and all that was before. */
    public Resolved resolved(final Collection<Ask> wanted) {
        wanted.forEach(this::want);
        while (!yet.isEmpty() || !ready.isEmpty()) {
            final List<Ask> now = List.copyOf(yet);
            yet.clear();
            fetch(now);
            now.forEach(this::begin);
            while (!ready.isEmpty()) {
                carriedOn(ready.poll());
            }
        }
        return new Resolved(outcomes);
    }

    private void want(final Ask ask) {
        if (begun.add(ask)) {
            yet.add(ask);
        }
    }

    /** Whoever is to be asked had at once, those that were not before. */
    private void fetch(final List<Ask> asks) {
        final Set<Id> wanted = new LinkedHashSet<>();
        asks.stream().map(Ask::of).filter(id -> !fetched.containsKey(id)).forEach(wanted::add);
        if (!wanted.isEmpty()) {
            final Map<Id, Existence> found = existences.found(Set.copyOf(wanted));
            wanted.forEach(id -> fetched.put(id, Optional.ofNullable(found.get(id))));
        }
    }

    private void begin(final Ask ask) {
        final Slot slot = plan.slots().get(ask.what());
        final Optional<Existence> existence = fetched.get(ask.of());
        if (slot == null) {
            fail(ask, "there is no such attribute");
        } else if (existence.isEmpty()) {
            fail(ask, "there is no " + ask.of());
        } else if (existence.get().given().containsKey(ask.what())) {
            have(ask, slot, existence.get().given().get(ask.what()), new Outcome.Given());
        } else {
            switch (slot.source()) {
                case Source.Given none -> fail(ask, "it has to be given, and is not");
                case Source.Usual(final var value) -> have(ask, slot, value, new Outcome.Usual());
                case Source.Derived(final var by) -> ready.add(new Working(ask, by));
            }
        }
    }

    /** {@code working} taken on as far as it goes: to the next thing that it has to wait for, or to its end. */
    private void carriedOn(final Working working) {
        while (true) {
            if (working.told.stages().size() < working.asked.size() && !heard(working)) {
                return;
            }
            final int stage = working.asked.size();
            if (stage == working.by.stages().size()) {
                compute(working);
                return;
            }
            final List<Ask> asks;
            try {
                asks = List.copyOf(working.by.stages().get(stage).asks(working.ask.of(), working.told));
            } catch (final RuntimeException refused) {
                fail(working.ask, "its stage " + (stage + 1) + " would not ask: " + refused.getMessage());
                return;
            }
            final Optional<String> wrong = wrong(working, working.by.stages().get(stage), asks);
            if (wrong.isPresent()) {
                fail(working.ask, "its stage " + (stage + 1) + " asks for " + wrong.get());
                return;
            }
            working.asked.add(asks);
            final Set<Ask> missing = new LinkedHashSet<>(asks);
            missing.removeAll(outcomes.keySet());
            working.waiting = missing.size();
            if (!missing.isEmpty()) {
                missing.forEach(one -> {
                    waiters.computeIfAbsent(one, any -> new ArrayList<>()).add(working);
                    want(one);
                });
                return;
            }
        }
    }

    /** What its last stage asked for told to it; or, where some of that could not be had, it fails for it. */
    private boolean heard(final Working working) {
        final List<ValueObject> values = new ArrayList<>();
        for (final Ask ask : working.asked.getLast()) {
            if (outcomes.get(ask) instanceof Outcome.Had(final var value, final var from)) {
                values.add(value);
            } else {
                over(working.ask, new Outcome.Failed("what it is derived from could not be had", Optional.of(ask)));
                return false;
            }
        }
        working.told = working.told.and(values);
        return true;
    }

    /** What a stage asks for that it may not, if anything. */
    private Optional<String> wrong(final Working working, final Stage stage, final List<Ask> asks) {
        final Reach reach = new Reach(working.told);
        for (final Ask ask : asks) {
            if (!stage.may().contains(ask.what())) {
                return Optional.of(ask + ", which it never said it might");
            }
            if (!ask.of().equals(working.ask.of()) && !reach.has(ask.of())) {
                return Optional.of(ask + ", which nothing that it was told leads to");
            }
        }
        return Optional.empty();
    }

    private void compute(final Working working) {
        final ValueObject value;
        try {
            value = computed.computeIfAbsent(new Same(working.by, working.told), same -> same.by().computed(same.told()));
        } catch (final RuntimeException refused) {
            fail(working.ask, working.by.name() + " refuses what it is told: " + refused.getMessage());
            return;
        }
        have(working.ask, plan.slots().get(working.ask.what()), value, new Outcome.Derived(working.by.name(),
                List.copyOf(working.asked)));
    }

    private void have(final Ask ask, final Slot slot, final ValueObject value, final Outcome.From from) {
        if (slot.value().isInstance(value)) {
            over(ask, new Outcome.Had(value, from));
        } else {
            fail(ask, "it came to " + value + ", which is no " + slot.value().getSimpleName());
        }
    }

    private void fail(final Ask ask, final String why) {
        over(ask, new Outcome.Failed(why, Optional.empty()));
    }

    /** What came of {@code ask}, and whoever waited for it and for nothing else taken on. */
    private void over(final Ask ask, final Outcome outcome) {
        outcomes.put(ask, outcome);
        for (final Working waiter : Optional.ofNullable(waiters.remove(ask)).orElse(List.of())) {
            waiter.waiting--;
            if (waiter.waiting == 0) {
                ready.add(waiter);
            }
        }
    }
}
