package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Existences;
import melons.innocent.core.attributes.Id;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The same tower under different settings, in rows: being built, so much of its frame up and its panels in to some
 * floor; in each envelope; and abandoned, its panels gone here and there or blown in about one place. Each says only
 * what is otherwise with it than is usual, the state of its panels as one status.
 */
public record Matrix(Tower tower) {

    /** How far apart they stand, each way. */
    private static final double APART = 7_500;

    /** One of them, and where it stands. */
    public record Stood(Existence existence, String row, String said, double across, double along) {
    }

    public Matrix() {
        this(new Tower());
    }

    public List<Stood> stood() {
        final List<Stood> stood = new ArrayList<>();
        final int[][] rising = {{10, 0}, {30, 2}, {50, 7}, {70, 12}, {90, 17}};
        for (final int[] one : rising) {
            stood.add(one(stood, 0, "being built", one[0] + "% built, closed in to floor " + one[1], Map.of(
                    tower.built(), new Built(one[0] / 100.0), tower.status(), new Status.UpTo(new Status.All(
                            new Nothing()), one[1], new Intact()))));
        }
        final List<Envelope> envelopes = List.of(new Envelope.CurtainWall(), new Envelope.Banded(),
                new Envelope.Punched(), new Envelope.Finned());
        for (final Envelope envelope : envelopes) {
            stood.add(one(stood, 1, "envelopes", envelope.getClass().getSimpleName(), Map.of(tower.envelope(),
                    envelope)));
        }
        final Status whole = new Status.All(new Intact());
        final double[] gone = {0.1, 0.3, 0.6};
        for (final double share : gone) {
            stood.add(one(stood, 2, "abandoned", Math.round(share * 100) + "% of its panels gone", Map.of(
                    tower.status(), new Status.Scattered(whole, share, 7, new Nothing()))));
        }
        stood.add(one(stood, 2, "abandoned", "blown in about floor 10 of one side", Map.of(tower.status(),
                new Status.Blast(new Status.Scattered(whole, 0.05, 3, new Nothing()), new Where(Side.BACK, 10, 3),
                        4.2, new Nothing()))));
        return stood;
    }

    private Stood one(final List<Stood> before, final int row, final String called, final String said,
                      final Map<Attribute, ValueObject> given) {
        final int column = (int) before.stream().filter(other -> other.row().equals(called)).count();
        return new Stood(tower.existence(called + " " + (column + 1), given), called, said, (column - 2) * APART,
                row * APART);
    }

    /** Where they are had from, and their panels, each of which is made from its name when it is asked for. */
    public Existences existences() {
        final Map<Id, Existence> all = new HashMap<>();
        stood().forEach(one -> all.put(one.existence().id(), one.existence()));
        final WallPanel panel = new WallPanel(tower);
        return wanted -> {
            final Map<Id, Existence> found = new HashMap<>();
            for (final Id id : wanted) {
                Optional.ofNullable(all.get(id)).or(() -> panel.made(id)).ifPresent(one -> found.put(id, one));
            }
            return found;
        };
    }
}
