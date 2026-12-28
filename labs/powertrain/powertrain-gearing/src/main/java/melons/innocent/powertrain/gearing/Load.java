package melons.innocent.powertrain.gearing;

/**
 * What a gearbox's last shaft turns, as the engine and the gearbox feel it: how hard they push it, how fast it has them
 * turn, and how it gets on its way. A vehicle on a road is one, with all that is between its gearbox and the road. The
 * gearbox asks no more of it than this, so the same engine and gearbox go before any, and the same load goes behind any
 * engine and gearbox.
 *
 * <p>Its speed is in metres a second and what pushes it in newtons, so of a vehicle they are those of the vehicle.
 * What else acts on it, the brakes on its wheels or the slope it is on, is in it already.
 */
public interface Load {

    /** How heavy it is to get going, in kilograms. */
    double heavy();

    /** How hard it is pushed for each newton metre at the gearbox's first shaft, {@code ratio} in, nothing lost. */
    double by(double ratio);

    /** How fast that shaft turns as it goes at {@code speed}, in turns a minute. */
    double turned(double speed, double ratio);

    /** What reaches it, as hard as {@code pull} turns that shaft: less pulling, and held back more. */
    double pushes(double pull, double ratio);

    /** As hard as {@code pushes}, or as it can be pushed. */
    double gripped(double pushes);

    /** What holds it back going steadily at {@code speed}, but for any brakes. */
    double against(double speed);

    /**
     * How fast it goes {@code seconds} on from {@code speed}, {@code pushes} on it; {@code moves} heavy, with what turns
     * in it and before it.
     */
    double moved(double speed, double pushes, double moves, double seconds);

    /** How much of what the engine could give is to be given at {@code speed}: less near as fast as it may go. */
    default double lets(final double speed) {
        return 1;
    }
}
