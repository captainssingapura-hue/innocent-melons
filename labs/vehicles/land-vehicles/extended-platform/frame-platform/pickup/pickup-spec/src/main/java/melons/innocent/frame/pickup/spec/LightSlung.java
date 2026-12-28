package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * What a light pickup's frame has for what is slung between its rails: brackets for the fuel tank, on the left between
 * the crossmember behind the cab and the one ahead of the rear axle; and hooks for the exhaust, on the right. Every
 * figure chosen.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 */
record LightSlung(double wheelbase, double ground) {

    private static final String AHEAD = "rear cab crossmember";
    private static final String BEHIND = "axle crossmember";
    private static final List<Double> STRAPS = List.of(-37.0, -18.0);

    /** All of it. */
    Underslung all() {
        return new Underslung(tank(), List.of(), exhaust());
    }

    /** What holds the tank, the front one first. */
    private List<TankBracket> tank() {
        final double g = ground;
        return List.of(new TankBracket("front fuel tank bracket", AHEAD, STRAPS, g + 2, g + 22.6, g + 22.1, -12, g + 5),
                new TankBracket("rear fuel tank bracket", BEHIND, STRAPS, g + 14.5, g + 32, g + 22.1, 11, g + 17.5));
    }

    /** What the exhaust hangs from, the front one first. */
    private List<RodHook> exhaust() {
        final double g = ground;
        final double r = -wheelbase;
        return List.of(new RodHook("front exhaust hook", AHEAD, List.of(new RodHook.Bend(41, g + 13, r + 166.4),
                        new RodHook.Bend(41, g + 22, r + 165), new RodHook.Bend(41, g + 22, r + 161.4),
                        new RodHook.Bend(35.5, g + 22, r + 161.4))),
                new RodHook("rear exhaust hook", BEHIND, List.of(new RodHook.Bend(40.5, g + 29.5, r + 47.7),
                        new RodHook.Bend(40.5, g + 28.5, r + 66), new RodHook.Bend(40.5, g + 27, r + 101.4),
                        new RodHook.Bend(36, g + 27, r + 101.4))));
    }
}
