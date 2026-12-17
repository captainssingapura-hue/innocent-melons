package melons.innocent.core.moving;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import com.example.fxsuite.taxonomy.Leaf;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * An umbrella object some of whose parts can move in it, as it is in a pose: only how it is made, and in what way each
 * such part is free. It knows of no speed, no time and nobody who moves it. Its bounds take in everywhere its parts can
 * come to, so they are the same in every pose. A part may itself have parts that move in it, as a
 * car has doors.
 */
public final class Jointed implements Umbrella {

    private final SortedMap<String, Fitted> made;
    private final SortedMap<String, Freedom> freedoms;
    /** The box round each part where none has moved, and the same for all that are this object in another pose. */
    private final SortedMap<String, Bounds> round;
    private final Bounds bounds;
    private final Pose pose;

    /** Made of {@code made}, those of {@code freedoms} free to move so, none of them moved. */
    public Jointed(final Map<String, Fitted> made, final Map<String, Freedom> freedoms) {
        this.made = Collections.unmodifiableSortedMap(new TreeMap<>(made));
        this.freedoms = Collections.unmodifiableSortedMap(new TreeMap<>(freedoms));
        if (!this.made.keySet().containsAll(this.freedoms.keySet())) {
            throw new IllegalArgumentException("only a part can move: " + freedoms.keySet());
        }
        final SortedMap<String, Bounds> all = new TreeMap<>();
        this.made.forEach((name, part) -> all.put(name, part.round()));
        this.round = Collections.unmodifiableSortedMap(all);
        this.bounds = this.made.entrySet().stream().map(part -> Optional.ofNullable(this.freedoms.get(part.getKey()))
                .map(free -> free.swept(part.getValue().round())).orElse(part.getValue().round()))
                .reduce(Bounds::and).orElseThrow(() -> new IllegalArgumentException("made of nothing"));
        this.pose = new Pose(Map.of());
    }

    private Jointed(final Jointed design, final Pose pose) {
        this.made = design.made;
        this.freedoms = design.freedoms;
        this.round = design.round;
        this.bounds = design.bounds;
        this.pose = pose;
    }

    /** The parts that can move, and how. */
    public SortedMap<String, Freedom> freedoms() {
        return freedoms;
    }

    @Override
    public Bounds bounds() {
        return bounds;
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
    public Umbrella as(final State state) {
        return new Jointed(this, ((Posing) state).pose());
    }

    @Override
    public List<String> parts(final Bounds where) {
        return made.keySet().stream().filter(name -> round(name).overlaps(where)).toList();
    }

    /** The box round a part where it is: what moves within the part itself does not change that. */
    private Bounds round(final String name) {
        return freedoms.containsKey(name) && pose.of(name) != 0 ? part(name).round() : round.get(name);
    }

    @Override
    public Fitted part(final String name) {
        final Fitted part = made.get(name);
        if (part == null) {
            throw new java.util.NoSuchElementException("it has no part called " + name);
        }
        final Umbrella within = part.umbrella() instanceof Jointed jointed ? jointed.as(pose.under(name))
                : part.umbrella();
        final Freedom free = freedoms.get(name);
        if (free == null) {
            return new Fitted(part.stands(), within);
        }
        final Frame moved = free.moved(Math.clamp(pose.of(name), free.least(), free.most()));
        return new Fitted(moved.with(part.stands()), within);
    }
}
