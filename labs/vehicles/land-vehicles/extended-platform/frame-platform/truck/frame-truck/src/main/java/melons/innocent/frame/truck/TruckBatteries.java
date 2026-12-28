package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.stores.Battery;
import melons.innocent.extended.stores.BatteryBox;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.truck.model.DippedBar;
import melons.innocent.frame.truck.model.HungTray;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A truck's four batteries in their box: between the rails behind the cab, or, where a body lies on those, on a tray
 * beside the left one. Sellers list a box for four 27.25 in wide and 10 high, and batteries of 13 in by 6.75 by 9.5.
 *
 * @param frame the frame they are on
 */
public record TruckBatteries(TruckFrame frame) {

    /** What their box is called. */
    public static final String BOX = "battery box";
    private static final int COUNT = 4;
    /** How far it is off what it stands on, and off the heads of its tray's bolts. */
    private static final double OFF = 0.05;
    private static final double HEADS = 1.5;

    /** The box, and they in it; none where there is no room for it. */
    public Optional<BatteryBox> box() {
        final Optional<HungTray> tray = tray();
        if (tray.isPresent()) {
            final double wide = box(new Vec3(0, 0, 0)).outside().x();
            return Optional.of(box(new Vec3(-tray.get().face() - HEADS - wide / 2, tray.get().is().up() + OFF,
                    tray.get().is().along())));
        }
        final List<Crossmember> by = bearers();
        return by.isEmpty() ? Optional.empty() : Optional.of(box(new Vec3(0, frame.middle() + by.getFirst().high() / 2
                + OFF, (by.getFirst().along() + by.getLast().along()) / 2)));
    }

    private BatteryBox box(final Vec3 foot) {
        return new BatteryBox(BOX, foot, COUNT, new Battery.Size(), 0.25, 0.15);
    }

    /** How all of it is joined to what is made so far. */
    List<Connection> joined(final InFrame in) {
        final List<Connection> joined = new ArrayList<>();
        box().ifPresent(box -> {
            final Map<String, Vec3> held = new LinkedHashMap<>();
            bearers().forEach(b -> held.put(b.name(), new Vec3(0, frame.middle() + b.high() / 2, b.along())));
            tray().ifPresent(t -> held.put(t.is().name(), in.named(t.is().name()).point(HungTray.TANK).at()));
            final Part part = box.part(held);
            bearers().forEach(b -> joined.add(on(in.named(b.name()), DippedBar.REST, part, b.name(),
                    Joining.BOLTED)));
            tray().ifPresent(t -> joined.add(on(in.named(t.is().name()), HungTray.TANK, part, t.is().name(),
                    Joining.BOLTED)));
            for (final Battery battery : box.batteries()) {
                final Part made = battery.part();
                joined.add(on(part, battery.name(), made, Battery.FOOT, Joining.SEATED));
                joined.add(on(made, Battery.PLATES, battery.inside(), Battery.FOOT, Joining.SEATED));
            }
            joined.add(on(part, BatteryBox.LID, box.lidPart(), BatteryBox.LID, Joining.SEATED));
        });
        return joined;
    }

    private Connection on(final Part carrier, final String at, final Part carried, final String to,
                          final Joining how) {
        return new Connection(carried.name() + " on the " + carrier.name(), carrier, at, carried, to, how);
    }

    private Optional<HungTray> tray() {
        return frame.hung().beside().map(by -> new HungTray(frame, by));
    }

    private List<Crossmember> bearers() {
        return frame.dipped().stream().filter(b -> frame.hung().bearers().contains(b.along())).toList();
    }
}
