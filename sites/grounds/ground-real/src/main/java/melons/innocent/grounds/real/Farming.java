package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.CropsKind;
import java.util.Arrays;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;

/**
 * What a land's fields are planted with: stated of a place, by its region or by itself, beside its rock and its woods.
 * Where there are fields at all is the maps' to say.
 */
public enum Farming {

    /**
     * Nothing said: what the valleys north of the Ao-Tai ridge are said to grow, cabbage, lettuce, cauliflower and
     * tomato, with maize and potato besides, in shares that are chosen; in small fields, the soil seen between the
     * rows.
     */
    UNSAID(CropsKind.UNSAID, 80, Ground.SOIL) {
        @Override
        Growing crop(final double share) {
            return share < 0.30 ? Growing.CABBAGE : share < 0.45 ? Growing.LETTUCE : share < 0.55 ? Growing.CAULIFLOWER
                    : share < 0.65 ? Growing.TOMATO : share < 0.85 ? Growing.MAIZE : Growing.POTATO;
        }
    },

    /**
     * What the English Midlands grow: wheat, barley and oilseed rape, by how much land each had in the East Midlands
     * in 2024, 269, 146 and 47 thousand hectares; what else there is, beans and oats and beet, is left out. The fields
     * are large, which is chosen, and drilled so close that no soil is seen from over them.
     */
    ENGLISH(CropsKind.ENGLISH, 200, Ground.FADED_GRASS) {
        @Override
        Growing crop(final double share) {
            return share < 0.58 ? Growing.WHEAT : share < 0.90 ? Growing.BARLEY : Growing.OILSEED_RAPE;
        }
    };

    private final CropsKind said;
    private final double field;
    private final Ground ground;

    Farming(final CropsKind said, final double field, final Ground ground) {
        this.said = said;
        this.field = field;
        this.ground = ground;
    }

    /** The word for it. */
    CropsKind said() {
        return said;
    }

    /** The one there is that word for. */
    Farming of(final CropsKind crops) {
        return Arrays.stream(values()).filter(one -> one.said == crops).findFirst().orElseThrow();
    }

    /** Which crop a field has, by a share of one. */
    abstract Growing crop(double share);

    /** How large a field is each way, in metres. */
    double field() {
        return field;
    }

    /** What a field is from too far off for its plants to be seen, and between them. */
    Ground ground() {
        return ground;
    }
}
