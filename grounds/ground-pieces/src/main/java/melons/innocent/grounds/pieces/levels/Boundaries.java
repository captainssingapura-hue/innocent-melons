package melons.innocent.grounds.pieces.levels;

import java.util.List;
import java.util.Locale;

/** Every shape a boundary may have, in the order they are offered; the first is the usual. */
public record Boundaries() {

    /** All of them. */
    public List<Boundary> all() {
        return List.of(new Round(), new Square(), new Ahead());
    }

    /** The one called {@code name}. */
    public Boundary named(final String name) {
        return all().stream().filter(one -> one.name().equals(name.trim().toLowerCase(Locale.ROOT))).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no boundary is called " + name + ", but only " + all()
                        .stream().map(Boundary::name).toList()));
    }
}
