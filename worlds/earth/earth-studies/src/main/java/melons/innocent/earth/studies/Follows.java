package melons.innocent.earth.studies;

/** What a border between regions follows, which says how sharp it is and what it is to be fitted to. */
public enum Follows {

    RIVER("a river"),
    FOOT("the foot of mountains"),
    LAVAS("the edge of lavas"),
    /** Nothing sharp: one region goes over into the other. */
    GRADUAL("nothing sharp"),
    /** Nothing at all: only how far the study goes. */
    EDGE("the edge of the study");

    private final String said;

    Follows(final String said) {
        this.said = said;
    }

    /** It in words. */
    public String said() {
        return said;
    }
}
