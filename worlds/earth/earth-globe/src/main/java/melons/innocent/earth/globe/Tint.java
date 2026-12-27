package melons.innocent.earth.globe;

/** A colour laid over the land, thin enough that its heights are seen through it. */
public interface Tint {

    /** The colour at so many degrees north and east, as 0xFFRRGGBB, or nothing where there is none. */
    int colour(double north, double east);
}
