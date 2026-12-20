package melons.innocent.grounds.roads;

import melons.innocent.towers.core.Glue;

/**
 * What a section is made of from its top down, as thick everywhere: set in its groundwork by as much as anything built
 * is, and standing out of it by the rest.
 */
public record Pavement() {

    private static final double THICK = 50;

    /** How thick it is, in centimetres. */
    public double thick() {
        return THICK;
    }

    /** How far its top is over its groundwork's. */
    public double proud() {
        return THICK - new Glue().thick();
    }
}
