package melons.innocent.demos.minimap;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Pitch;
import melons.innocent.grounds.core.PitchSize;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.walk.Laid;
import melons.innocent.grounds.works.Levelled;

import java.util.List;
import java.util.Map;

/**
 * The village's football pitch, 60 m by 40, in a field at its west edge by the road: held in a low enclosure, on a bed
 * levelled for it in the field, since the land falls two metres under it.
 */
record VillagePitch() {

    static final String NAME = "the village pitch";
    /** Where its middle is across the map and along it, in centimetres. */
    private static final double ACROSS = -31_200;
    private static final double ALONG = 1_200;

    Levelled laid() {
        final Pitch pitch = new Pitch();
        return new Levelled(new Laid(List.of(new Laid.Stood(pitch, pitch.existence(NAME, Map.of(pitch.size(),
                new PitchSize(6_000, 4_000, 300), pitch.holding(), new Holding.Enclosed(20, 25, 0))), "on a bed of its"
                        + " own", new Spot(ACROSS, 0, ALONG)))), 0);
    }

    /** The ground its bed takes, and its banks. */
    Oblong ground() {
        final Bounds bed = laid().bed();
        final Spot middle = bed.middle();
        final Spot half = bed.most().minus(middle);
        return new Oblong(middle.across(), middle.along(), half.across() + 250, half.along() + 250);
    }
}
