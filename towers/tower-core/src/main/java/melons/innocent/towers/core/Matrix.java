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

/**
 * The same tower under different settings, in rows: being built, so much of it done; in each envelope; and abandoned,
 * so much of its glass broken. Each says only what is otherwise with it than is usual.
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
        final double[] shares = {0.1, 0.3, 0.5, 0.7, 0.9};
        for (final double share : shares) {
            stood.add(one(stood, 0, "being built", Math.round(share * 100) + "% built", Map.of(tower.built(),
                    new Built(share))));
        }
        final List<Envelope> envelopes = List.of(new Envelope.CurtainWall(), new Envelope.Banded(),
                new Envelope.Punched(), new Envelope.Finned());
        for (final Envelope envelope : envelopes) {
            stood.add(one(stood, 1, "envelopes", envelope.getClass().getSimpleName(), Map.of(tower.envelope(),
                    envelope)));
        }
        final double[] broken = {0.1, 0.3, 0.6, 0.9};
        for (final double share : broken) {
            stood.add(one(stood, 2, "abandoned", Math.round(share * 100) + "% of its glass broken", Map.of(
                    tower.envelope(), new Envelope.Banded(), tower.wear(), new Wear(share, 7))));
        }
        return stood;
    }

    private Stood one(final List<Stood> before, final int row, final String called, final String said,
                      final Map<Attribute, ValueObject> given) {
        final int column = (int) before.stream().filter(other -> other.row().equals(called)).count();
        return new Stood(tower.existence(called + " " + (column + 1), given), called, said, (column - 2) * APART,
                row * APART);
    }

    /** Where they are had from. */
    public Existences existences() {
        final Map<Id, Existence> all = new HashMap<>();
        stood().forEach(one -> all.put(one.existence().id(), one.existence()));
        return wanted -> {
            final Map<Id, Existence> found = new HashMap<>(all);
            found.keySet().retainAll(wanted);
            return found;
        };
    }
}
