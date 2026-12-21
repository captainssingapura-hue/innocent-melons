package melons.innocent.maps.aotai.road;

import melons.innocent.road.sections.End;

/** A landing that the road goes on from eastward: either carriageway has its end there too. */
public sealed interface Joining extends Landing permits Ramp, Winding {

    /** Whether both carriageways go along it as one road. */
    boolean together();

    /** Which way the road goes on from it eastward, in degrees from north. */
    double wayEast();

    /** Where a carriageway leaves it eastward, or comes to it from the east. */
    End eastward(boolean westbound);

    /** How high a carriageway is there, in metres over the sea. */
    double east(boolean westbound);

    /** How it rises there, told eastward whichever way it goes, as a share. */
    double risesEast(boolean westbound);
}
