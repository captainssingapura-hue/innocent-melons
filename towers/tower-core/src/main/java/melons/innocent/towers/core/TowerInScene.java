package melons.innocent.towers.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A tower as an umbrella object of the scene: each piece of what holds it up a part and a solid, and each of its
 * panels a part by the name of where it is. Made from what the tower and its panels have already answered; it asks
 * nothing.
 */
public record TowerInScene(List<Bounds> frame, Map<String, Umbrella> attached) {

    /** What a piece of its frame is called, before its number. */
    private static final String FRAME = "frame ";

    public TowerInScene {
        frame = List.copyOf(frame);
        attached = Map.copyOf(attached);
    }

    public Umbrella umbrella() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        for (int piece = 0; piece < frame.size(); piece++) {
            parts.put(FRAME + piece, new Umbrella.Fitted(new Frame(), new Plain(frame.get(piece))));
        }
        attached.forEach((name, part) -> parts.put(name, new Umbrella.Fitted(new Frame(), part)));
        return new Made(parts);
    }
}
