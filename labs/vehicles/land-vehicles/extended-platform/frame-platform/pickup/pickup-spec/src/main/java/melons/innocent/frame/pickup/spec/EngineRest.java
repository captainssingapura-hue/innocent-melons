package melons.innocent.frame.pickup.spec;



/** What an engine's mounts stand on, one each side: a bracket out of each rail, or a crossmember under it. */
public sealed interface EngineRest permits EngineShelf, EngineFoot {

    /** Where the mounts' middles are along the frame, ahead of the front axle. */
    double along();

    /** How far out they are. */
    double out();
}
