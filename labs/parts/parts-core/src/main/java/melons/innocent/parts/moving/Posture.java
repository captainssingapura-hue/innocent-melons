package melons.innocent.parts.moving;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Mirrored;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * Where a thing's parts have got to, as a vehicle's have with its wheels up or down: each by what it is called, its
 * side said ("right front hub"). A part not in it is where it stands.
 *
 * @param parts the parts that have moved
 */
public record Posture(Map<String, Placed> parts) {

    private static final String RIGHT = "right ";
    private static final String LEFT = "left ";

    /**
     * Where one part has got to.
     *
     * @param form  its form where it is not the one it was made with, as a damper drawn out: where the thing stands
     * @param moved how it has moved from where it stands, or that form has
     */
    public record Placed(Optional<Mesh> form, Moved moved) {

        /** One as it was made. */
        public Placed(final Moved moved) {
            this(Optional.empty(), moved);
        }

        /** One made afresh, where it is. */
        public Placed(final Mesh form) {
            this(Optional.of(form), new Moved());
        }

        Placed then(final Moved next) {
            return new Placed(form, moved.then(next));
        }

        private Placed mirrored() {
            return new Placed(form.map(f -> new Mirrored(f).mesh()), moved.mirrored());
        }
    }

    public Posture {
        parts = Collections.unmodifiableMap(new LinkedHashMap<>(parts));
    }

    /** With {@code other}'s parts too, its own where both have one. */
    public Posture with(final Posture other) {
        final Map<String, Placed> all = new LinkedHashMap<>(parts);
        all.putAll(other.parts);
        return new Posture(all);
    }

    /** Said of the right side, the same of the left. */
    public Posture mirrored() {
        final Map<String, Placed> all = new LinkedHashMap<>();
        parts.forEach((name, placed) -> {
            if (!name.startsWith(RIGHT)) {
                throw new IllegalArgumentException(name.toUpperCase(Locale.ROOT) + " is not on the right");
            }
            all.put(LEFT + name.substring(RIGHT.length()), placed.mirrored());
        });
        return new Posture(all);
    }

    /** Every part of {@code all} carried {@code by} what it is on, moved against that or not. */
    public Posture carried(final Collection<String> all, final Moved by) {
        final Map<String, Placed> on = new LinkedHashMap<>();
        all.forEach(name -> on.put(name, parts.getOrDefault(name, new Placed(new Moved())).then(by)));
        return new Posture(on);
    }

    /**
     * Those of its parts that are {@code spinning}, each gone round by the {@code turns} made and then moved as it is
     * here.
     */
    public Posture spun(final Collection<Spinning> spinning, final Turns turns) {
        final Map<String, Placed> all = new LinkedHashMap<>();
        spinning.forEach(s -> {
            final Placed placed = parts.getOrDefault(s.part(), new Placed(new Moved()));
            all.put(s.part(), new Placed(placed.form(), s.moved(turns).then(placed.moved())));
        });
        return new Posture(all);
    }

    /** The same of a thing that stands {@code up} higher. */
    public Posture raised(final double up) {
        final Vec3 on = new Vec3(0, up, 0);
        final UnaryOperator<Vec3> down = p -> p.minus(on);
        final Map<String, Placed> all = new LinkedHashMap<>();
        parts.forEach((name, placed) -> {
            final Moved high = placed.moved().then(new Moved(p -> p.plus(on)));
            all.put(name, new Placed(placed.form(), placed.form().isPresent() ? high : new Moved(down).then(high)));
        });
        return new Posture(all);
    }
}
