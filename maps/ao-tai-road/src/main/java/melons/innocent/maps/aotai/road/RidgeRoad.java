package melons.innocent.maps.aotai.road;

import melons.innocent.road.spec.Requirement;

/** The classes of road there are on the ridge: one, for tourists, and it where it climbs. */
public enum RidgeRoad implements Requirement {

    /** Along the mountain. */
    ALONG(60, 0.17),
    /** Round and round a tower, up or down: slowly, so that the tower may be narrow. */
    WINDING(40, 0.23),
    /** Winding up the mountain's side, steeper than anywhere else. */
    CLIMBING(40, 0.23),
    /** Round a hairpin of that, slower again and less steep. */
    HAIRPIN(30, 0.28);

    private final double speed;
    private final double grip;

    RidgeRoad(final double speed, final double grip) {
        this.speed = speed;
        this.grip = grip;
    }

    /** How fast it is designed for, in km/h. */
    public double speed() {
        return speed;
    }

    /** How much of its weight a car may lean on its tyres sideways in a bend there. */
    double grip() {
        return grip;
    }
}
