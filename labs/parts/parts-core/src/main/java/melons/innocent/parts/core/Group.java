package melons.innocent.parts.core;

/**
 * Which group of the platform a part belongs to: shown or hidden together, finished alike.
 */
public enum Group {
    UNDERBODY("Body"),
    FRAME("Frame"),
    EXHAUST("Exhaust"),
    SUBFRAMES("Subframes"),
    LINKS("Suspension links"),
    CARRIERS("Wheel carriers and hubs"),
    SPRINGS("Springs"),
    DAMPERS("Dampers"),
    BRAKES("Brake discs"),
    CALIPERS("Brake calipers"),
    DRIVELINE("Driveline"),
    FUEL("Fuel tank"),
    COOLING("Cooling"),
    COUPLING("Trailer coupling"),
    ENGINE("Engine"),
    COVERS("Engine covers"),
    BODYWORK("Body panels"),
    GLASS("Windows"),
    ROOF("Glass roof"),
    TRIM("Bumpers and trim"),
    LAMPS("Lamps"),
    TAIL_LAMPS("Tail lamps"),
    SIGNALS("Rear indicators"),
    PLATES("Number plates"),
    BADGES("Badges"),
    SEATS("Seats and bed"),
    /** Whoever is drawn sat in it: not their head, which goes with the roof. */
    CREW("Whoever is in it"),
    STEERING("Steering"),
    WHEELS("Wheels"),
    TYRES("Tyres"),
    /** No vehicle's: what one is stood on to be tried. */
    RACK("Test rack");

    private final String title;

    Group(final String title) {
        this.title = title;
    }

    /** What it is called. */
    public String title() {
        return title;
    }
}
