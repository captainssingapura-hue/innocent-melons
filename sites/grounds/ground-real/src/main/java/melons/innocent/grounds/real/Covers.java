package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Snowfall;

import java.util.function.DoubleBinaryOperator;

/**
 * What covers each spot of a real place: as the land-cover map has it where its file is in the cache, its edges made
 * to wander as they do on the ground, and by height and steepness where it is not or says nothing; and bare rock
 * wherever the land is too steep for any of it, or where its kind of rock stands bare.
 *
 * <p>The map is made from pictures, and is taken at its word but for two things it cannot be right in. It has pale rock
 * in the sun for snow: under the line where snow lasts, what it has as snow is bare ground, where the rock is known to
 * be pale. And it has shadow for water: water on a slope is bare ground too.
 */
final class Covers {

    /** How much upward a slope must face to keep trees on it, and to keep grass, earth or scree; or to hold water. */
    private static final double CLIFF = 0.5;
    private static final double STEEP = 0.62;
    private static final double HOLDS = 0.87;

    private final Covering covering;
    private final BareRock rock;
    private final double base;
    private final Edged edged;
    /** Whether the woods are bare: what lies under them is what fell from them, and no canopy. */
    private final boolean bare;
    private final boolean mapped = !"rule".equals(System.getProperty("land.cover"));
    /** Whether snow lies: then all that is not too steep for it is under snow, but where there is water. */
    private final boolean snowed = new Snowfall().lies();

    /** Of {@code place}, its heights over {@code base} metres, by {@code seen}; its woods {@code bare}, or not. */
    Covers(final Place place, final LandCover seen, final double base, final boolean bare) {
        this.covering = place.covering();
        this.rock = new BareRock(covering.stone());
        this.base = base;
        this.edged = new Edged(place, seen);
        this.bare = bare;
    }

    /** What covers a spot by how high over the base and how steep it is, alone. */
    Ground at(final double over, final double upward) {
        return covering.cover(base + over / 100, upward);
    }

    /** What covers the very spot, on a land as high as {@code high} says. */
    Ground at(final double across, final double along, final double over, final double upward,
              final DoubleBinaryOperator high) {
        final Cover said = mapped ? believed(edged.at(across, along), over, upward) : Cover.NONE;
        if (snowed && said != Cover.NONE && said != Cover.WATER) {
            return upward >= (said == Cover.TREES || said == Cover.MANGROVE ? CLIFF : STEEP) ? Ground.SNOW
                    : Ground.ROCK;
        }
        final Ground covers = covered(said, over, upward);
        final boolean slope = covers == Ground.FOREST || covers == Ground.GRASS || covers == Ground.SCREE;
        return slope && said != Cover.BUILT && said != Cover.WATER && said != Cover.WETLAND && rock.at(across, along,
                upward, covers, high) ? Ground.ROCK : covers;
    }

    /** Whether the map has water at the very spot, and there can be. */
    boolean wet(final double across, final double along, final double over, final double upward) {
        return mapped && upward >= HOLDS && believed(edged.at(across, along), over, upward) == Cover.WATER;
    }

    /** What the map has at a spot, but for what cannot be so there. */
    private Cover believed(final Cover said, final double over, final double upward) {
        final boolean glare = said == Cover.SNOW && covering.stone().pale() && base + over / 100 < covering.snow();
        return glare || said == Cover.WATER && upward < HOLDS ? Cover.BARE : said;
    }

    /** What covers a spot the map has as {@code said}, but for where its rock stands bare. */
    private Ground covered(final Cover said, final double over, final double upward) {
        return switch (said) {
            case NONE -> at(over, upward);
            case TREES, MANGROVE -> upward >= CLIFF ? bare ? Ground.SOIL : Ground.FOREST : Ground.ROCK;
            case GRASS, SHRUB, WETLAND -> upward >= STEEP ? Ground.GRASS : Ground.ROCK;
            case CROPS -> upward >= STEEP ? covering.farms().ground() : Ground.ROCK;
            case SNOW -> Ground.SNOW;
            case BARE, BUILT, WATER, MOSS -> upward >= STEEP ? Ground.SCREE : Ground.ROCK;
        };
    }
}
