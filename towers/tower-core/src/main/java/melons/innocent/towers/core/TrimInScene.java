package melons.innocent.towers.core;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A trim of a tower, or the wall of a panel, as a thing of the scene, a part of its tower: its pieces, each a solid,
 * where it is seated, in the room that is its own whether or not there is anything of it.
 */
public record TrimInScene(List<Panel> faces, Bounds bounds) implements Umbrella, Faced {

    private static final String PIECE = "piece ";

    public TrimInScene {
        faces = List.copyOf(faces);
    }

    /** One of some piece at least, in no more room than its pieces take. */
    public TrimInScene(final List<Panel> faces) {
        this(faces, faces.stream().map(Panel::box).reduce(Bounds::and).orElseThrow());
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
        return IntStream.range(0, faces.size()).filter(at -> faces.get(at).box().overlaps(where))
                .mapToObj(at -> PIECE + at).toList();
    }

    @Override
    public Fitted part(final String name) {
        final int at = name.startsWith(PIECE) ? Integer.parseInt(name.substring(PIECE.length())) : -1;
        if (at < 0 || at >= faces.size()) {
            throw new NoSuchElementException("this trim has no part called " + name);
        }
        return new Fitted(new Frame(), new Plain(faces.get(at).box()));
    }
}
