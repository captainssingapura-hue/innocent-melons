package melons.innocent.grounds.core;

/**
 * Whether snow lies on the land: in winter ({@code -Dland.growth.woods=winter}), unless {@code -Dland.snow=false}
 * says the winter is a bare one. Where it lies, whatever is not too steep for it is under snow, and nothing low
 * grows through it.
 */
public record Snowfall(boolean winter, boolean wanted) {

    /** As the run was started. */
    public Snowfall() {
        this("winter".equals(System.getProperty("land.growth.woods")),
                !"false".equals(System.getProperty("land.snow")));
    }

    /** Whether snow lies. */
    public boolean lies() {
        return winter && wanted;
    }
}
