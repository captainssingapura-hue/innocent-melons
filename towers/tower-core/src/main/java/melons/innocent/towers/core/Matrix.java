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
 * The same tower under different settings, in rows: being built, its core, its frame and its envelope each so far
 * on; in each envelope; and abandoned, its panels gone here and there or blown in about one place. Each says only
 * what is otherwise with it than is usual, the state of its panels as one status.
 */
public record Matrix(Tower tower, int many, List<Stood> said) {

    public Matrix {
        said = List.copyOf(said);
    }

    /** The matrix, or so many towers varied by chance. */
    public Matrix(final Tower tower, final int many) {
        this(tower, many, List.of());
    }

    /** Those towers and no others, each where it is said to stand: none at all, where none is said. */
    public Matrix(final Tower tower, final List<Stood> said) {
        this(tower, said.isEmpty() ? NONE : 0, said);
    }

    /** How many is said where no tower at all stands. */
    private static final int NONE = -1;

    /** How far apart they stand, each way. */
    private static final double APART = 7_500;

    /** One of them, and where it stands. */
    public record Stood(Existence existence, String row, String said, double across, double along) {
    }

    public Matrix() {
        this(new Tower());
    }

    /** The matrix itself, its rows as they are written. */
    public Matrix(final Tower tower) {
        this(tower, 0);
    }

    /** Those of the matrix; or, where {@code many} is said, so many towers that vary by chance in their place. */
    public List<Stood> stood() {
        if (!said.isEmpty() || many == NONE) {
            return said;
        }
        if (many > 0) {
            return new Varied(tower, many).stood();
        }
        final List<Stood> stood = new ArrayList<>();
        // its core, its frame and its envelope, each so many hundredths built
        final int[][] rising = {{25, 15, 0}, {50, 40, 10}, {75, 65, 35}, {100, 90, 60}, {100, 100, 85}};
        for (final int[] one : rising) {
            stood.add(one(stood, 0, "being built", "core " + one[0] + "%, frame " + one[1] + "%, envelope " + one[2]
                    + "%", Map.of(tower.built(), new Built(one[0] / 100.0, one[1] / 100.0, one[2] / 100.0))));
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
            stood.add(one(stood, 2, "abandoned", Math.round(share * 100) + "% of its glass gone", Map.of(
                    tower.status(), new Status.Scattered(whole, share, 7, new Unglazed()))));
        }
        stood.add(one(stood, 2, "abandoned", "blown in about floor 10 of one side", Map.of(tower.status(),
                new Status.Blast(new Status.Scattered(whole, 0.05, 3, new Unglazed()), new Where(Side.BACK, 10, 3),
                        4.2, new Nothing()))));
        final Envelope brick = new Envelope.Punched();
        stood.add(one(stood, 3, "dressed", "brick with a cornice", Map.of(tower.envelope(), brick, tower.top(),
                new Top.Cornice())));
        stood.add(one(stood, 3, "dressed", "brick with corner stones", Map.of(tower.envelope(), brick,
                tower.corners(), new Corners.Stones())));
        stood.add(one(stood, 3, "dressed", "brick with both", Map.of(tower.envelope(), brick, tower.top(),
                new Top.Cornice(), tower.corners(), new Corners.Stones())));
        stood.add(one(stood, 3, "dressed", "banded concrete with both", Map.of(tower.envelope(),
                new Envelope.Banded(), tower.top(), new Top.Cornice(), tower.corners(), new Corners.Stones())));
        return stood;
    }

    private Stood one(final List<Stood> before, final int row, final String called, final String said,
                      final Map<Attribute, ValueObject> given) {
        final int column = (int) before.stream().filter(other -> other.row().equals(called)).count();
        return new Stood(tower.existence(called + " " + (column + 1), given), called, said, (column - 2) * APART,
                row * APART);
    }

    /** Where they are had from, and what is attached to them, each made from its name when it is asked for. */
    public Existences existences() {
        return existences(tower);
    }

    /**
     * Where they are had from where they are buildings of {@code of}, which need not be a tower, and what is attached
     * to them by the kinds {@code of} has attached, each made from its name when it is asked for.
     */
    public Existences existences(final Standable of) {
        final Map<Id, Existence> all = new HashMap<>();
        stood().forEach(one -> all.put(one.existence().id(), one.existence()));
        return wanted -> {
            final Map<Id, Existence> found = new HashMap<>();
            for (final Id id : wanted) {
                Optional.ofNullable(all.get(id)).or(() -> of.kinds().stream().flatMap(kind -> kind.made(id).stream())
                        .findFirst()).ifPresent(one -> found.put(id, one));
            }
            return found;
        };
    }
}
