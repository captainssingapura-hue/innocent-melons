package melons.innocent.powertrain.twelvespeed;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Point;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parts being fitted together, each made where it is: its form first, then where it is held by another, a point both
 * are given, called after the one that is held. The parts themselves are made once all is said.
 */
final class Fitted {

    /** What a part is given where it is held. */
    static final String ON = "on";

    private final String name;
    private final Map<String, Said> said = new LinkedHashMap<>();
    private final List<Held> held = new ArrayList<>();

    /** Parts, each called {@code name} and what it is. */
    Fitted(final String name) {
        this.name = name;
    }

    /** A part as it is said so far. */
    private record Said(Mesh form, Leaf<?> kind, Made made, List<Point> points) {
    }

    /** One held by another. */
    private record Held(String by, String part, String on, Joining how) {
    }

    /** The first, which holds the others. */
    void root(final String part, final Mesh form, final Leaf<?> kind, final Made made) {
        said.put(part, new Said(form, kind, made, new ArrayList<>()));
    }

    /** One more, held by {@code by} at {@code at}. */
    void add(final String part, final Mesh form, final Leaf<?> kind, final Made made, final String by, final Vec3 at,
             final Joining how) {
        if (said.containsKey(part)) {
            throw new IllegalArgumentException("two called " + part);
        }
        root(part, form, kind, made);
        said.get(by).points().add(new Point(part, at));
        said.get(part).points().add(new Point(ON, at));
        held.add(new Held(by, part, part, how));
    }

    /** A place on {@code part} that something else is to be joined at. */
    void point(final String part, final String called, final Vec3 at) {
        said.get(part).points().add(new Point(called, at));
    }

    /** All of it, called {@code title}. */
    Platform platform(final String title) {
        final Map<String, Part> made = new LinkedHashMap<>();
        said.forEach((part, as) -> made.put(part, new Part(name + " " + part, Group.DRIVELINE, false,
                List.copyOf(as.points()), as.form(), as.made()).as(as.kind())));
        return new Platform(title, made.values().iterator().next(), held.stream().map(h -> new Connection(
                name + " " + h.part() + " on " + h.by(), made.get(h.by()), h.on(), made.get(h.part()), ON, h.how()))
                .toList());
    }
}
