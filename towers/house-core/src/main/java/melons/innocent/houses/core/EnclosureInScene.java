package melons.innocent.houses.core;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Faced;
import melons.innocent.towers.core.Seat;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * A part of what closes a house in as a thing of the scene, a part of its house: each piece of what it is made of a
 * solid by its own shape, where it is seated, and how all of it is laid out to be drawn. It only stands.
 */
public final class EnclosureInScene implements Umbrella, Faced {

    private static final String PIECE = "piece ";

    private final Fabric seated;
    private final Umbrella made;

    /** Made of {@code own}, said in its own frame, and seated by {@code seat}. */
    public EnclosureInScene(final Fabric own, final Seat seat) {
        seated = own.seated(seat);
        final Map<String, Fitted> parts = new TreeMap<>();
        final List<Umbrella> solids = seated.solids();
        for (int piece = 0; piece < solids.size(); piece++) {
            parts.put(PIECE + piece, new Fitted(new Frame(), solids.get(piece)));
        }
        made = new Made(parts);
    }

    @Override
    public List<Panel> faces() {
        return seated.faces().panels();
    }

    @Override
    public List<Sheet> sheets() {
        return seated.faces().sheets();
    }

    @Override
    public Bounds bounds() {
        return made.bounds();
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
        return made.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return made.part(name);
    }
}
