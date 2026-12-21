package melons.innocent.core.driving.balance;

/** What sets how far a motorcycle may lean, of the three things that may. */
public enum Limit {

    /** Something but its tyres would touch the ground. */
    CLEARANCE,
    /** Its tyres would let go. */
    GRIP,
    /** It could not turn so tightly on its steering's lock: so, slowly. */
    LOCK
}
