package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Apart;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is put together of a truck's body as its forms where they stand, to be looked at: those on the right and in the
 * middle, by their names.
 *
 * @param forms the forms
 */
record Stood(Map<String, Mesh> forms) {

    private static final double FINE = 0.2;

    Stood(final Assembled made) {
        this(new LinkedHashMap<>());
        made.placed().forEach((part, at) -> {
            if (part.side() != Side.LEFT) {
                forms.put(part.part().name(), standing(part, at));
            }
        });
    }

    private Mesh standing(final PartAt part, final Vec3 at) {
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners(),
                form.ons());
    }

    /** Those {@code made} as pieces, where they stand. */
    Stood(final Pieced made) {
        this(new LinkedHashMap<>());
        made.pieces().forEach(p -> forms.put(p.name(), p.form()));
    }

    /** That each is closed and faces out. */
    void closed() {
        forms.forEach((name, form) -> {
            new Closed(form).checked();
            assertTrue(new Weighing().volume(form) > 0, name + " facing out");
        });
    }

    /** Which two share more than {@code least} cubic centimetres. */
    List<String> met(final double least) {
        final List<String> names = List.copyOf(forms.keySet());
        return names.parallelStream().flatMap(a -> names.subList(names.indexOf(a) + 1, names.size()).stream().map(b -> {
            final double volume = new Shared(forms.get(a), forms.get(b), FINE).volume();
            return volume < least ? "" : String.format(Locale.ROOT, "%s in %s: %.2f", a, b, volume);
        })).filter(s -> !s.isEmpty()).toList();
    }

    /** Which joints of {@code platform}, of parts that stand here, have those further apart than {@code far}. */
    List<String> loose(final Platform platform, final double far) {
        return loose(platform.connections(), far);
    }

    /** And which of these {@code joints}. */
    List<String> loose(final List<Connection> joints, final double far) {
        return joints.parallelStream().filter(c -> forms.containsKey(c.carrier().name())
                        && forms.containsKey(c.carried().name())).filter(c -> apart(c) > far)
                .map(c -> String.format(Locale.ROOT, "%s: %.2f", c.name(), apart(c))).toList();
    }

    /** How far apart the two are; or, what is carried being on the left alone, that and the left carrier. */
    private double apart(final Connection joint) {
        final Mesh carrier = forms.get(joint.carrier().name());
        final Mesh carried = forms.get(joint.carried().name());
        final boolean left = !joint.carried().paired() && joint.carrier().paired()
                && carried.points().stream().allMatch(p -> p.x() < 0);
        return new Apart(left ? mirrored(carrier) : carrier, carried).least();
    }

    /** {@code form} on the other side, turned to face out there too. */
    Mesh mirrored(final Mesh form) {
        final List<Integer> corners = new ArrayList<>();
        for (int k = 0; k + 2 < form.corners().size(); k += 3) {
            corners.addAll(List.of(form.corners().get(k), form.corners().get(k + 2), form.corners().get(k + 1)));
        }
        return new Mesh(form.points().stream().map(this::across).toList(), form.facings().stream().map(this::across)
                .toList(), corners);
    }

    private Vec3 across(final Vec3 from) {
        return new Vec3(-from.x(), from.y(), from.z());
    }
}
