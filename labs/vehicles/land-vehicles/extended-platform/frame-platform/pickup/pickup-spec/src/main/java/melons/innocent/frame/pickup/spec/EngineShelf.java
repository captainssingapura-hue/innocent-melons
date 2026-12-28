package melons.innocent.frame.pickup.spec;



/**
 * What an engine mount stands on, each side: a flat plate in from the rail's inner side with a gusset under it ahead
 * and behind, welded to the rail. In centimetres, on the right.
 *
 * @param along where its middle is along the frame, ahead of the front axle
 * @param out   how far out the mount's middle is
 * @param up    how high its top is over the ground
 * @param wide  how wide it is, along the frame
 * @param in    how far out its inner edge is
 * @param deep  how deep its gussets are at the rail
 * @param tip   how deep at its inner edge
 */
public record EngineShelf(double along, double out, double up, double wide, double in, double deep, double tip)
        implements EngineRest {

    /** What it is called, and what the rail calls where it is. */
    public static final String NAME = "engine mount bracket";

    public EngineShelf {
        if (in >= out || tip > deep) {
            throw new IllegalArgumentException("a shelf under its mount: " + in + ", " + out + ", " + deep);
        }
    }
}
