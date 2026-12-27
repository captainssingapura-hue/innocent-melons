package melons.innocent.ropeways.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Body;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Within;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.scene.RopewayInScene;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * A ropeway beside whatever is composed on a base; its two stations are buildings, sited with the base's others
 * ({@link Halls}), and no part of this. In the scene: its towers' shafts, and
 * of its carriers those near anybody or ridden, set each tick where the timetable has them, so whoever steps into a
 * cabin or onto a chair is carried. On the card: the rope, the towers and the wheels as one mesh, and every carrier
 * a copy of one, wherever it is along the line, near anybody or not.
 *
 * @param in     the ropeway as the scene has it
 * @param paint  the colour its cabins' shells are painted
 * @param clock  how long it has run
 */
public record RopewayBeside(RopewayInScene in, Vec3 paint, Clock clock) implements Besides {

    /** How near anybody a carrier is a thing of the scene, in centimetres. */
    private static final double NEAR = 2_500;
    /** Every how many ticks carriers nobody rides are set in the scene. */
    private static final int SELDOM = 4;

    /** The ropeway called {@code named}, its cabins painted {@code paint}, not yet run. */
    public RopewayBeside(final String named, final Ropeway ropeway, final Vec3 paint) {
        this(new RopewayInScene(named, ropeway), paint, new Clock());
    }

    @Override
    public Changes into(final Changes changes) {
        final Map<String, Umbrella.Fitted> shafts = new TreeMap<>();
        for (int tower = 0; tower < in.ropeway().towers(); tower++) {
            shafts.put("tower " + (tower + 1), new Umbrella.Fitted(new Frame(in.ropeway().tower(tower).foot()),
                    in.ropeway().solid(tower).solids().getFirst()));
        }
        return changes.rooted(in.named(), new Made(shafts), new Frame());
    }

    @Override
    public Scene ticked(final Scene scene, final double seconds) {
        clock.on(seconds);
        // carriers nobody rides are set in the scene every fourth tick only: a scene that is another each tick has
        // whoever goes about in it forget all it kept of what stands round it, which costs milliseconds
        final String mine = in.named() + ", carrier ";
        final boolean ridden = scene.things().values().stream().anyMatch(thing -> thing.attached().parent()
                .filter(on -> on.thing().startsWith(mine)).isPresent());
        if (!ridden && clock.ticks() % SELDOM != 0) {
            return scene;
        }
        final List<Spot> near = new ArrayList<>();
        scene.things().forEach((name, thing) -> {
            if (thing.umbrella() instanceof Body) {
                near.add(scene.frame(new Path(name)).at());
            }
        });
        return in.at(scene, clock.seconds(), near, NEAR);
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        final Looks looks = new Looks(card, laid);
        final Surfaced surfaces = new Surfaced();
        final LineFormed line = new LineFormed(in.ropeway(), in.station(true));
        final Looked steel = looks.of(surfaces.of(new Materials.Gunmetal()));
        // the rope casts no shadow, and the towers and wheels do
        final Whole rope = new Whole(card, laid, new Whole.Prepared(List.of(steel(steel, in.ropeway().rope()))), false);
        final Whole towers = new Whole(card, laid, List.of(steel(steel, line.steel())));
        final Copies once = card.copies(laid, 1).filled(List.of(laid.copied(new Mat4())));
        final CarrierFormed formed = new CarrierFormed(in.ropeway().lift().carrier());
        final List<Whole.Piece> pieces = formed.groups().stream().map(group -> new Whole.Piece(looks.of(surfaces.of(
                group.of())), group.painted() ? paint : formed.plain(), group.mesh(), new Mat4())).toList();
        final Whole carrier = new Whole(card, laid, pieces);
        final Copies copies = card.copies(laid, in.carriers());
        final Looked painted = looks.of(surfaces.of(new Materials.GlossPaint()));
        final List<CarrierFormed.Leafed> leaves = formed.doors();
        final List<Whole> doors = new ArrayList<>();
        final List<Copies> slid = new ArrayList<>();
        for (final CarrierFormed.Leafed leaf : leaves) {
            doors.add(new Whole(card, laid, List.of(new Whole.Piece(painted, paint, leaf.mesh(), new Mat4()))));
            slid.add(card.copies(laid, in.carriers()));
        }
        final Spot lower = in.ropeway().lower();
        final Mat4 stands = new Mat4(new Vec3(lower.across(), lower.up(), lower.along()));
        return new Within(around) {

            @Override
            public void begun(final Camera camera) {
                super.begun(camera);
                final List<com.example.fxsuite.vulkan.layout.Filling> all = new ArrayList<>();
                final double seconds = clock.seconds();
                final Frame[] frames = in.frames(seconds);
                final List<Mat4> placed = new ArrayList<>();
                for (final Frame frame : frames) {
                    placed.add(new Standing(frame).matrix());
                    all.add(laid.copied(placed.getLast()));
                }
                copies.filled(all);
                for (int leaf = 0; leaf < leaves.size(); leaf++) {
                    // a leaf slides its own way along the cabin while the doors are open, in a station
                    final Mat4 open = new Mat4(new Vec3(0, 0, leaves.get(leaf).toward() * formed.slides()));
                    final List<com.example.fxsuite.vulkan.layout.Filling> each = new ArrayList<>();
                    for (int number = 0; number < frames.length; number++) {
                        each.add(laid.copied(in.open(number, seconds) ? placed.get(number).times(open)
                                : placed.get(number)));
                    }
                    slid.get(leaf).filled(each);
                }
            }

            @Override
            public void drawn(final Pass pass, final Camera camera) {
                super.drawn(pass, camera);
                rope.drawn(pass, camera, once, stands, 0);
                towers.drawn(pass, camera, once, stands, 0);
                carrier.drawn(pass, camera, copies);
                for (int leaf = 0; leaf < doors.size(); leaf++) {
                    doors.get(leaf).drawn(pass, camera, slid.get(leaf));
                }
            }

            @Override
            public void seenThrough(final Pass pass, final Camera camera) {
                super.seenThrough(pass, camera);
                carrier.seenThrough(pass, camera, copies);
            }

            @Override
            public String said() {
                return super.said() + String.format(Locale.ROOT, "%n%s: %s, %.0f m, %d towers, %d carriers; run %.0f s",
                        in.named(), in.ropeway().lift().kind().getClass().getSimpleName(), in.ropeway().length()
                                / 100, in.ropeway().towers(), in.carriers(), clock.seconds());
            }

            @Override
            public void close() {
                copies.close();
                doors.forEach(Whole::close);
                slid.forEach(Copies::close);
                carrier.close();
                rope.close();
                towers.close();
                once.close();
                looks.close();
                super.close();
            }
        };
    }

    private Whole.Piece steel(final Looked look, final Mesh form) {
        return new Whole.Piece(look, new Vec3(1, 1, 1), form, new Mat4());
    }
}
