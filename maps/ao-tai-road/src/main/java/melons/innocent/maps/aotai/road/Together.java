package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;

/**
 * An end of the one road for both ways, told eastward, where the two carriageways part from each other or come
 * together: the two lie in one plane with it.
 *
 * @param whole the end, along its left edge
 */
record Together(End whole) {

    /** Where a carriageway goes on from that road, or comes to it. */
    End beside(final boolean westbound) {
        final Lanes lanes = new RidgeStandard().lanes();
        if (westbound) {
            return new End(whole.at(), whole.slope(), whole.fall(), whole.bend(), lanes.reversed()).reversed();
        }
        return new End(whole.across(lanes.width() + new RidgeStandard().apart()), whole.slope(), whole.fall(), whole
                .bend(), lanes);
    }
}
