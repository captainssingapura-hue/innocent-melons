package melons.innocent.bodyshop.fitted;

import melons.innocent.bodyshop.model.BonnetMade;
import melons.innocent.bodyshop.model.CabMade;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.FrontBar;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.BumperBar;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * A bonnet on a truck that has its cab on: hung in front on the bumper's crossmember, and behind on what it lies on, if
 * it is shut, on the front of the cab.
 *
 * @param frame  the truck's frame
 * @param bonnet the bonnet, tipped as far as it is
 */
public record BonnetOnTruck(TruckFrame frame, Bonnet bonnet) {

    /** The day cab's on {@code frame}, shut. */
    public BonnetOnTruck(final TruckFrame frame) {
        this(frame, new Bonnet());
    }

    /** {@code truck}, that frame with the cab on it and whatever else, with this on it too, put together. */
    public Assembled on(final Platform truck) {
        return new TruckLadder(frame).stood(joined(truck));
    }

    /** {@code truck} as its parts, and this on it. */
    public Platform joined(final Platform truck) {
        final InFrame under = new InFrame(truck);
        final Platform made = new BonnetMade(bonnet).platform();
        final InFrame its = new InFrame(made);
        final List<Connection> all = new ArrayList<>(truck.connections());
        all.add(new Connection("bonnet hinge bracket on the " + BumperBar.NAME, under.named(BumperBar.NAME),
                FrontBar.BONNET + ", right", its.named(BonnetMade.BRACKET), BonnetMade.FRAME, Joining.BOLTED));
        all.add(new Connection("bonnet rest on the cab", under.named(CabMade.COWL), CabMade.REST + ", right",
                its.named(BonnetMade.REST), BonnetMade.CAB, Joining.BOLTED));
        all.addAll(made.connections());
        return new Platform(truck.name() + ", its bonnet on it", truck.root(), all);
    }
}
