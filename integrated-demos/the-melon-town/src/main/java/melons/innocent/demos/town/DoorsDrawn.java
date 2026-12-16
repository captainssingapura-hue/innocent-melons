package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.doors.swing.DoorInScene;
import melons.innocent.doors.swing.DoorPart;
import melons.innocent.doors.swing.Moves;
import melons.innocent.doors.swing.SwingDoor;
import melons.innocent.testkit.umbrella.Stands;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The doors of the town's flats on the card. All the frames of a design are one mesh to a material, and so are all its
 * leaves, shut; each block of that design is a copy of them, so thousands of doors are a few draws. Only a block where
 * some door is not as it was designed has its leaves drawn one by one, each where the scene has it, till all are shut.
 */
final class DoorsDrawn implements AutoCloseable {

    /** The name of the field a copy is told where it stands by. */
    private static final String COPIED = "copied";

    /** A door of a design: the way down to it, how it stands in the design, and what it is. */
    private record Hung(List<String> way, Frame stands, DoorInScene door) {
    }

    /** All the frames, or all the shut leaves, of one design in one material. */
    private record Coat(int design, boolean leaf, Looked look, Shaped shape, Copies copies, Vec3 tint) {
    }

    /** One leaf on the card in one material. */
    private record Leaf(Looked look, Shaped shape, Vec3 tint) {
    }

    private final Card card;
    private final Laid laid;
    private final List<Housing.Block> housing;
    private final Map<Material, Looked> looks = new HashMap<>();
    private final List<List<Hung>> hung = new ArrayList<>();
    private final List<Coat> coats = new ArrayList<>();
    private final Map<SwingDoor<?>, List<Leaf>> leaves = new HashMap<>();
    private Set<String> opened = Set.of();
    private Scene scene = new Scene();
    private long triangles;

    DoorsDrawn(final Card card, final Laid laid, final TownScene town) {
        this.card = card;
        this.laid = laid;
        this.housing = town.town().housing();
        try {
            for (final Umbrella design : town.designs()) {
                final List<Hung> its = new ArrayList<>();
                found(design, new Frame(), List.of(), its);
                hung.add(its);
                made(hung.size() - 1, false);
                made(hung.size() - 1, true);
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Every door in {@code whole}, and how it stands there. */
    private void found(final Umbrella whole, final Frame frame, final List<String> way, final List<Hung> found) {
        if (whole instanceof DoorInScene door) {
            found.add(new Hung(way, frame, door));
            return;
        }
        whole.parts(whole.bounds()).forEach(name -> {
            final Umbrella.Fitted part = whole.part(name);
            final List<String> down = new ArrayList<>(way);
            down.add(name);
            found(part.umbrella(), frame.with(part.stands()), down, found);
        });
    }

    /** The frames of a design's doors, or their {@code leaf}s, put on the card, a mesh to a material. */
    private void made(final int design, final boolean leaf) {
        final Map<Material, List<Merged.Placed>> placed = new LinkedHashMap<>();
        final Map<Material, Vec3> tints = new HashMap<>();
        for (final Hung door : hung.get(design)) {
            final Mat4 stands = new Stands(door.stands()).matrix();
            for (final DoorPart part : parts(door.door().door(), leaf)) {
                placed.computeIfAbsent(part.of(), of -> new ArrayList<>()).add(new Merged.Placed(part.mesh(), stands));
                tints.put(part.of(), part.tint());
            }
        }
        final int blocks = Math.max(1, (int) housing.stream().filter(block -> block.design() == design).count());
        placed.forEach((of, all) -> {
            final Merged merged = new Merged(all);
            triangles += (long) merged.mesh().corners().size() / 3 * blocks;
            final Copies copies = card.copies(laid, blocks);
            final Shaped shape;
            try {
                shape = new Shaped(card, laid, merged.mesh());
            } catch (final RuntimeException refused) {
                copies.close();
                throw refused;
            }
            coats.add(new Coat(design, leaf, look(of), shape, copies, tints.get(of)));
            filled(coats.getLast());
        });
    }

    private List<DoorPart> parts(final SwingDoor<?> door, final boolean leaf) {
        return door.parts().stream().filter(part -> part.moves() == Moves.LEAF == leaf).toList();
    }

    private Looked look(final Material of) {
        return looks.computeIfAbsent(of, any -> new Looked(card, new Look(laid, new Shades().of(any))));
    }

    /** The copies of {@code coat}: every block of its design, but for shut leaves one that has some door not so. */
    private void filled(final Coat coat) {
        coat.copies().filled(housing.stream().filter(block -> block.design() == coat.design())
                .filter(block -> !coat.leaf() || !opened.contains(TownScene.BLOCK + block.number()))
                .map(block -> new Filling(laid.copy()).with(COPIED, block.built().placed().columns())).toList());
    }

    /** How many triangles all of them are drawn with, shut. */
    long triangles() {
        return triangles;
    }

    /** They are as {@code now} has them from now on. */
    void readied(final Scene now) {
        scene = now;
        final Set<String> open = now.stated().stream().map(Path::thing).collect(Collectors.toSet());
        if (!open.equals(opened)) {
            opened = open;
            coats.stream().filter(Coat::leaf).forEach(this::filled);
        }
        housing.stream().filter(this::opened).flatMap(block -> hung.get(block.design()).stream())
                .forEach(door -> leaves.computeIfAbsent(door.door().door(), any -> parts(any, true).stream()
                        .map(part -> new Leaf(look(part.of()), new Shaped(card, laid, part.mesh()), part.tint()))
                        .toList()));
    }

    private boolean opened(final Housing.Block block) {
        return opened.contains(TownScene.BLOCK + block.number());
    }

    void drawn(final Pass pass, final Camera camera) {
        coats.stream().filter(coat -> coat.copies().count() > 0).forEach(coat -> coat.look().drawn(pass, coat.shape(),
                new Mat4(), camera, 1, coat.tint(), coat.copies()));
        housing.stream().filter(this::opened).forEach(block -> hung.get(block.design()).forEach(door -> {
            final Mat4 stands = new Stands(scene.frame(new Path(TownScene.BLOCK + block.number(), door.way())
                    .down("leaf"))).matrix();
            leaves.get(door.door().door()).forEach(leaf -> leaf.look().drawn(pass, leaf.shape(), stands, camera, 1,
                    leaf.tint()));
        }));
    }

    @Override
    public void close() {
        leaves.values().forEach(its -> its.forEach(leaf -> leaf.shape().close()));
        coats.forEach(coat -> {
            coat.shape().close();
            coat.copies().close();
        });
        looks.values().forEach(Looked::close);
        leaves.clear();
        coats.clear();
        looks.clear();
    }
}
