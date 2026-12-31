package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.core.Ground;

/**
 * What covers a piece of the Earth by how high it is over the sea and how steep, said as three lines, in metres:
 * snow lies from the snow line up wherever it can; under it bare scree down to where meadow begins; meadow down to
 * the tree line, and forest under that; and bare rock wherever it is too steep for whatever would be there. The lines
 * are rough figures for a place, not measured. And of what rock it is, which says how steep it is where it stands bare;
 * and what trees its woods are of, and what its fields grow.
 *
 * @param snow  where snow begins to lie
 * @param bare  where scree begins
 * @param trees where forest ends
 * @param stone the kind of rock it is of
 * @param woods the kind of woods it has
 * @param farms what its fields are planted with
 */
public record Covering(double snow, double bare, double trees, Stone stone, Woodland woods,
                       Farming farms) {

    /** How much upward a slope must face for snow to lie on it, for scree or meadow, and for forest to stand. */
    private static final double SNOW_LIES = 0.62;
    private static final double GENTLE = 0.78;
    private static final double WOODED = 0.6;

    /** With nothing said of its rock, or of its woods. */
    public Covering(final double snow, final double bare, final double trees) {
        this(snow, bare, trees, Stone.UNSAID);
    }

    /** With nothing said of its woods. */
    public Covering(final double snow, final double bare, final double trees, final Stone stone) {
        this(snow, bare, trees, stone, Woodland.UNSAID);
    }

    /** With nothing said of its fields. */
    public Covering(final double snow, final double bare, final double trees, final Stone stone,
                    final Woodland woods) {
        this(snow, bare, trees, stone, woods, Farming.UNSAID);
    }

    /** As the leaves of a land say it. */
    Covering(final PlaceCharacter said) {
        this(said.snow(), said.scree(), said.trees(), Stone.UNSAID.of(said.rock()), Woodland.UNSAID.of(said.woods()),
                Farming.UNSAID.of(said.crops()));
    }

    /** It as the leaves of a land say it. */
    PlaceCharacter said() {
        return new PlaceCharacter(snow, bare, trees, stone.said(), woods.said(), farms.said());
    }

    /** What covers a spot so high over the sea, in metres, that faces so much upward. */
    public Ground cover(final double sea, final double upward) {
        if (sea >= snow && upward >= SNOW_LIES) {
            return Ground.SNOW;
        }
        if (sea < trees) {
            return upward >= WOODED ? Ground.FOREST : Ground.ROCK;
        }
        if (upward < GENTLE) {
            return Ground.ROCK;
        }
        return sea >= bare ? Ground.SCREE : Ground.GRASS;
    }
}
