package melons.innocent.frame.pickup.spec;



/**
 * Where an engine's mounts stand on a crossmember, bolted down to its top. In centimetres, on the right.
 *
 * @param crossmember which crossmember's
 * @param along       where a mount's middle is along the frame, ahead of the front axle
 * @param out         how far out it is
 */
public record EngineFoot(String crossmember, double along, double out) implements EngineRest {
}
