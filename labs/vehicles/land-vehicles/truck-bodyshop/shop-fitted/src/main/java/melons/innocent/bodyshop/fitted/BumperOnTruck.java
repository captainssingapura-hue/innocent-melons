package melons.innocent.bodyshop.fitted;

import melons.innocent.bodyshop.model.BumperMade;
import melons.innocent.bodyshop.spec.Bumper;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.FrontBar;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.BumperBar;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * A bumper on a truck: its brackets and its stays bolted to the front of the crossmember across the frame's very front.
 *
 * @param frame  the truck's frame
 * @param bumper the bumper
 */
public record BumperOnTruck(TruckFrame frame, Bumper bumper) {

    /** The day cab's on {@code frame}. */
    public BumperOnTruck(final TruckFrame frame) {
        this(frame, new Bumper());
    }

    /** {@code truck}, that frame with whatever is on it already, with this on it too, put together. */
    public Assembled on(final Platform truck) {
        return new TruckLadder(frame).stood(joined(truck));
    }

    /** {@code truck} as its parts, and this on it. */
    public Platform joined(final Platform truck) {
        final Part bar = new InFrame(truck).named(BumperBar.NAME);
        final Platform made = new BumperMade(bumper).platform();
        final InFrame its = new InFrame(made);
        final List<Connection> all = new ArrayList<>(truck.connections());
        all.add(new Connection("bumper bracket on the " + BumperBar.NAME, bar, FrontBar.BUMPER + ", right",
                its.named(BumperMade.BRACKET), BumperMade.FRAME, Joining.BOLTED));
        all.add(new Connection("bumper stay on the " + BumperBar.NAME, bar, FrontBar.STAY + ", right",
                its.named(BumperMade.STAY), BumperMade.FRAME, Joining.BOLTED));
        all.addAll(made.connections());
        return new Platform(truck.name() + ", its bumper on it", truck.root(), all);
    }
}
