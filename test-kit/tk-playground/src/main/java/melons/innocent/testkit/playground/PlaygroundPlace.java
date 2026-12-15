package melons.innocent.testkit.playground;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.ShapeImpl;
import melons.innocent.core.rest.Slab;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The playground to walk about in: every lane's pieces, blocks in concrete and ramps in asphalt, and at each lane's
 * start a mat in the colour of how the lane should come out for a figure as big as the one walking: green walked
 * over, amber climbed over, red stopped at, blue fallen from, white not yet settled. In the walk's window a list
 * chooses which walk engine has charge of the figure, and another sends the figure to a lane; the place says how the
 * lane should come out and how it has so far.
 */
public final class PlaygroundPlace implements Place {

    /** How wide a start's mat is, how thick, and how far over a start the figure is set down, in centimetres. */
    private static final double MAT = 90;
    private static final double THIN = 1;
    private static final double OVER = 2;

    private final Playground playground;
    private final Engines engines;
    private final Dial engine;
    private final Dial going;
    private final Dial size;
    private final Dial jump;
    private final List<AutoCloseable> made = new ArrayList<>();
    private Looked concrete;
    private Looked asphalt;
    private Looked painted;
    private Shaped blocks;
    private Shaped ramps;
    private Shaped mat;
    private long sent;
    private Watched watched;

    /** {@code playground} on {@code card}, whose figure {@code engines} have charge of, at its first lane. */
    PlaygroundPlace(final Card card, final Laid laid, final Playground playground, final Engines engines) {
        this.playground = playground;
        this.engines = engines;
        final List<String> names = playground.lanes().stream().map(Lane::name).toList();
        this.engine = new Dial("The walk engine", engines.names(), Integer.getInteger("play.engine", 1) - 1);
        this.going = new Dial("Go to", names);
        this.size = new Dial("The figure's size, percent of full", 20, 100,
                Double.parseDouble(System.getProperty("play.size", "100")));
        this.jump = new Dial("The jump: straight up from a stand, metres a second", 2, 8, 4);
        engines.telling((doing, feet) -> {
            if (watched != null) {
                watched.told(doing, feet);
            }
        });
        final String first = System.getProperty("play.lane", names.getFirst());
        final int lane = (int) names.stream().takeWhile(name -> !name.startsWith(first)).count();
        sent(playground.lanes().get(lane < names.size() ? lane : 0));
        try {
            concrete = looked(card, laid, new Materials.Concrete());
            asphalt = looked(card, laid, new Materials.Asphalt());
            painted = looked(card, laid, new Materials.GlossPaint());
            blocks = shaped(card, laid, merged(false));
            ramps = shaped(card, laid, merged(true));
            mat = shaped(card, laid, new Cuboid(MAT, THIN, MAT).formed());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private Looked looked(final Card card, final Laid laid, final Material material) {
        final Looked looked = new Looked(card, new Look(laid, new Shades().of(material)));
        made.add(looked);
        return looked;
    }

    private Shaped shaped(final Card card, final Laid laid, final Mesh mesh) {
        final Shaped shaped = new Shaped(card, laid, mesh);
        made.add(shaped);
        return shaped;
    }

    /** Every ramp as one mesh, or everything but the ramps, each the shape it is in the core's world. */
    private Mesh merged(final boolean ramp) {
        return new Merged(playground.pieces().stream().filter(piece -> piece instanceof Piece.Ramp == ramp)
                .map(piece -> new Merged.Placed(meshed(piece.rigid().shape()), stands(piece.placed()))).toList())
                .mesh();
    }

    private Mesh meshed(final ShapeImpl<?> shape) {
        return switch (shape) {
            case Box box -> new Cuboid(box.across(), box.up(), box.along()).formed();
            case Slab slab -> meshed(slab.box());
            default -> throw new IllegalArgumentException("a shape the playground does not draw: " + shape);
        };
    }

    /** What takes a thing's own frame to the world, where it stands as {@code placed} says. */
    private Mat4 stands(final Placed placed) {
        final Turn back = placed.turned().back();
        final Spot at = placed.at();
        return new Mat4(new Vec3(at.across(), at.up(), at.along())).times(new Mat4(
                way(back.turned(new Spot(1, 0, 0))), way(back.turned(new Spot(0, 1, 0))),
                way(back.turned(new Spot(0, 0, 1)))));
    }

    private Vec3 way(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }

    /** The figure set down at the start of {@code lane}, and watched along it. */
    private void sent(final Lane lane) {
        watched = new Watched(lane);
        engines.sent(way(lane.start()).plus(new Vec3(0, OVER, 0)), lane.yaw());
    }

    @Override
    public Obstacles inTheWay() {
        // nothing is said for the old engine: what is in the way is asked of the playground itself
        return Obstacles.NONE;
    }

    @Override
    public List<Dial> dials() {
        return List.of(engine, going, size, jump);
    }

    @Override
    public void readied(final Camera camera) {
        engines.chosen(engine.step());
        engines.jumping(jump.value() * 100);
        playground.sized(size.value() / 100);
        if (going.asks() != sent) {
            sent = going.asks();
            sent(playground.lanes().get(going.step()));
        }
    }

    @Override
    public String said() {
        final String line = System.lineSeparator();
        final Lane lane = watched.lane();
        return "The playground: " + playground.lanes().size() + " lanes. Mats: green, walked over; amber, climbed over;"
                + " red, stopped at; blue, fallen from; white, not yet settled" + line
                + String.format(Locale.ENGLISH, "Last sent to: %s. At %.0f%% of full size it should be %s", lane.name(),
                        playground.scale() * 100, lane.expected(playground.scale()).words()) + line
                + (watched.over() || watched.outcome() == Outcome.FELL ? "It was " + watched.outcome().words()
                        : "Not over it yet") + line
                + "By " + engines.name() + line + engines.said();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        final Mat4 still = new Mat4(new Vec3(0, 0, 0));
        concrete.drawn(pass, blocks, still, camera, 1);
        asphalt.drawn(pass, ramps, still, camera, 1);
        for (final Lane lane : playground.lanes()) {
            painted.drawn(pass, mat, new Mat4(way(lane.start()).plus(new Vec3(0, THIN / 2, 0))), camera, 1,
                    lane.expected(playground.scale()).tint());
        }
    }

    @Override
    public void close() {
        for (int thing = made.size() - 1; thing >= 0; thing--) {
            switch (made.get(thing)) {
                case Looked looked -> looked.close();
                case Shaped shaped -> shaped.close();
                default -> throw new IllegalStateException("only looks and shapes are put on the card");
            }
        }
        made.clear();
    }
}
