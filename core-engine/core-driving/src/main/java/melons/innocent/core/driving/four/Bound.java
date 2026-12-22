package melons.innocent.core.driving.four;

/** What held a car back from what it was asked at a tick, if anything did. */
public enum Bound {

    /** Nothing: it did what it was asked. */
    NOTHING,
    /** Its front tyres could hold no more: it ran wide, or its braking lengthened. */
    FRONT,
    /** Its back tyres could hold no more. */
    REAR,
    /** Its inner wheels would have lifted: it pulled across no harder. */
    OVERTURNING,
    /** Its front wheels were on their lock. */
    LOCK,
    /** Nothing pressed it on the road, over a crest: it held nothing. */
    LIFTED
}
