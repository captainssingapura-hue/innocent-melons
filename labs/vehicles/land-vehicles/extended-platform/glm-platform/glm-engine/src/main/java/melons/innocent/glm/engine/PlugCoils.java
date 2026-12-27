package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pushrod engine's bank's ignition coils, moulded in plastic: a box for each cylinder on the rocker cover's top, and
 * from it a lead down past the cover's outer side to the boot on its plug, out through the head's side
 * ({@link PlugWell}). Where the coils sit is an estimate. Its point: the middle of the cover's top, where they are.
 *
 * @param head how the head is laid out
 * @param bank which bank, from nought
 */
record PlugCoils(PushrodHead head, int bank) {
    /** How wide a coil is, how high and how long; how far it stands off the cover; how far round a lead and a boot. */
    private static final double WIDE = 4;
    private static final double HIGH = 2.4;
    private static final double LONG = 5;
    private static final double OFF = 0.3;
    private static final double LEAD = 0.4;
    private static final double BOOT = 0.7;
    /** How far up its well from its plug's tip a boot begins, over the chamber's cast roof. */
    private static final double LOW = 2.5;

    /** Them. */
    Part part() {
        final Shapes shapes = new Shapes(12);
        final List<Mesh> made = new ArrayList<>();
        final double left = RockerCover.OUTER + 0.4;
        final double foot = RockerCover.TOP + OFF;
        for (int k = 0; k < head.figures().perBank(); k++) {
            final PlugWell well = new PlugWell(head, bank, k);
            final double z = well.mouth().z();
            made.add(new Plate(List.of(new Spot(left, foot), new Spot(left + WIDE, foot),
                    new Spot(left + WIDE, foot + HIGH), new Spot(left, foot + HIGH)), List.of(),
                    head.at(bank, k, new Vec3(0, 0, z)), head.way(bank, new Vec3(1, 0, 0)),
                    head.way(bank, new Vec3(0, 1, 0)), LONG).mesh());
            final Vec3 plug = head.at(bank, k, well.tip()).plus(well.out().times(LOW));
            final Vec3 boot = head.at(bank, k, well.mouth()).plus(well.out().times(1.6));
            made.add(shapes.drum(plug, boot, BOOT));
            made.add(shapes.pipe(List.of(boot, boot.plus(well.out().times(1)),
                    head.at(bank, k, new Vec3(-head.side(false) - 2.2, 9.5, z)),
                    head.at(bank, k, new Vec3(left - 1.6, foot + HIGH / 2, z)),
                    head.at(bank, k, new Vec3(left + 0.2, foot + HIGH / 2, z))), LEAD));
        }
        return new Part(head.figures().name() + " ignition coils, bank " + (bank + 1), Group.COVERS, false,
                List.of(new Point("cover", new RockerCover(head, bank).top())), shapes.joined(made),
                new Made(Material.PLASTIC, true)).as(new EngineParts.CoilPack());
    }
}
