package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.List;
import java.util.stream.IntStream;

/** Something dug of any shape, said by the flat pieces that are left: a cutting that bends, climbs and leans. */
public final class Trench implements Dug {

    /**
     * How far under the lowest of it what is left is taken to go, in centimetres: further than any land lies under
     * anything, or what is far under it would be gone as well.
     */
    private static final double UNDER = 2_000_000;

    private final List<Flat> flats;
    private final List<Plane> planes;
    private final List<Bounds> rounds;
    private final Bounds round;
    private final Several left;
    /** Worked out once: a land with much dug in it is asked for this over and over. */
    private final int hash;

    public Trench(final List<Flat> flats) {
        this.flats = List.copyOf(flats);
        this.planes = flats.stream().map(Flat::plane).toList();
        this.rounds = flats.stream().map(Flat::round).toList();
        this.round = rounds.stream().reduce(Bounds::and).orElseThrow();
        this.left = new Several(flats, round.least().up() - UNDER);
        this.hash = this.flats.hashCode();
    }

    /** Of {@code whole}, the pieces {@code kept}, in order, and no fewer than one. */
    private Trench(final Trench whole, final List<Integer> kept) {
        this.flats = kept.stream().map(whole.flats::get).toList();
        this.planes = kept.stream().map(whole.planes::get).toList();
        this.rounds = kept.stream().map(whole.rounds::get).toList();
        this.round = rounds.stream().reduce(Bounds::and).orElseThrow();
        this.left = new Several(kept.stream().map(whole.left.all()::get).toList());
        this.hash = flats.hashCode();
    }

    @Override
    public Trench within(final Bounds box) {
        final List<Integer> kept = IntStream.range(0, flats.size()).filter(k -> over(rounds.get(k), box)).boxed()
                .toList();
        return kept.isEmpty() ? this : new Trench(this, kept);
    }

    private boolean over(final Bounds one, final Bounds box) {
        return one.least().across() <= box.most().across() && box.least().across() <= one.most().across() && one
                .least().along() <= box.most().along() && box.least().along() <= one.most().along();
    }

    /** Which of its pieces a spot is over or under; less than nothing, where none is. */
    private int at(final double across, final double along) {
        for (int k = 0; k < flats.size(); k++) {
            final Bounds box = rounds.get(k);
            if (across >= box.least().across() && across <= box.most().across() && along >= box.least().along()
                    && along <= box.most().along() && flats.get(k).holds(across, along)) {
                return k;
            }
        }
        return -1;
    }

    @Override
    public double high(final double across, final double along) {
        if (across < round.least().across() || across > round.most().across() || along < round.least().along()
                || along > round.most().along()) {
            return Double.POSITIVE_INFINITY;
        }
        final int at = at(across, along);
        return at < 0 ? Double.POSITIVE_INFINITY : planes.get(at).high(across, along);
    }

    @Override
    public Spot facing(final double across, final double along) {
        return planes.get(at(across, along)).facing();
    }

    @Override
    public List<Flat> flats() {
        return flats;
    }

    @Override
    public Bounds round() {
        return round;
    }

    @Override
    public Form.Off off(final Spot spot) {
        return left.off(spot);
    }

    @Override
    public Trench from(final Spot corner) {
        return new Trench(flats.stream().map(flat -> flat.from(corner)).toList());
    }

    @Override
    public boolean equals(final Object other) {
        return this == other || other instanceof Trench trench && hash == trench.hash && flats.equals(
                trench.flats);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    @Override
    public String toString() {
        return "dug to " + flats.size() + " flat pieces in " + round;
    }
}
