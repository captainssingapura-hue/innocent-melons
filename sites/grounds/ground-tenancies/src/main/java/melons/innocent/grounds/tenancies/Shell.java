package melons.innocent.grounds.tenancies;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.SubWorlds;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The building a bench plays, as plain as there is: the very boxes it hands a tenancy as what that may not touch, in
 * bare concrete, and the room they bound as a space to be in. It knows nothing of what is let in it.
 *
 * @param kept the boxes of its structure, in its own frame, which is the frame of what is let in it
 */
record Shell(List<Bounds> kept) {

    Shell {
        kept = List.copyOf(kept);
    }

    /** As a thing of the scene: a space round all of it, each box of it a solid part. */
    Umbrella umbrella() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        for (int piece = 0; piece < kept.size(); piece++) {
            parts.put("kept " + (piece + 1), new Umbrella.Fitted(new Frame(), new Plain(kept.get(piece))));
        }
        return new Made(Optional.of(kept.stream().reduce(Bounds::and).orElseThrow()),
                Optional.of(new SubWorlds.GenericBuilding()), parts);
    }

    /** How it is drawn: each box of it in concrete. */
    Faces faces() {
        return new Faces(kept.stream().map(box -> new Panel(box, new Cover(new Materials.Concrete()))).toList());
    }

    /** How far its farthest corner is from the upright line through its frame's middle. */
    double reach() {
        return kept.stream().flatMap(box -> List.of(box.least(), box.most(), new Spot(box.least().across(), 0,
                box.most().along()), new Spot(box.most().across(), 0, box.least().along())).stream())
                .mapToDouble(at -> Math.hypot(at.across(), at.along())).max().orElseThrow();
    }

    /** How thick its slab under is, which is how far its frame stands over what it is set on. */
    double footing() {
        return -kept.stream().mapToDouble(box -> box.least().up()).min().orElseThrow();
    }
}
