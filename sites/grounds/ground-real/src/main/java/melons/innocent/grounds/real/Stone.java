package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Rock;
import java.util.Arrays;
import melons.innocent.grounds.core.Ground;

/**
 * The kinds of rock a land may be of: what is stated of a place, by its region or by itself. Each says how steep a
 * slope of it is before it stands bare, for the one rule of {@link BareRock}; what it and its scree look like; and
 * whether it is so pale that a map made from pictures has it for snow. Steepness is in degrees, as it comes out of
 * heights some 30 m apart, which have a cliff gentler than it is, unless said otherwise.
 */
public enum Stone {

    /** Nothing said: only what is a cliff in the heights themselves is bare, as {@link Covers} has it. */
    UNSAID(Rock.UNSAID, 90, 90, 90, false),

    /**
     * Granite, and gneiss as old and as hard. It breaks along joints far apart, makes soil slowly and sheds it in
     * slabs, so its steep faces are bare. In the Sierra Nevada a slope over 42 degrees is bedrock; that is taken for
     * slopes the map has as woods. Where it has none there is less to hold the soil, and it is taken 4 degrees less,
     * which is chosen.
     */
    GRANITE(Rock.GRANITE, 38, 38, 42, false),

    /**
     * Dolomite, as the pale mountains are of that have their name from it. It breaks small and falls, so its walls
     * stand over long slopes of their own scree, and scree lies no steeper than it can rest, some 35 degrees and 36 at
     * the most. Round Pragser Wildsee, by a survey 2.5 m apart, what the map has as bare is most at 30 to 35 degrees
     * and falls away over 40: so half of it is taken for rock at 38. Turf and woods hold on longer, on ledges, how
     * much is chosen.
     */
    DOLOMITE(Rock.DOLOMITE, 38, 45, 48, true) {
        @Override
        Ground of(final Ground covers) {
            return covers == Ground.ROCK ? Ground.DOLOMITE : covers == Ground.SCREE ? Ground.DOLOMITE_SCREE : covers;
        }
    };

    private final Rock said;
    private final double open;
    private final double turfed;
    private final double wooded;
    private final boolean pale;

    Stone(final Rock said, final double open, final double turfed, final double wooded, final boolean pale) {
        this.said = said;
        this.open = open;
        this.turfed = turfed;
        this.wooded = wooded;
        this.pale = pale;
    }

    /** The word for it. */
    Rock said() {
        return said;
    }

    /** The one there is that word for. */
    Stone of(final Rock rock) {
        return Arrays.stream(values()).filter(one -> one.said == rock).findFirst().orElseThrow();
    }

    /** How steep, in degrees, a middling slope of it is that stands half bare, where else there is {@code covers}. */
    double bares(final Ground covers) {
        return covers == Ground.FOREST ? wooded : covers == Ground.GRASS ? turfed : open;
    }

    /** Whether it is so pale in the sun that pictures from over the Earth have it for snow. */
    boolean pale() {
        return pale;
    }

    /** What covers a spot, its rock and its scree being of this. */
    Ground of(final Ground covers) {
        return covers;
    }
}
