package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.WoodsKind;
import java.util.Arrays;
import melons.innocent.plants.mocks.Growing;

/**
 * The kinds of woods a land may have: what is stated of a place, by its region or by itself, beside its rock. Each says
 * what trees they are of, by how high over the sea they stand, and how close; where there are woods at all, and how
 * high they reach, is the maps' to say.
 */
public enum Woodland {

    /** Nothing said: broadleaves of two greens, and more conifers among them the higher the land; one to each 10 m. */
    UNSAID(WoodsKind.UNSAID, 1, 1) {
        @Override
        Growing sort(final double sea, final Chance chance) {
            return chance.share(40) < between(sea, 1_200, 2_800, 0.12, 0.87) ? Growing.CONIFER : chance.share(48) < 0.4
                    ? Growing.PALE_BROADLEAF : Growing.BROADLEAF;
        }
    },

    /**
     * Spruce with larch among it, as the inner Alps have. In South Tyrol spruce is the commonest wood over 1,000 m and
     * stands close up to 1,500 or 1,600; higher it opens and larch comes in, and larch, with stone pine, goes on
     * without it to where trees end at 2,300 to 2,400 m. Of all the spruce and larch there one in four is a larch.
     * How much of a wood is larch at either end is chosen, for that; and the stone pines are left to the spruces, there
     * being none here yet. Their crowns are slim, so three stand where one broadleaf would, which is chosen too.
     */
    ALPINE(WoodsKind.ALPINE, 2, 0.75) {
        @Override
        Growing sort(final double sea, final Chance chance) {
            return chance.share(40) < between(sea, 1_500, 2_300, 0.10, 0.55) ? Growing.LARCH : Growing.SPRUCE;
        }
    },

    /** The low country of the wet tropics: broadleaves, green all year, few of them pale; and no conifers. */
    TROPICAL(WoodsKind.TROPICAL, 1, 1) {
        @Override
        Growing sort(final double sea, final Chance chance) {
            return chance.share(48) < 0.2 ? Growing.PALE_BROADLEAF : Growing.BROADLEAF;
        }
    };

    private final WoodsKind said;
    private final int aside;
    private final double stands;

    Woodland(final WoodsKind said, final int aside, final double stands) {
        this.said = said;
        this.aside = aside;
        this.stands = stands;
    }

    /** The word for it. */
    WoodsKind said() {
        return said;
    }

    /** The one there is that word for. */
    Woodland of(final WoodsKind woods) {
        return Arrays.stream(values()).filter(one -> one.said == woods).findFirst().orElseThrow();
    }

    /** What tree stands at a spot so high over the sea, in metres. */
    abstract Growing sort(double sea, Chance chance);

    /** How many trees there is room for from side to side of a 10 m square of it, each way. */
    int aside() {
        return aside;
    }

    /** What share of those places has its tree. */
    double stands() {
        return stands;
    }

    /** From {@code least} at {@code low} metres over the sea and under it, evenly to {@code most} at {@code high}. */
    double between(final double sea, final double low, final double high, final double least, final double most) {
        return Math.clamp(least + (most - least) * (sea - low) / (high - low), least, most);
    }
}
