package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * What the heavy pickup's frame has for what is slung between its rails: hooks for the exhaust, on the right, on the
 * crossmember under the cab, on the one ahead of the rear axle and on the one behind it; and on the left, what its
 * fuel tank's two straps hang from, on the crossmembers over that. Every figure chosen.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 */
record HeavySlung(double wheelbase, double ground) {

    Underslung all() {
        final double g = ground;
        final double r = -wheelbase;
        return new Underslung(List.of(), hangers(), List.of(
                new RodHook("front exhaust hook", "front cab crossmember", List.of(new RodHook.Bend(38, g + 8, -233.9),
                        new RodHook.Bend(38, g + 8, -231), new RodHook.Bend(38, g + 21, -231),
                        new RodHook.Bend(32.5, g + 21, -231))),
                new RodHook("middle exhaust hook", "axle crossmember", List.of(new RodHook.Bend(39, g + 26.8, r + 81.2),
                        new RodHook.Bend(39, g + 26.8, r + 87), new RodHook.Bend(39, g + 22, r + 88),
                        new RodHook.Bend(33.5, g + 22, r + 88))),
                new RodHook("rear exhaust hook", "front spare wheel crossmember", List.of(
                        new RodHook.Bend(39, g + 29, r - 45.1), new RodHook.Bend(39, g + 29, r - 38),
                        new RodHook.Bend(39, g + 21, r - 35), new RodHook.Bend(33.5, g + 21, r - 35)))));
    }

    private List<StrapHanger> hangers() {
        return List.of(hanger("front fuel tank hanger", "rear cab crossmember",
                        new StrapHanger.Hung(-44.25, ground + 15), new StrapHanger.Hung(-10.75, ground + 24.7)),
                hanger("rear fuel tank hanger", "axle crossmember",
                        new StrapHanger.Hung(-41.25, ground + 22.7), new StrapHanger.Hung(-10.75, ground + 22.7)));
    }

    private StrapHanger hanger(final String name, final String crossmember, final StrapHanger.Hung left,
                               final StrapHanger.Hung right) {
        return new StrapHanger(name, crossmember, List.of(left, right), ground + 6, ground + 9, 6);
    }
}
