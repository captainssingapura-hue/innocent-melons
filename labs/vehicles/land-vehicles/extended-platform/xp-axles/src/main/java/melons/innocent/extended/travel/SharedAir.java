package melons.innocent.extended.travel;

import java.util.List;

/**
 * Air that the springs of several axles share, let in and out by a valve as the vehicle rides too low or too high: how
 * hard it pushes on one axle depends on where another is, so it is said for all of them together. What an axle's
 * springs do apart from that is its own ({@link Springing}).
 */
public interface SharedAir {

    /**
     * How hard it pushes each axle's wheels down and the vehicle up, in newtons, all of them {@code lifted} so: one for
     * each, from the front; nought where an axle has none of it.
     */
    List<Springing.Pushed> at(List<Lifted> lifted);
}
