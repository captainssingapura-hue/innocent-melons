package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Everything that was resolved: what was asked for, and all that was reached for it, each with why it is as it is. */
public record Resolved(Map<Ask, Outcome> outcomes) {

    private static final String DEEPER = "  ";

    public Resolved {
        outcomes = Map.copyOf(outcomes);
    }

    /** The value asked for, or nothing where it could not be had. */
    public <V extends ValueObject> Optional<V> value(final Ask ask, final Class<V> as) {
        return outcomes.get(ask) instanceof Outcome.Had(final var value, final var from) ? Optional.of(as.cast(value))
                : Optional.empty();
    }

    /** Everything that went wrong of itself, in words; what only failed for something else is not said again. */
    public List<String> problems() {
        return outcomes.entrySet().stream().filter(one -> one.getValue() instanceof Outcome.Failed(final var why,
                final var because) && because.isEmpty()).map(one -> one.getKey() + ": "
                + ((Outcome.Failed) one.getValue()).why()).sorted().toList();
    }

    /**
     * Why what is asked for is as it is, down to what was given or is usual, a line to each thing and what it reads
     * under it.
     */
    public String why(final Ask ask) {
        final StringBuilder said = new StringBuilder();
        why(ask, "", said);
        return said.toString();
    }

    private void why(final Ask ask, final String deep, final StringBuilder said) {
        said.append(deep).append(ask).append(" ");
        switch (outcomes.get(ask)) {
            case null -> said.append("was never asked for\n");
            case Outcome.Failed(final var why, final var because) -> {
                said.append("could not be had: ").append(why).append("\n");
                because.ifPresent(one -> why(one, deep + DEEPER, said));
            }
            case Outcome.Had(final var value, final var from) -> {
                said.append("is ").append(value);
                switch (from) {
                    case Outcome.Given given -> said.append(", given\n");
                    case Outcome.Usual usual -> said.append(", as is usual\n");
                    case Outcome.Derived(final var by, final var stages) -> {
                        said.append(", by ").append(by).append("\n");
                        stages.forEach(stage -> stage.forEach(one -> why(one, deep + DEEPER, said)));
                    }
                }
            }
        }
    }
}
