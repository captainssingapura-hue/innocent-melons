package melons.innocent.core.moving;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Whoever goes about in a scene, as a thing of it: attached to whatever bears them and so carried by it, and in the way
 * of what moves, but no solid to anyone, since bodies are not yet in each other's way. A body is round, so each of
 * its boxes stays upright and unturned in the world however it faces.
 *
 * @param boxes what it fills, its feet at nothing
 * @param heavy how heavy it is, in kilograms
 */
public record Body(List<Bounds> boxes, double heavy) implements Umbrella {

    public Body {
        boxes = List.copyOf(boxes);
    }

    @Override
    public Bounds bounds() {
        return boxes.stream().reduce(Bounds::and).orElseThrow();
    }

    /** What it fills in the world, standing so there. */
    public List<Bounds> filled(final Frame stands) {
        return boxes.stream().map(box -> {
            final Spot middle = stands.outward(box.middle());
            final Spot half = box.most().minus(box.middle());
            return new Bounds(middle.minus(half), middle.plus(half));
        }).toList();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    @Override
    public List<String> parts(final Bounds where) {
        return List.of();
    }

    @Override
    public Fitted part(final String name) {
        throw new NoSuchElementException("a body has no parts, and so none called " + name);
    }
}
