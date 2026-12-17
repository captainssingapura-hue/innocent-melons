package melons.innocent.core.moves;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.Footing;
import melons.innocent.core.subworld.Pacing;
import melons.innocent.core.subworld.Walkable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * What is round a figure as the core gathers it, before any engine runs: every surface near enough to be come onto,
 * and everything near enough to be in the way. Whoever is handed it asks nothing else of the world.
 *
 * @param surfaces the surfaces
 * @param solids   the things
 */
public record Surroundings(List<Walkable> surfaces, List<? extends Barring> solids) {

    /** How much lower the next surface is looked for from under one just found, and how many are looked through. */
    private static final double UNDER = 0.5;
    private static final int MOST = 8;
    /** How much higher a surface must be than another to be over it: less, and they are level. */
    private static final double LEVEL = 1e-6;

    public Surroundings {
        surfaces = List.copyOf(surfaces);
        solids = List.copyOf(solids);
    }

    /**
     * The highest surface at {@code spot} no higher than {@code from} and no more than {@code reach} under that; the
     * first, of those that are level.
     */
    public Optional<Found> top(final Spot spot, final double from, final double reach) {
        Optional<Found> best = Optional.empty();
        for (final Walkable surface : surfaces) {
            final Optional<Footing> there = surface.under(spot.across(), spot.along(), from, reach);
            if (there.isPresent() && there.get().high() <= from && there.get().high() >= from - reach
                    && (best.isEmpty() || there.get().high() > best.get().high() + LEVEL)) {
                best = Optional.of(new Found(surface, there.get()));
            }
        }
        return best;
    }

    /** Every surface at {@code spot} over {@code low} and no higher than {@code high}, the lowest first. */
    public List<Found> between(final Spot spot, final double low, final double high) {
        final List<Found> found = new ArrayList<>();
        Optional<Found> next = top(spot, high, high - low);
        while (next.isPresent() && next.get().high() > low && found.size() < MOST) {
            found.add(next.get());
            final double from = next.get().high() - UNDER;
            next = from > low ? top(spot, from, from - low) : Optional.empty();
        }
        found.sort(Comparator.comparingDouble(Found::high));
        return found;
    }

    /** Whether there is room for a figure on its feet at {@code feet}, what bears them, sloping or not, not counted. */
    public boolean fits(final Pacing.Figure figure, final Spot feet) {
        return figure.fits(box -> clear(box, feet, figure.steps(), 1), feet);
    }

    /** Whether {@code box}, a part of a body at {@code feet}, is clear of everything, by {@link Barring#bars}. */
    public boolean clear(final Bounds box, final Spot feet, final double steps, final double rises) {
        return solids.stream().noneMatch(solid -> solid.bars(box, feet, steps, rises));
    }
}
