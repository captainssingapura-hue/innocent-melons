package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;

/**
 * What a stretch of the road comes to at its east end: a ramp, or the place where it turns back. Both are gone round
 * with the middle on the left, and have either carriageway's end there on its own side of the crest.
 */
public sealed interface Landing permits Ramp, Turn {

    /** Which way the crest goes there, eastward, in degrees from north. */
    double way();

    /** Where a carriageway comes to it from the west, or leaves it westward: the road's end there, the way it goes. */
    End westward(boolean westbound);

    /** How high that is, in metres over the sea. */
    double west(boolean westbound);

    /** How a carriageway rises there, told eastward whichever way it goes, as a share. */
    double rises(boolean westbound);
}
