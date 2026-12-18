package melons.innocent.towers.core;

import com.example.fxsuite.existence.Elements;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Operated;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * The pane of a panel of a tower's wall as a thing of the scene, a part of its tower: the opening it fills, where it
 * is seated, the state it was set in beforehand, which is its design, and the state it is in. Its pieces are its
 * parts, each a solid; crushed, it is not there. The scene keeps its state only where that is other than the one it
 * was set in.
 */
public record PanelInScene(Cell cell, Seat seated, PanelState preset, PanelState state) implements Operated, Faced {

    /** What a piece of it is called, before its number. */
    private static final String PIECE = "piece ";

    /** How far anything of a panel stands out of its opening, at most, in centimetres. */
    private static final double OUT = 60;

    /** As it was set beforehand. */
    public PanelInScene(final Cell cell, final Seat seated, final PanelState preset) {
        this(cell, seated, preset, preset);
    }

    /** Its faces as it is now, in its tower's frame. */
    @Override
    public List<Panel> faces() {
        return new Glazed(cell).pieces(state, Half.GLASS).stream().map(piece -> new Panel(seated.out(piece.box()),
                piece.cover())).toList();
    }

    @Override
    public Node kind() {
        return new Elements.Window();
    }

    @Override
    public Bounds bounds() {
        return seated.out(new Made().box(0, cell.wide(), 0, cell.high(), 0, OUT));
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
    public Umbrella as(final State other) {
        return other instanceof PanelState next ? new PanelInScene(cell, seated, preset, next) : this;
    }

    /** What it is made of as it is now, as solids in its tower's frame: what its own solids are, seated. */
    public List<Bounds> solids() {
        return faces().stream().map(Panel::box).toList();
    }

    @Override
    public List<String> parts(final Bounds where) {
        final List<Panel> faces = faces();
        return IntStream.range(0, faces.size()).filter(at -> faces.get(at).box().overlaps(where))
                .mapToObj(at -> PIECE + at).toList();
    }

    @Override
    public Fitted part(final String name) {
        final List<Panel> faces = faces();
        final int at = name.startsWith(PIECE) ? Integer.parseInt(name.substring(PIECE.length())) : -1;
        if (at < 0 || at >= faces.size()) {
            throw new NoSuchElementException("this panel has no part called " + name);
        }
        return new Fitted(new Frame(), new Plain(faces.get(at).box()));
    }

    private Optional<State> otherwise(final PanelState next) {
        return next.equals(preset) ? Optional.empty() : Optional.of(next);
    }

    @Override
    public Optional<State> worked(final Action action) {
        return otherwise(action == Action.CRUSH ? new Nothing() : state);
    }

    @Override
    public Optional<State> ticked(final double seconds) {
        return otherwise(state);
    }

    @Override
    public Optional<State> held(final double seconds) {
        return otherwise(state);
    }
}
