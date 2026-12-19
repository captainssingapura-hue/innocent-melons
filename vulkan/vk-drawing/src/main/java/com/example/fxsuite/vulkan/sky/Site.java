package com.example.fxsuite.vulkan.sky;

/**
 * A place on the Earth, for the sky to be worked out over: how far north of the equator it is and how far east of
 * Greenwich, in degrees; south and west are less than nothing.
 */
public record Site(double latitude, double longitude) {

    /** Metres to a degree of latitude, near enough anywhere. */
    private static final double DEGREE = 111_195;

    /**
     * The latitude and the longitude of a spot {@code north} metres north of this and {@code east} metres east of
     * it, the Earth taken for a ball: near enough over the few tens of kilometres a land reaches.
     */
    public double[] offset(final double north, final double east) {
        return new double[] {latitude + north / DEGREE, longitude + east / (DEGREE * Math.max(0.01, Math.cos(
                Math.toRadians(latitude))))};
    }

    public Site {
        if (!(Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180)) {
            throw new IllegalArgumentException("a place is no further north or south than a pole, nor further east"
                    + " or west than half round: " + latitude + ", " + longitude);
        }
    }
}
