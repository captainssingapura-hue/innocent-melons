package melons.innocent.grounds.stated;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Settled;
import melons.innocent.grounds.walk.Edge;
import melons.innocent.grounds.walk.HousesInScene;
import melons.innocent.grounds.walk.LandPlace;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.works.Opened;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A real place's land by itself on the card, as it is stated while it is walked. Its ground is there from the start and
 * is what is walked on; what is stated never changes its shape. Whenever something is, its ground is covered afresh,
 * the nearest first, and each part of what is on it that it bears on is fitted to it; whatever is slow is worked out
 * away from the card, so the walk goes on meanwhile.
 */
final class StatedPlace implements Place {

    private static final double SECOND = 1e9;
    private static final double STILL = 0.4;
    /** How many threads what is on the land is worked out on, besides the ground's own. */
    private static final int THREADS = 3;
    /** How many pictures go by from one telling how it goes to the next. */
    private static final int TELLS = 10;

    private final RealLand real;
    private final Stacked land;
    private final InScene setting;
    private final Natural natural;
    private final Climes climes;
    private final Stating stating;
    private final Edge edge;
    private final Once<Sea> sea;
    private final Later<Stated, Shares> shares;
    private final ExecutorService workers = Executors.newFixedThreadPool(THREADS, task -> {
        final Thread thread = new Thread(task, "a land's parts");
        thread.setDaemon(true);
        return thread;
    });
    private LandPlace ground;
    private Parts parts;
    /** What the ground is covered by now, and since when that is not all to be seen. */
    private Stated covered = bearing(new Stated());
    private Optional<Double> began = Optional.empty();
    private Optional<Double> took = Optional.empty();
    private Optional<Shares> come = Optional.empty();
    /** What was stated when the trees in the scene were put there; nothing, where none are. */
    private Optional<Stated> planted = Optional.empty();
    /** The stand-in houses that are in the scene. */
    private List<Housed> housed = List.of();
    private long pictures;

    /**
     * That of {@code real}, opened as {@code opened}: of itself {@code natural}, its climate as {@code climes} has it,
     * and stated by {@code stating}.
     */
    StatedPlace(final Card card, final Laid laid, final RealLand real, final Opened opened, final Natural natural,
                final Climes climes, final Stating stating) {
        this.real = real;
        this.land = opened.composed().sited().land();
        this.setting = opened.setting();
        this.natural = natural;
        this.climes = climes;
        this.stating = stating;
        this.edge = new Edge(land, setting);
        this.sea = new Once<>(() -> new Sea(land.relief()::high, land.relief().side(), land.relief().deep(), land
                .relief().apart()));
        this.shares = new Later<>(workers, stated -> new Shares(land.relief(), by(stated)), STILL);
        try {
            ground = new LandPlace(card, laid, land, Optional.of(opened.walking()), opened.base().said(), Optional.of(
                    edge), opened.base().called());
            parts = new Parts(card, laid, real, land.relief(), workers, this::by, sea, ground.wooded());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
        planted(standing());
        stating.began(natural);
    }

    /** As much of what is {@code stated} as bears on the ground: what covers it, and whether its woods stand on it. */
    private Stated bearing(final Stated stated) {
        return stated.bearing().with(Part.GROWTH, stated.shown().contains(Part.GROWTH));
    }

    /** The land's heights as they are {@code stated}. */
    private Restated by(final Stated stated) {
        final double base = real.heights().base();
        final Supplier<Optional<Clime>> clime = new Once<>(() -> climes.of(stated));
        return new Restated(real.shape(), base, natural.lines(), stated, sea, new Snowed(clime, base, stated.raised(),
                new Settled(real.place().north())), new Seasoned(clime, base, stated.raised()));
    }

    @Override
    public Obstacles inTheWay() {
        return Obstacles.NONE;
    }

    @Override
    public boolean onTheFlat() {
        return false;
    }

    /** Drawn from what was put on the card as it was readied, never from the scene or the figure. */
    @Override
    public boolean apart() {
        return true;
    }

    @Override
    public void moving(final Motion observer) {
        ground.moving(observer);
    }

    @Override
    public List<Dial> dials() {
        return ground.dials();
    }

    @Override
    public String said() {
        return ground.said();
    }

    @Override
    public void readied(final Camera camera) {
        begun(camera);
        loaded(camera);
    }

    /** What the run's steps go by: the trees and the houses that are to be seen stand in the scene, and no others. */
    @Override
    public void begun(final Camera camera) {
        if (!planted.equals(standing())) {
            planted(standing());
        }
        if (!housed.equals(parts.housed())) {
            housed = parts.housed();
            final Scene scene = setting.scene();
            final Changes cleared = scene.things().containsKey(HousesInScene.NAME) ? scene.changes().gone(
                    HousesInScene.NAME) : scene.changes();
            setting.become((housed.isEmpty() ? cleared : cleared.rooted(HousesInScene.NAME, new HousesInScene(housed),
                    new Frame(new Spot(0, 0, 0)))).scene());
        }
        ground.begun(camera);
    }

    /**
     * What was stated of the trees that are to be seen: those of the land's woods come with its ground, as that is
     * covered; else they are what grows on it, a part of it that may be there or not.
     */
    private Optional<Stated> standing() {
        return real.shape().woods().isPresent() ? Optional.of(covered) : parts.grown().map(
                stated -> stated.with(Part.GROWTH, true));
    }

    private void planted(final Optional<Stated> as) {
        planted = as;
        Changes changes = setting.scene().changes();
        if (setting.scene().things().containsKey(Stacked.TREES)) {
            changes = changes.gone(Stacked.TREES);
        }
        final Optional<Umbrella> trees = as.flatMap(stated -> land.having(by(stated)).trees());
        setting.become((trees.isPresent() ? changes.rooted(Stacked.TREES, trees.get(), new Frame(new Spot(0, 0, 0)))
                : changes).scene());
    }

    @Override
    public void loaded(final Camera camera) {
        final double now = System.nanoTime() / SECOND;
        final Stated stated = stating.stated();
        if (!bearing(stated).equals(covered)) {
            covered = bearing(stated);
            began = Optional.of(began.filter(since -> !ground.settled()).orElse(now));
            ground.covered(land.having(by(covered)));
        }
        ground.loaded(camera);
        if (began.isPresent() && ground.settled()) {
            took = Optional.of(now - began.get());
            began = Optional.empty();
        }
        parts.tended(stated, natural, camera, now);
        shares.asked(covered, now).ifPresent(worked -> come = Optional.of(worked));
        if (pictures++ % TELLS == 0) {
            stating.told(new Came(parts.said(natural), parts.sea(), ground.toMake(), took, come));
        }
    }

    @Override
    public boolean settled() {
        return ground.settled() && parts.settled();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        ground.drawn(pass, camera);
        each(one -> one.drawn(pass, camera));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        each(one -> one.seenThrough(pass, camera));
    }

    private void each(final Consumer<Drawn> done) {
        parts.shown().forEach(done);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        ground.laidOver(pass, camera);
    }

    @Override
    public void close() {
        stating.ended();
        workers.shutdownNow();
        if (parts != null) {
            parts.close();
            parts = null;
        }
        if (ground != null) {
            ground.close();
            ground = null;
        }
    }
}
