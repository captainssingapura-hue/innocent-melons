package melons.innocent.extended.corner;

import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;

import java.util.List;

/**
 * A wheel's end joined together, from its carrier out: the hub turning in the carrier, the brake's shield and caliper
 * bolted to the carrier and its disc to the hub, the wheel bolted to the hub and the tyre seated on it.
 *
 * @param corner what is made on the carrier
 * @param wheel  the wheel and its tyre
 * @param called what goes before each one's name
 */
public record WheelJoined(Corner corner, Wheel wheel, String called) {

    /** How each is joined to the next, from {@code carrier}. */
    public List<Connection> to(final Part carrier) {
        final Part hub = corner.hub();
        final Part rim = wheel.wheel();
        return List.of(new Connection(called + "hub bearing", carrier, "hub", hub, "carrier", Joining.HINGE),
                new Connection(called + "brake shield", carrier, "hub", corner.shield(), "carrier", Joining.BOLTED),
                new Connection(called + "brake disc", hub, "disc", corner.disc(), "hub", Joining.BOLTED),
                new Connection(called + "brake caliper", carrier, "caliper", corner.caliper(), "carrier",
                        Joining.BOLTED),
                new Connection(called + "wheel", hub, "wheel", rim, "hub", Joining.BOLTED),
                new Connection(called + "tyre", rim, "tyre", wheel.tyre(), "rim", Joining.SEATED));
    }
}
