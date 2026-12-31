package melons.innocent.core.onboard;

/** What an aeroplane is flown by just now. */
public enum By {
    /** By its autopilot, which holds what it is set to hold. */
    ITSELF,
    /**
     * By hand, much helped: asked to turn, to climb or to go faster; asked nothing it goes on straight, as high and as
     * fast as it then is. It cannot be stalled.
     */
    HELPED,
    /** By hand, helped: rolled and pitched; let go it stays as it leans and climbs. Nor can it be stalled so. */
    EASED,
    /** By hand and by nothing else: its surfaces are where its controls are. */
    BARE,
    /** By its flight manager: a whole flight, from strip to strip. */
    WHOLE
}
