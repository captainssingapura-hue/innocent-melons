package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Scattered;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.touch.Touching;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Casting;
import melons.innocent.grounds.walk.Edge;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.walk.GrowthDrawn;
import melons.innocent.grounds.walk.Reach;
import melons.innocent.grounds.walk.HousesDrawn;
import melons.innocent.grounds.walk.PoolsDrawn;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.walk.Meshed;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.towers.walk.TowersPlace;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The land, the buildings sited on it and their groundworks, on the card: the land by its own place, the buildings
 * by the towers' own, and each groundwork drawn where the scene has it. Whatever of it is drawn baked has its pictures
 * within one budget ({@link #gallery}).
 */
public final class WorksPlace implements Place {

    /** A groundwork, or what lies on one, where it stands. */
    private record Drawn(Whole whole, Copies copies) {
    }

    private final List<Drawn> works = new ArrayList<>();
    /** Which of them a pass has to draw. */
    private final Scattered wanted;
    private final String said;
    private final Composed composed;
    private final Sited sited;
    private final Edge edge;
    private final Dial drawn = new Dial("Drawn", List.of("everything", "only what returns a ray"),
            Boolean.getBoolean("works.rays") ? 1 : 0);
    private final Sighted sighted;
    private final Gallery gallery;
    /** Whether the land's own ground is drawn here: not, where something else draws it. */
    private final boolean ground;
    private final InScene setting;
    private final Touching touching = new Touches().table();
    /** Where the lead was last, once it has been anywhere. */
    private Optional<Spot> lead = Optional.empty();
    /** What state its ground is in, by what whoever made it says. */
    private Supplier<Node> state = Conditions.Dry::new;
    private LandPlace land;
    private PoolsDrawn pools;
    private HousesDrawn houses;
    private GrowthDrawn growth;
    private TowersPlace towers;
    private Looks looks;

    WorksPlace(final Card card, final Laid laid, final Composed composed, final InScene setting,
               final Optional<Engines> walking) {
        this(card, laid, composed, setting, walking, Optional.empty());
    }

    /** As the other, saying of the land {@code what} it is where that is said. */
    public WorksPlace(final Card card, final Laid laid, final Composed composed, final InScene setting,
                      final Optional<Engines> walking, final Optional<String> what) {
        this(card, laid, composed, setting, walking, what, new Called());
    }

    /** As the other, its land's peaks called as {@code called} says. */
    public WorksPlace(final Card card, final Laid laid, final Composed composed, final InScene setting,
                      final Optional<Engines> walking, final Optional<String> what, final Called called) {
        this(card, laid, composed, setting, walking, what, called, new Reach());
    }

    /** As the other, what grows on it drawn as it is out to {@code reach}. */
    public WorksPlace(final Card card, final Laid laid, final Composed composed, final InScene setting,
                      final Optional<Engines> walking, final Optional<String> what, final Called called,
                      final Reach reach) {
        this.composed = composed;
        this.setting = setting;
        this.ground = reach.ground();
        this.gallery = new Gallery(card);
        this.sited = composed.sited();
        this.edge = new Edge(sited.land(), setting);
        this.sighted = new Sighted(new Surveyed(sited).blocks());
        final Supplier<Scene> scene = setting::scene;
        try {
            land = new LandPlace(card, laid, sited.land(), Optional.empty(), what.orElse("a basin, a plateau and"
                    + " a valley between"), Optional.empty(), called, reach.nearer());
            towers = new TowersPlace(card, laid, sited.stands(), scene, walking, false);
            pools = new PoolsDrawn(card, laid, sited.relief());
            houses = new HousesDrawn(card, laid, composed.houses());
            growth = new GrowthDrawn(card, laid, sited.relief(), grown(ground && land.wooded()), gallery, reach);
            looks = new Looks(card, laid);
            final Meshed meshed = new Meshed(looks, new Surfaced());
            said = made(card, laid, meshed, setting.scene());
            wanted = new Scattered(works.stream().map(one -> one.whole().within(one.copies())).toList(), new Casting()
                    .within());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** What grows on the land; nothing, where its woods are drawn with it and all that grows about them. */
    private List<Grown> grown(final boolean wooded) {
        final Relief on = sited.relief();
        return wooded ? List.of() : on.heights().map(heights -> heights.grown(on::high)).orElse(List.of());
    }

    /** The groundworks put on the card, each where {@code scene} has it, and what is said of them. */
    private String made(final Card card, final Laid laid, final Meshed meshed, final Scene scene) {
        final StringBuilder lines = new StringBuilder();
        for (final Sited.Plot plot : sited.plots()) {
            lines.append(String.format("%n%s: its foot %.1f m up", plot.name(), plot.site().foot() / 100));
            if (plot.filled().isPresent()) {
                works.add(drawn(card, laid, meshed.pieces(sited.faces(plot)), scene.frame(new Path(plot.work()))));
                lines.append(String.format(", on a block %.1f m deep, %s", -sited.block(plot).least().up() / 100,
                        plot.filled().get() instanceof Filled.Solid ? "solid" : sited.solid(plot).size()
                                + " piers in it"));
            } else {
                lines.append(", on no groundwork: on the land as it lies");
            }
        }
        for (final Stretch one : composed.stretches()) {
            works.add(drawn(card, laid, meshed.pieces(one.banked().faces()), scene.frame(new Path(one.name()))));
            for (final Stretch.Laid on : one.laid()) {
                works.add(drawn(card, laid, meshed.pieces(on.body().faces()), scene.frame(new Path(on.name()))));
                lines.append(String.format("%n%s: on %s", on.name(), one.name()));
            }
        }
        return lines.toString();
    }

    private Drawn drawn(final Card card, final Laid laid, final List<Whole.Piece> pieces, final Frame at) {
        return new Drawn(new Whole(card, laid, pieces), card.copies(laid, 1).filled(List.of(laid.copied(new Standing(
                at).matrix()))));
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    /**
     * Drawn from what was made as it was readied alone: the land's blocks, the towers' meshes, the groundworks; never
     * from the scene or the figure, which the run's steps change.
     */
    @Override
    public boolean apart() {
        return true;
    }

    /** Its ground in the state {@code now} says each time, and no longer dry: it, for its maker to hand on. */
    public WorksPlace weathered(final Supplier<Node> now) {
        state = now;
        return this;
    }

    @Override
    public String said() {
        return on() + land.said() + growth.said() + "\n" + gallery.said() + said + (rays() ? "\n" + sighted.said()
                + "; tiles drawn: " + land.drawing() : "");
    }

    /** What the lead stands or drives on, and how that holds: lines of their own, once there is a lead. */
    private String on() {
        return lead.map(at -> new Stood(setting.scene(), touching, state.get()).at(at) + "\n").orElse("");
    }

    @Override
    public List<com.example.fxsuite.vulkan.shade.Lamp> lights() {
        return towers.lights();
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> dials = new ArrayList<>(towers.dials());
        dials.addAll(land.dials());
        dials.addAll(growth.dials());
        dials.add(edge.dial());
        dials.add(drawn);
        return dials;
    }

    @Override
    public void readied(final Camera camera) {
        begun(camera);
        loaded(camera);
    }

    @Override
    public void begun(final Camera camera) {
        edge.told();
        land.begun(camera);
        towers.readied(camera);
    }

    @Override
    public void loaded(final Camera camera) {
        if (ground) {
            land.loaded(camera);
        }
        growth.readied(camera);
        if (rays()) {
            sighted.looked(camera);
            land.only(sighted::sees);
        } else {
            land.only(name -> true);
        }
    }

    private boolean rays() {
        return drawn.step() == 1;
    }

    /** Whether a thing is drawn: always, unless only what returns a ray is. */
    private boolean seen(final String name) {
        return !rays() || sighted.sees(name);
    }

    @Override
    public void moving(final melons.innocent.core.motion.Motion observer) {
        lead = Optional.of(observer.at());
        land.moving(observer);
    }

    @Override
    public boolean settled() {
        return (!ground || land.settled()) && growth.settled();
    }

    /** The baked pictures it has on the card: whatever else is drawn in it and wears any has its own among them. */
    public Gallery gallery() {
        return gallery;
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        if (ground) {
            land.drawn(pass, camera);
        }
        houses.drawn(pass, camera);
        growth.drawn(pass, camera);
        final List<Sited.Plot> plots = sited.plots();
        if (plots.stream().anyMatch(plot -> seen(plot.name()))) {
            towers.drawn(pass, camera);
        }
        if (!composed.stretches().isEmpty() || plots.stream().anyMatch(plot -> seen(plot.work()))) {
            for (final int one : wanted.by(pass, camera)) {
                works.get(one).whole().drawn(pass, camera, works.get(one).copies());
            }
        }
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        pools.seenThrough(pass, camera);
        towers.seenThrough(pass, camera);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        land.laidOver(pass, camera);
        towers.laidOver(pass, camera);
    }

    @Override
    public void close() {
        works.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        works.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
        if (growth != null) {
            growth.close();
            growth = null;
        }
        gallery.close();
        if (houses != null) {
            houses.close();
            houses = null;
        }
        if (pools != null) {
            pools.close();
            pools = null;
        }
        if (towers != null) {
            towers.close();
            towers = null;
        }
        if (land != null) {
            land.close();
            land = null;
        }
    }
}
