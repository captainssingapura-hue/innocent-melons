package melons.innocent.ropeways.station;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;

/**
 * A station's own shape as its solids: its upright boxes, and the wedges of its platform that come in to the bay's
 * round end, each as the faces that close it, so that what is met there is the curve itself and no step.
 *
 * @param boxes  its pieces that are upright boxes
 * @param wedges its pieces that are not, each as its faces, a face its corners round it
 */
public record HallSolid(List<Bounds> boxes, List<List<List<Spot>>> wedges) implements Massed {

    public HallSolid {
        boxes = List.copyOf(boxes);
        wedges = List.copyOf(wedges);
    }

    @Override
    public List<Umbrella> solids() {
        final List<Umbrella> all = new ArrayList<>();
        boxes.forEach(box -> all.add(new Plain(box)));
        wedges.forEach(faces -> {
            final Faceted wedge = new Faceted(faces);
            all.add(new Plain(wedge.bounds(), wedge));
        });
        return all;
    }

    /** The box round each of its solids. */
    public Boxes round() {
        return new Boxes(solids().stream().map(Umbrella::bounds).toList());
    }
}
