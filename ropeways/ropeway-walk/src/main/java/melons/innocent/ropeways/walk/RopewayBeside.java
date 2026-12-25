package melons.innocent.ropeways.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Body;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.Meshed;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.Within;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.scene.RopewayInScene;

import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Supplier;

/**
 * A ropeway beside whatever is composed on a base. In the scene: its two stations' halls and its towers' shafts, and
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
    private static final double NEAR = 4_000;

    /** The ropeway called {@code named}, its cabins painted {@code paint}, not yet run. */
    public RopewayBeside(final String named, final Ropeway ropeway, final Vec3 paint) {
        this(new RopewayInScene(named, ropeway), paint, new Clock());
    }

    @Override
    public Changes into(final Changes changes) {
        final Map<String, Umbrella.Fitted> shafts = new TreeMap<>();
        int tower = 0;
        for (final Bounds shaft : new LineFormed(in.ropeway(), in.station(true)).shafts()) {
            shafts.put("tower " + ++tower, new Umbrella.Fitted(new Frame(), new Plain(shaft)));
        }
        Changes now = changes.rooted(in.named(), new Made(shafts), new Frame());
        final Halls halls = new Halls(in);
        for (final boolean lower : new boolean[] {true, false}) {
            final Stand stand = halls.stand(lower);
            now = now.rooted(halls.named(lower), stand.umbrella(stand.matrix().stood().getFirst()), in.station(
                    lower));
        }
        return now;
    }

    @Override
    public Scene ticked(final Scene scene, final double seconds) {
        clock.on(seconds);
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
        final Shaped rope = new Shaped(card, laid, line.rope(), false);
        final Shaped towers = new Shaped(card, laid, line.steel(), true);
        final CarrierFormed formed = new CarrierFormed(in.ropeway().lift().carrier());
        final List<Whole.Piece> pieces = formed.groups().stream().map(group -> new Whole.Piece(looks.of(surfaces.of(
                group.of())), group.painted() ? paint : formed.plain(), group.mesh(), new Mat4())).toList();
        final Whole carrier = new Whole(card, laid, pieces);
        final Copies copies = card.copies(laid, in.carriers());
        final Halls halls = new Halls(in);
        final Meshed meshed = new Meshed(looks, surfaces);
        final List<Whole> stations = new ArrayList<>();
        final List<Copies> stood = new ArrayList<>();
        for (final boolean lower : new boolean[] {true, false}) {
            final Stand stand = halls.stand(lower);
            stations.add(new Whole(card, laid, meshed.pieces(stand.faces(stand.matrix().stood().getFirst()))));
            stood.add(card.copies(laid, 1).filled(List.of(laid.copied(new Standing(in.station(lower)).matrix()))));
        }
        final Spot lower = in.ropeway().lower();
        final Mat4 stands = new Mat4(new Vec3(lower.across(), lower.up(), lower.along()));
        return new Within(around) {

            @Override
            public void begun(final Camera camera) {
                super.begun(camera);
                final List<com.example.fxsuite.vulkan.layout.Filling> all = new ArrayList<>();
                for (final Frame frame : in.frames(clock.seconds())) {
                    all.add(laid.copied(new Standing(frame).matrix()));
                }
                copies.filled(all);
            }

            @Override
            public void drawn(final Pass pass, final Camera camera) {
                super.drawn(pass, camera);
                steel.drawn(pass, rope, stands, camera, 1);
                steel.drawn(pass, towers, stands, camera, 1);
                carrier.drawn(pass, camera, copies);
                for (int at = 0; at < stations.size(); at++) {
                    stations.get(at).drawn(pass, camera, stood.get(at));
                }
            }

            @Override
            public void seenThrough(final Pass pass, final Camera camera) {
                super.seenThrough(pass, camera);
                for (int at = 0; at < stations.size(); at++) {
                    stations.get(at).seenThrough(pass, camera, stood.get(at));
                }
                carrier.seenThrough(pass, camera, copies);
            }

            @Override
            public String said() {
                return super.said() + String.format(Locale.ROOT, "%n%s: %s, %.0f m, %d towers, %d carriers; run %.0f s",
                        in.named(), in.ropeway().lift().kind().getClass().getSimpleName(), in.ropeway().line()
                                .length() / 100, in.ropeway().line().towers().size(), in.carriers(), clock
                                .seconds());
            }

            @Override
            public void close() {
                copies.close();
                stations.forEach(Whole::close);
                stood.forEach(Copies::close);
                carrier.close();
                rope.close();
                towers.close();
                looks.close();
                super.close();
            }
        };
    }
}
