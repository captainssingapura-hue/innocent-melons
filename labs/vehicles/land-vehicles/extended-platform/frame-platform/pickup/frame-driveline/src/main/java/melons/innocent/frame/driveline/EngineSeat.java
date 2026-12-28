package melons.innocent.frame.driveline;

import melons.innocent.frame.pickup.spec.FrameSize;

/**
 * How an engine is set in a frame and held there. In centimetres; every one chosen.
 *
 * @param crank      how high the crank's line is at its mounts over the bottom of the rails' straight middle
 * @param tipped     how far it is tipped down behind, in degrees
 * @param sump       its oil pan
 * @param boss       how far its block's boss stands out past its middle
 * @param bolt       how far round the bolt in that is
 * @param rubber     how far round a mount's rubber is
 * @param rubberHigh how high that is
 * @param arm        how far round the arm from it to the block is
 */
record EngineSeat(double crank, double tipped, Sump sump, double boss, double bolt, double rubber, double rubberHigh,
                  double arm) {

    /**
     * How deep an oil pan is.
     *
     * @param ahead ahead
     * @param deep  behind; as deep as ahead, and its floor is flat
     * @param from  how far behind the block's front the deep end begins
     * @param slope over how long its floor goes down to it
     */
    record Sump(double ahead, double deep, double from, double slope) {
    }

    /**
     * As a frame of {@code size} has it. In the light one its pan is shallow all along, to leave room for a front
     * differential hung under it. In the heavy one it is shallow over the crossmember it stands on, and deep behind,
     * where nothing of the live axle comes; so it is as low as that crossmember lets it be.
     */
    EngineSeat(final FrameSize size) {
        this(switch (size) {
            case LIGHT -> new EngineSeat(34, 3, new Sump(6.5, 6.5, 0, 0), 1.5, 1.1, 3, 4, 1.6);
            case HEAVY -> new EngineSeat(43, 3, new Sump(4, 17, 29, 4), 1.5, 1.2, 3.2, 5, 2);
        });
    }

    private EngineSeat(final EngineSeat as) {
        this(as.crank, as.tipped, as.sump, as.boss, as.bolt, as.rubber, as.rubberHigh, as.arm);
    }
}
