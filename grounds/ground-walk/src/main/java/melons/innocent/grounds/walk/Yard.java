package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The ground a place stands on, as a thing of the scene like any other: a slab so far each way and so deep, its top
 * where height is nothing, with a pit cut in it for whatever is set into it. Nothing takes it for granted: it is what
 * is walked on because it is there, and where there is a pit one goes down into the pit.
 */
public record Yard(double reach, double deep, List<Bounds> pits) {

    public Yard {
        pits = List.copyOf(pits);
    }

    /**
     * Its pieces: the slab, cut along every side of every pit, each piece whole or as deep as the pit over it leaves.
     */
    public List<Bounds> pieces() {
        final TreeSet<Double> across = new TreeSet<>(List.of(-reach, reach));
        final TreeSet<Double> along = new TreeSet<>(List.of(-reach, reach));
        for (final Bounds pit : pits) {
            across.addAll(List.of(pit.least().across(), pit.most().across()));
            along.addAll(List.of(pit.least().along(), pit.most().along()));
        }
        final List<Double> xs = List.copyOf(across);
        final List<Double> zs = List.copyOf(along);
        final List<Bounds> pieces = new ArrayList<>();
        for (int x = 0; x + 1 < xs.size(); x++) {
            for (int z = 0; z + 1 < zs.size(); z++) {
                final double midX = (xs.get(x) + xs.get(x + 1)) / 2;
                final double midZ = (zs.get(z) + zs.get(z + 1)) / 2;
                final double top = pits.stream().filter(pit -> pit.least().across() < midX && midX < pit.most().across()
                        && pit.least().along() < midZ && midZ < pit.most().along()).mapToDouble(pit -> pit.least().up())
                        .min().orElse(0);
                if (top > -deep) {
                    pieces.add(new Bounds(new Spot(xs.get(x), -deep, zs.get(z)), new Spot(xs.get(x + 1), top,
                            zs.get(z + 1))));
                }
            }
        }
        return pieces;
    }

    /** It as an umbrella object, each piece a solid. */
    public Umbrella umbrella() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        final List<Bounds> pieces = pieces();
        for (int piece = 0; piece < pieces.size(); piece++) {
            parts.put("piece " + (piece + 1), new Umbrella.Fitted(new Frame(), new Plain(pieces.get(piece))));
        }
        return new Made(parts);
    }
}
