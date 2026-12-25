package melons.innocent.ropeways.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Group;
import melons.innocent.ropeways.carriers.Carrier;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A carrier as meshes for the card: its parts put together as its platform says, and all the parts of one group
 * merged into one mesh, in the carrier's own frame. So a carrier is as many draws as it has groups, three or four,
 * whatever its number of parts, and every carrier of a ropeway a copy of them.
 *
 * @param carrier the carrier
 */
record CarrierFormed(Carrier carrier) {

    /** One group of it: its mesh, what it is drawn in, and whether that takes the ropeway's own colour. */
    record Grouped(Group group, com.example.fxsuite.vulkan.form.Mesh mesh, Material of, boolean painted) {
    }

    /** Its groups, each one mesh. */
    List<Grouped> groups() {
        final Assembled built = new Assembly(carrier.platform()).assembled();
        final Map<Group, List<Merged.Placed>> by = new EnumMap<>(Group.class);
        built.placed().forEach((part, at) -> by.computeIfAbsent(part.part().group(), group -> new ArrayList<>()).add(
                new Merged.Placed(part.shape().form(), new Mat4(at))));
        final List<Grouped> all = new ArrayList<>();
        by.forEach((group, parts) -> all.add(new Grouped(group, new Merged(parts).mesh(), of(group),
                group == Group.BODYWORK)));
        return all;
    }

    /** What a group is drawn in: the lab's leaf nearest what its parts are made of. */
    private Material of(final Group group) {
        return switch (group) {
            case BODYWORK -> new Materials.GlossPaint();
            case GLASS -> new Materials.Glass();
            case TRIM -> new Materials.Rubber();
            default -> new Materials.Gunmetal();
        };
    }

    /** White: what a group that takes no colour is told. */
    Vec3 plain() {
        return new Vec3(1, 1, 1);
    }
}
