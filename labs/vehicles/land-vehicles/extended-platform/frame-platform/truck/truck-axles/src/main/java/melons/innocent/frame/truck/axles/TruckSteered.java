package melons.innocent.frame.truck.axles;

import melons.innocent.parts.moving.Posture;

/**
 * A truck's front axle standing as it stands, its wheels turned: where all that turns with them has got to. How far
 * the steering gear's arm swings for how far they turn is looked for once, at a few swings either way; between those
 * it goes evenly.
 */
public final class TruckSteered {

    /** How far the arm swings one way and the other, in steps; beyond that its rods would draw straight. */
    private static final int BACK = 12;
    private static final int AHEAD = 14;
    private static final double STEP = 0.05;

    private final SteerTravel travel;
    private final SteerPosed posed;
    private final double[] turned = new double[BACK + AHEAD + 1];

    TruckSteered(final SteerPoints points) {
        this.travel = new SteerTravel(points);
        this.posed = new SteerPosed(points);
        for (int k = 0; k < turned.length; k++) {
            final SteerTravel.Pose pose = pose(k);
            turned[k] = (pose.turnedRight() + pose.turnedLeft()) / 2;
        }
    }

    /** How far they turn, to whichever side they turn less, in degrees: the middle of the two. */
    public double most() {
        return Math.min(-turned[0], turned[turned.length - 1]);
    }

    /** Where it has got to, its wheels turned {@code degrees} to the right, the middle of the two. */
    public Posture at(final double degrees) {
        final double to = Math.clamp(degrees, turned[0], turned[turned.length - 1]);
        int k = 1;
        while (turned[k] < to) {
            k++;
        }
        return posed.turned(pose(k - 1 + (to - turned[k - 1]) / (turned[k] - turned[k - 1])));
    }

    private SteerTravel.Pose pose(final double k) {
        return travel.at(0, 0, (k - BACK) * STEP);
    }
}
