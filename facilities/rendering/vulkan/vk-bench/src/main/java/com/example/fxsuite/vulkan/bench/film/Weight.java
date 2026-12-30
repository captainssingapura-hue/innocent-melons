package com.example.fxsuite.vulkan.bench.film;

/**
 * What a flown camera can do, weighing what it does: in metres and seconds.
 *
 * @param fastest  how fast it goes over the ground at the most
 * @param climbs   how fast it climbs or sinks at the most
 * @param pulls    how much faster it gets in a second at the most, or how hard it turns
 * @param minds    how closely it minds where it should be: the less, the wider it goes in a turn
 * @param leans    how long it takes to lean over before it is pulled that way
 * @param over     how far over what is under it it is flown
 * @param trembles how much its picture trembles, as a share of how high that is
 */
public record Weight(double fastest, double climbs, double pulls, double minds, double leans, double over,
                     double trembles) {

    private static final double SHARE = 0.6;

    /** The same that can do anything it is asked, and still goes smoothly. */
    Weight free() {
        return new Weight(Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, minds, leans, over, trembles);
    }

    /** How fast it is planned to climb, for it to have something left: free or not, no faster than a drone could. */
    double climbing() {
        return SHARE * Math.min(climbs, 10);
    }
}
