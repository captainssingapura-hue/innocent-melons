package melons.innocent.grounds.works;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Edge;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.walk.Meshed;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.towers.walk.TowersPlace;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The land, the buildings sited on it and their groundworks, on the card: the land by its own place, the buildings
 * by the towers' own, and each groundwork drawn where the scene has it.
 */
public final class WorksPlace implements Place {

    private record Drawn(Whole whole, Copies copies) {
    }

    private final List<List<Drawn>> works = new ArrayList<>();
    private final List<String> said = new ArrayList<>();
    private final Shown shown;
    private final InScene setting;
    private final Dial groundwork;
    private final Edge edge;
    private final Dial drawn = new Dial("Drawn", List.of("everything", "only what returns a ray"),
            Boolean.getBoolean("works.rays") ? 1 : 0);
    private final List<Sighted> sighted = new ArrayList<>();
    private int now;
    private LandPlace land;
    private TowersPlace towers;
    private Looks looks;

    WorksPlace(final Card card, final Laid laid, final Shown shown, final InScene setting,
               final Optional<Engines> walking) {
        this(card, laid, shown, setting, walking, Optional.empty());
    }

    /** As the other, saying of the land {@code what} it is where that is said. */
    public WorksPlace(final Card card, final Laid laid, final Shown shown, final InScene setting,
                      final Optional<Engines> walking, final Optional<String> what) {
        this(card, laid, shown, setting, walking, what, new Called());
    }

    /** As the other, its land's peaks called as {@code called} says. */
    public WorksPlace(final Card card, final Laid laid, final Shown shown, final InScene setting,
                      final Optional<Engines> walking, final Optional<String> what, final Called called) {
        this.shown = shown;
        this.setting = setting;
        this.now = shown.first();
        this.groundwork = new Dial("The groundwork", shown.names(), now);
        final Sited first = shown.sited().getFirst();
        this.edge = new Edge(first.land(), setting);
        final Supplier<Scene> scene = setting::scene;
        try {
            land = new LandPlace(card, laid, first.land(), Optional.empty(), what.orElse("a basin, a plateau and"
                    + " a valley between"), Optional.empty(), called);
            towers = new TowersPlace(card, laid, first.stands(), scene, walking, false);
            looks = new Looks(card, laid);
            final Meshed meshed = new Meshed(looks, new Surfaced());
            for (int way = 0; way < shown.names().size(); way++) {
                works.add(new ArrayList<>());
                said.add(made(card, laid, meshed, way));
                sighted.add(new Sighted(new Surveyed(shown.sited().get(way), shown.works().get(way)).blocks()));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** One way's groundworks put on the card, and what is said of them. */
    private String made(final Card card, final Laid laid, final Meshed meshed, final int way) {
        final Sited sited = shown.sited().get(way);
        final StringBuilder lines = new StringBuilder();
        for (final Sited.Plot plot : sited.plots()) {
            lines.append(String.format("%n%s: its foot %.1f m up", plot.name(), plot.site().foot() / 100));
            if (shown.works().get(way) && plot.filled().isPresent()) {
                works.get(way).add(new Drawn(new Whole(card, laid, meshed.pieces(sited.faces(plot))), card.copies(laid,
                        1).filled(List.of(new Filling(laid.copy()).with("copied", new Standing(shown.scenes().get(way)
                                .frame(new Path(plot.work()))).matrix().columns())))));
                lines.append(String.format(", on a block %.1f m deep, %s", -sited.block(plot).least().up() / 100,
                        plot.filled().get() instanceof Filled.Solid ? "solid" : sited.solid(plot).size()
                                + " piers in it"));
            } else {
                lines.append(", its groundwork not shown: on nothing but the land as it is cut");
            }
        }
        return lines.toString();
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    @Override
    public String said() {
        return land.said() + said.get(now) + (rays() ? "\n" + sighted.get(now).said() + "; tiles drawn: "
                + land.drawing() : "");
    }

    @Override
    public List<com.example.fxsuite.vulkan.shade.Lamp> lights() {
        return towers.lights();
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> dials = new ArrayList<>(towers.dials());
        dials.addAll(land.dials());
        dials.add(groundwork);
        dials.add(edge.dial());
        dials.add(drawn);
        return dials;
    }

    @Override
    public void readied(final Camera camera) {
        if (groundwork.step() != now) {
            now = groundwork.step();
            setting.become(shown.scenes().get(now));
        }
        edge.told();
        land.readied(camera);
        towers.readied(camera);
        if (rays()) {
            final Sighted sight = sighted.get(now);
            sight.looked(camera);
            land.only(sight::sees);
        } else {
            land.only(name -> true);
        }
    }

    private boolean rays() {
        return drawn.step() == 1;
    }

    /** Whether a thing is drawn: always, unless only what returns a ray is. */
    private boolean seen(final String name) {
        return !rays() || sighted.get(now).sees(name);
    }

    @Override
    public void moving(final melons.innocent.core.motion.Motion observer) {
        land.moving(observer);
    }

    @Override
    public boolean settled() {
        return land.settled();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        land.drawn(pass, camera);
        final List<Sited.Plot> plots = shown.sited().get(now).plots();
        if (plots.stream().anyMatch(plot -> seen(plot.name()))) {
            towers.drawn(pass, camera);
        }
        if (plots.stream().anyMatch(plot -> seen(plot.work()))) {
            works.get(now).forEach(one -> one.whole().drawn(pass, camera, one.copies()));
        }
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        towers.seenThrough(pass, camera);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        land.laidOver(pass, camera);
        towers.laidOver(pass, camera);
    }

    @Override
    public void close() {
        works.forEach(way -> way.forEach(one -> {
            one.whole().close();
            one.copies().close();
        }));
        works.clear();
        if (looks != null) {
            looks.close();
            looks = null;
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
