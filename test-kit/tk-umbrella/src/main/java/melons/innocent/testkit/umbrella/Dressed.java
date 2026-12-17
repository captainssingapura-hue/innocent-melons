package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Things of a scene on the card in their materials, each put there when it is first shown. What goes with a part is
 * drawn where the scene has that part, so a door's leaf is seen where it bars. Parts that are drawn as the very same
 * mesh, in the same surface and colour, are copies of one, so that a tower's hundreds of lift doors are a draw or
 * two.
 */
public final class Dressed implements AutoCloseable {

    /** The name of the field a copy is told where it stands by. */
    private static final String COPIED = "copied";

    /** All that is drawn alike, and what each of it goes with. */
    private static final class Alike {

        private final Looked look;
        private final Shaped shape;
        private final Vec3 tint;
        private final List<Path> paths = new ArrayList<>();
        private Copies copies;
        private List<Frame> stand = List.of();

        private Alike(final Looked look, final Shaped shape, final Vec3 tint) {
            this.look = look;
            this.shape = shape;
            this.tint = tint;
        }
    }

    private final Card card;
    private final Laid laid;
    private final Map<String, List<Alike>> all = new HashMap<>();
    private final Looks looks;
    /** Whether the looks are its own, to be closed with it. */
    private final boolean own;
    private final Map<Mesh, Shaped> shapes = new IdentityHashMap<>();
    private List<Alike> shown = List.of();
    private Set<String> names = Set.of();
    private Scene scene = new Scene();

    public Dressed(final Card card, final Laid laid) {
        this(card, laid, new Looks(card, laid), true);
    }

    /** In {@code looks}, which are lent: whoever lends them closes them, after this. */
    public Dressed(final Card card, final Laid laid, final Looks looks) {
        this(card, laid, looks, false);
    }

    private Dressed(final Card card, final Laid laid, final Looks looks, final boolean own) {
        this.card = card;
        this.laid = laid;
        this.looks = looks;
        this.own = own;
    }

    /** {@code subject} is what is shown from now on, as {@code now} has it. */
    void readied(final Subject subject, final Scene now) {
        readied(Map.of(subject.name(), subject.worn()), now);
    }

    /**
     * What is shown from now on, as {@code now} has it: by a name for each, which is always of the same,
     * what it is drawn as.
     */
    public void readied(final Map<String, Map<Path, List<Worn>>> worn, final Scene now) {
        worn.forEach((name, its) -> all.computeIfAbsent(name, any -> gathered(its)));
        final boolean other = !names.equals(worn.keySet()) || scene != now;
        if (!names.equals(worn.keySet())) {
            names = Set.copyOf(worn.keySet());
            shown = names.stream().sorted().flatMap(name -> all.get(name).stream()).toList();
        }
        scene = now;
        if (other) {
            shown.stream().filter(alike -> alike.paths.size() > 1).forEach(this::filled);
        }
    }

    private List<Alike> gathered(final Map<Path, List<Worn>> whole) {
        final List<Alike> its = new ArrayList<>();
        whole.forEach((path, pieces) -> pieces.forEach(worn -> {
            final Looked look = looks.of(worn.surface());
            final Shaped shape = shapes.computeIfAbsent(worn.mesh(), any -> new Shaped(card, laid, any));
            its.stream().filter(one -> one.look == look && one.shape == shape && one.tint.equals(worn.tint()))
                    .findFirst().orElseGet(() -> {
                        its.add(new Alike(look, shape, worn.tint()));
                        return its.getLast();
                    }).paths.add(path);
        }));
        return its;
    }

    private Mat4 stands(final Path path) {
        return new Stands(scene.frame(path)).matrix();
    }

    private void filled(final Alike alike) {
        final List<Frame> stand = alike.paths.stream().map(scene::frame).toList();
        if (stand.equals(alike.stand)) {
            return;
        }
        if (alike.copies == null) {
            alike.copies = card.copies(laid, stand.size());
        }
        alike.stand = stand;
        alike.copies.filled(stand.stream().map(one -> new Filling(laid.copy()).with(COPIED,
                new Stands(one).matrix().columns())).toList());
    }

    /** What is seen {@code through}, or all else, each where the scene has what it goes with. */
    public void drawn(final Pass pass, final Camera camera, final boolean through) {
        for (final Alike alike : shown) {
            if (alike.look.seenThrough() != through) {
                continue;
            }
            if (alike.paths.size() > 1) {
                alike.look.drawn(pass, alike.shape, new Mat4(), camera, 1, alike.tint, alike.copies);
            } else {
                alike.look.drawn(pass, alike.shape, stands(alike.paths.getFirst()), camera, 1, alike.tint);
            }
        }
    }

    @Override
    public void close() {
        all.values().forEach(its -> its.stream().filter(alike -> alike.copies != null)
                .forEach(alike -> alike.copies.close()));
        shapes.values().forEach(Shaped::close);
        if (own) {
            looks.close();
        }
        all.clear();
        shapes.clear();
    }
}
