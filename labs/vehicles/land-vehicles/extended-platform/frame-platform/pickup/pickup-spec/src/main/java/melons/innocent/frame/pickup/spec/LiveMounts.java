package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.spec.Mount;

import java.util.List;

/**
 * What a frame holds a live front axle by, but for its coils' towers: the hangers its two radius arms are hinged in,
 * behind it; the brackets its dampers hang from; the one its Panhard rod is hinged in; and where its steering gear is
 * bolted, inside the left rail; and what its anti-roll bar's links hang from.
 *
 * @param arm    a radius arm's hanger, one each side
 * @param damper a damper's bracket, likewise
 * @param rod    the Panhard rod's bracket, on the left alone
 * @param gear   where the middle of the steering gear is along the frame
 * @param link   what an anti-roll bar's link hangs from, one each side
 */
public record LiveMounts(BoltHanger arm, ArmBracket damper, RodBracket rod, double gear,
                         BoltHanger link) {

    /** What the rail calls where the steering gear is bolted. */
    public static final String GEAR = "steering gear";
    /** What it calls where the rubber stop over the axle is, and the stop is called. */
    public static final String STOP = "front bump stop";

    /** Where each meets the rail. */
    List<Mount> mounts() {
        return List.of(new Mount(arm.name(), arm.along(), arm.on() != BoltHanger.On.INSIDE),
                new Mount(damper.name(), damper.along(), true), new Mount(rod.name(), rod.along(), false),
                new Mount(GEAR, gear, false), new Mount(STOP, 0, false),
                new Mount(link.name(), link.along(), link.on() != BoltHanger.On.INSIDE));
    }
}
