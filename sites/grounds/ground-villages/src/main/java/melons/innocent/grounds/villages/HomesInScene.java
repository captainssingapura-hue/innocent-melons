package melons.innocent.grounds.villages;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Umbrella;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The houses of a land as one umbrella object that makes nothing until asked: which stand in a place is asked for that
 * ground alone, and a house is one of the few kinds, worked out once, where it stands. A house is named by where it
 * is, and found again by its name alone; within it are the house, by its own parts, and its plinth and steps.
 */
final class HomesInScene implements Umbrella {

    /** How far over the land's highest and under its lowest a house may reach. */
    private static final double TALLEST = 2_000;
    private static final double UNDER = 500;

    private final Homes homes;
    private final Bounds bounds;
    private final Map<String, Fitted> made = new ConcurrentHashMap<>();

    HomesInScene(final Homes homes, final Bounds land) {
        this.homes = homes;
        this.bounds = new Bounds(land.least().minus(new Spot(Homes.REACH, UNDER, Homes.REACH)), land.most().plus(
                new Spot(Homes.REACH, TALLEST, Homes.REACH)));
    }

    @Override
    public Bounds bounds() {
        return bounds;
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds.overlaps(where)) {
            return List.of();
        }
        final Spot middle = where.least().plus(where.most()).times(0.5);
        final double reach = Math.max(where.most().across() - where.least().across(), where.most().along() - where
                .least().along()) / 2 + Homes.REACH;
        final List<String> parts = new ArrayList<>();
        for (final Home home : homes.near(middle.across(), middle.along(), reach)) {
            if (made.computeIfAbsent(home.name(), any -> fitted(home)).round().overlaps(where)) {
                parts.add(home.name());
            }
        }
        parts.sort(null);
        return parts;
    }

    @Override
    public Fitted part(final String name) {
        return made.computeIfAbsent(name, asked -> homes.called(asked).map(this::fitted).orElseThrow(
                () -> new NoSuchElementException("no house is called " + asked)));
    }

    private Fitted fitted(final Home home) {
        return new Fitted(home.stands(), homes.kinds().thing(home.kind()));
    }
}
