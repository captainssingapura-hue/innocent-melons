package melons.innocent.earth.studies;

import melons.innocent.earth.globe.Spot;

/**
 * A place a study is checked by, or that it tells of.
 *
 * @param name what it is called
 * @param kind what it is
 * @param spot where it is
 */
public record Place(String name, Kind kind, Spot spot) {

    /** What a place is. */
    public enum Kind {
        TOWN("Town"),
        LIMESTONE_TOWERS("Limestone towers"),
        OTHER_LIMESTONE("Limestone, but not towers"),
        OTHER_PILLARS("Pillars and cliffs of other rock");

        private final String said;

        Kind(final String said) {
            this.said = said;
        }

        /** It in words. */
        public String said() {
            return said;
        }
    }
}
