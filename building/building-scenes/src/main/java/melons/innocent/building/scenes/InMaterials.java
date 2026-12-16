package melons.innocent.building.scenes;

import com.example.fxsuite.avatar.build.Solid;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.existence.Elements;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.building.bench.LabLooks;
import melons.innocent.building.walk.Meshed;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.doors.swing.DoorInScene;
import melons.innocent.doors.swing.Moves;
import melons.innocent.forms.Facets;
import melons.innocent.testkit.umbrella.Worn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * What a building is drawn as: all its solids but its doors' boards, a mesh to each coat, in the lab's surface for
 * that, its windows in the lab's glass; and each door that hangs in it, its frame with the door and its leaf with the
 * leaf.
 *
 * @param name      what the building is called in the scene
 * @param structure what was built
 * @param umbrella  it as an umbrella object
 * @param doors     what was hung in its doorways
 */
record InMaterials(String name, Structure structure, Umbrella umbrella,
                   Function<Solid, Optional<Umbrella.Fitted>> doors) {

    Map<Path, List<Worn>> worn() {
        final Map<Path, List<Worn>> worn = new HashMap<>();
        final LabLooks looks = new LabLooks();
        final List<Worn> all = new ArrayList<>();
        new Facets(structure.parts().stream().filter(part -> !hung(part))
                .map(Structure.Part::solid).toList(), 0).sheets().forEach((coat, sheet) ->
                all.add(new Worn(looks.surface(coat), new Vec3(1, 1, 1), new Meshed(sheet).mesh())));
        worn.put(new Path(name), all);
        doors(new Path(name), umbrella, worn);
        return worn;
    }

    /** Whether it is only the board a doorway is filled with, a door being hung there or the doorway left open. */
    private boolean hung(final Structure.Part part) {
        return part.element() instanceof Elements.Door
                && doors.apply(part.solid()).filter(is -> !(is.umbrella() instanceof DoorInScene)).isEmpty();
    }

    private void doors(final Path path, final Umbrella whole, final Map<Path, List<Worn>> worn) {
        if (whole instanceof DoorInScene hung) {
            final Shades shades = new Shades();
            hung.door().parts().forEach(part -> worn.computeIfAbsent(part.moves() == Moves.LEAF ? path.down("leaf")
                    : path, any -> new ArrayList<>()).add(new Worn(shades.of(part.of()), part.tint(), part.mesh())));
            return;
        }
        whole.parts(whole.bounds()).forEach(name -> doors(path.down(name), whole.part(name).umbrella(), worn));
    }
}
