package melons.innocent.powertrain.running;

import java.util.List;

/**
 * How hard an engine pulls with its throttle wide open, by how fast it turns: straight from each figure to the next,
 * and as the first and the last beyond them.
 *
 * @param at its figures, the slowest first
 */
public record Pulling(List<At> at) {

    /** One figure: so many newton metres at so many turns a minute. */
    public record At(double revs, double metres) {
    }

    public Pulling {
        at = List.copyOf(at);
        for (int k = 1; k < at.size(); k++) {
            if (at.get(k).revs() <= at.get(k - 1).revs()) {
                throw new IllegalArgumentException("figures from the slowest up: " + at.get(k));
            }
        }
        if (at.isEmpty() || at.stream().anyMatch(a -> !(a.metres() > 0))) {
            throw new IllegalArgumentException("an engine that pulls: " + at);
        }
    }

    /** How hard at {@code revs}, in newton metres. */
    public double pull(final double revs) {
        if (revs <= at.getFirst().revs()) {
            return at.getFirst().metres();
        }
        for (int k = 1; k < at.size(); k++) {
            final At more = at.get(k);
            if (revs <= more.revs()) {
                final At less = at.get(k - 1);
                return less.metres() + (more.metres() - less.metres()) * (revs - less.revs())
                        / (more.revs() - less.revs());
            }
        }
        return at.getLast().metres();
    }

    /** The hardest it pulls. */
    public double most() {
        return at.stream().mapToDouble(At::metres).max().orElseThrow();
    }
}
