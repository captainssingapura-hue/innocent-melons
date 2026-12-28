package melons.innocent.bodyshop.fitted;

import melons.innocent.bodyshop.model.CabMade;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.CellHold;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.CabHolder;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * A cab, as far as it is made, on a truck's frame: on its rubber mounts ahead and its air springs behind, at the height
 * it rides at. Its safety cell, its front wall and what covers it so far.
 *
 * @param frame   the truck's frame
 * @param cell    the cab's safety cell
 * @param stance  how it stands
 * @param covered whether what covers it is on
 */
public record CabOnFrame(TruckFrame frame, SafetyCell cell, CabStance stance, boolean covered) {

    /** The cab that {@code frame} is made for. */
    public CabOnFrame(final TruckFrame frame) {
        this(frame, new SafetyCell(frame.carries()), new CabStance(frame.carries()), false);
    }

    /** The same with its skins, its doors and its glass on. */
    public CabOnFrame skinned() {
        return new CabOnFrame(frame, cell, stance, true);
    }

    /** The bare frame with it on. */
    public Assembled assembled() {
        return on(new TruckLadder(frame).platform());
    }

    /** {@code truck}, that frame with whatever is on it already, with this on it too, put together. */
    public Assembled on(final Platform truck) {
        return new TruckLadder(frame).stood(joined(truck));
    }

    /** {@code truck} as its parts, and this on it. */
    public Platform joined(final Platform truck) {
        final InFrame under = new InFrame(truck);
        final Platform cab = new CabMade(cell, covered).platform(stance.in(new Bonnet().hang().rest()));
        final List<Connection> all = new ArrayList<>(truck.connections());
        all.addAll(front(under, cab));
        all.addAll(rear(under, cab));
        all.addAll(cab.connections());
        return new Platform(truck.name() + ", its cab on it", truck.root(), all);
    }

    private List<Connection> front(final InFrame under, final Platform cab) {
        final FrontMount made = new FrontMount(frame, stance);
        final Part rubber = made.mount().round();
        final Part foot = made.foot();
        final CellHold hold = cell.held().getFirst();
        return List.of(
                new Connection(rubber.name(), under.named(frame.cab().front().name()), CabHolder.CAB, rubber,
                        RubberMount.LEDGE, Joining.SEATED),
                new Connection(foot.name() + " on its rubber", rubber, RubberMount.TOP, foot, RubberMount.TOP,
                        Joining.SEATED),
                new Connection(foot.name() + "'s bolt", foot, RubberMount.TOP, made.mount().through(),
                        RubberMount.TOP,
                        Joining.BOLTED),
                new Connection(hold.bar() + " on the " + foot.name(), foot, FrontMount.CAB,
                        new InFrame(cab).named(hold.bar()), hold.name(), Joining.BOLTED));
    }

    private List<Connection> rear(final InFrame under, final Platform cab) {
        final RearMount made = new RearMount(frame, stance, cell);
        final Part bracket = under.named(frame.cab().rear().ledge().name());
        final Part piston = made.piston();
        final Part bellows = made.bellows();
        final Part damper = made.damper();
        final Part seat = made.seat();
        final CellHold hold = cell.held().getLast();
        return List.of(
                new Connection(piston.name(), bracket, CabHolder.SPRING, piston, RearMount.FOOT, Joining.BOLTED),
                new Connection(bellows.name(), piston, RearMount.BELLOWS, bellows, RearMount.FOOT, Joining.BOLTED),
                new Connection(seat.name() + " on its spring", bellows, RearMount.TOP, seat, RearMount.SPRING,
                        Joining.BOLTED),
                new Connection(damper.name() + ", foot", bracket, CabHolder.DAMPER, damper, "foot", Joining.BUSHED),
                new Connection(damper.name() + ", top", seat, RearMount.DAMPER, damper, "top", Joining.BUSHED),
                new Connection(hold.bar() + " on the " + seat.name(), seat, RearMount.CAB,
                        new InFrame(cab).named(hold.bar()), hold.name() + ", right", Joining.BOLTED));
    }
}
