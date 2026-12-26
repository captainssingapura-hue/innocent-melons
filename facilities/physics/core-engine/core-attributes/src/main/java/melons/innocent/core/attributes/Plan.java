package melons.innocent.core.attributes;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Every attribute there is, and where each comes from: one source to each. It speaks of kinds and of no existence, so
 * whatever is wrong with it is known before there is any.
 */
public record Plan(Map<Attribute, Slot> slots) {

    public Plan {
        slots = Map.copyOf(slots);
    }

    /** What is wrong with it, in words: nothing, for one that may be resolved by. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Map<Attribute, Set<Attribute>> reads = new HashMap<>();
        slots.forEach((attribute, slot) -> {
            if (slot.source() instanceof Source.Usual(final var value) && !slot.value().isInstance(value)) {
                problems.add(attribute + " is usually " + value + ", which is no " + slot.value().getSimpleName());
            }
            reads.put(attribute, read(slot));
        });
        reads.forEach((attribute, read) -> read.stream().filter(one -> !slots.containsKey(one)).forEach(one ->
                problems.add(attribute + " is derived from " + one + ", and there is no such attribute")));
        circle(reads).ifPresent(problems::add);
        return problems.stream().sorted().toList();
    }

    private Set<Attribute> read(final Slot slot) {
        return slot.source() instanceof Source.Derived(final Derivation by) ? by.stages().stream()
                .flatMap(stage -> stage.may().stream()).collect(Collectors.toCollection(LinkedHashSet::new)) : Set.of();
    }

    /** A way round from some attribute back to itself, if there is one, whatever existences there may be. */
    private Optional<String> circle(final Map<Attribute, Set<Attribute>> reads) {
        // whatever reads nothing that is left is taken away, again and again: what cannot be is in a circle, or reads one
        final Map<Attribute, Set<Attribute>> left = new LinkedHashMap<>();
        reads.forEach((attribute, read) -> left.put(attribute, read.stream().filter(reads::containsKey)
                .collect(Collectors.toCollection(LinkedHashSet::new))));
        final Map<Attribute, List<Attribute>> readers = new HashMap<>();
        left.forEach((attribute, read) -> read.forEach(one -> readers.computeIfAbsent(one, any -> new ArrayList<>())
                .add(attribute)));
        final List<Attribute> free = new ArrayList<>(left.keySet().stream().filter(one -> left.get(one).isEmpty())
                .toList());
        while (!free.isEmpty()) {
            final Attribute one = free.removeLast();
            left.remove(one);
            for (final Attribute reader : readers.getOrDefault(one, List.of())) {
                left.get(reader).remove(one);
                if (left.get(reader).isEmpty()) {
                    free.add(reader);
                }
            }
        }
        return left.isEmpty() ? Optional.empty() : Optional.of(round(left));
    }

    private String round(final Map<Attribute, Set<Attribute>> left) {
        final List<Attribute> way = new ArrayList<>();
        Attribute at = left.keySet().stream().min(Comparator.comparing(Attribute::toString)).orElseThrow();
        while (!way.contains(at)) {
            way.add(at);
            at = left.get(at).iterator().next();
        }
        final List<Attribute> circle = new ArrayList<>(way.subList(way.indexOf(at), way.size()));
        circle.add(at);
        return circle.stream().map(Attribute::toString).collect(Collectors.joining(", which reads "))
                + ": a circle";
    }
}
