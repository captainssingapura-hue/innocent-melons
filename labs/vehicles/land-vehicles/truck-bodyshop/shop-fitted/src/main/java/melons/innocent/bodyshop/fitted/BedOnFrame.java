package melons.innocent.bodyshop.fitted;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.BedParts;
import melons.innocent.bodyshop.model.BedMade;
import melons.innocent.bodyshop.spec.BedHolds;
import melons.innocent.bodyshop.spec.BedPlace;
import melons.innocent.bodyshop.spec.CargoBed;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.model.BodyHolder;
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
 * An open cargo bed on a rigid truck's frame: its sills on the rails, bolted down through rubber to the frame's two
 * brackets close behind the cab, and welded to its plates from there back.
 *
 * @param frame the truck's frame
 * @param bed   the bed
 */
public record BedOnFrame(TruckFrame frame, CargoBed bed) {

    /** How far round the rubbers are. */
    private static final double RUBBER = 3.6;

    /** The bed for {@code frame}, without its panels. */
    public BedOnFrame(final TruckFrame frame) {
        this(frame, new CargoBed(frame));
    }

    /** The same with panels round it. */
    public BedOnFrame panelled() {
        return new BedOnFrame(frame, bed.panelled());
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
        final Platform made = new BedMade(bed).platform();
        final List<Connection> all = new ArrayList<>(truck.connections());
        for (int k = 0; k < bed.holds().feet().size(); k++) {
            all.addAll(foot(under, made, k));
        }
        for (final BedHolds.Hold weld : bed.holds().welds()) {
            all.add(new Connection("bed sill on the " + weld.name(), under.named(weld.name()), BodyHolder.BODY,
                    new InFrame(made).named("bed sill"), weld.name(), Joining.WELDED));
        }
        all.addAll(made.connections());
        return new Platform(truck.name() + ", an open cargo bed on it", truck.root(), all);
    }

    /** The mount under its foot numbered {@code k}. */
    RubberMount mount(final int k) {
        final BedHolds.Hold on = bed.holds().feet().get(k);
        final BedHolds.Foot foot = bed.holds().foot();
        final Place from = new BedPlace(frame).front();
        return new RubberMount("bed mount " + (k + 1), new Vec3(bed.size().sills() + foot.bolt(), from.up() + on.up(),
                from.along() + on.along()), frame.thick().of(new FrameParts.BodyBracket()), from.up() + foot.low(),
                bed.thick().of(new BedParts.BedFoot()), RUBBER, foot.round(), true);
    }

    private List<Connection> foot(final InFrame under, final Platform made, final int k) {
        final RubberMount mount = mount(k);
        final Part rubber = mount.round();
        final Part foot = new InFrame(made).named(bed.holds().foot(k));
        final String at = bed.holds().feet().get(k).name();
        return List.of(new Connection(rubber.name(), under.named(at), BodyHolder.BODY, rubber, RubberMount.LEDGE,
                Joining.SEATED), new Connection(foot.name() + " on its rubber", rubber, RubberMount.TOP, foot, at,
                Joining.SEATED), new Connection(foot.name() + "'s bolt", foot, at, mount.through(), RubberMount.TOP,
                Joining.BOLTED));
    }
}
