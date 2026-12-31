package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Solidly;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.subworld.Level;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.physics.existences.SubWorlds;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A scene graph as a setting for any figure: whatever solids there are, walked on and barred by as their own shapes
 * have it, over level ground. Nothing is said of any of them by hand. The scene may be changed for another at any time,
 * and whoever goes about in it is told that it has been.
 */
public final class InScene implements Setting {

    /** How wide and how tall a figure of full size is taken to be, in centimetres. */
    private static final double WIDE = 64;
    private static final double TALL = 188;
    /** How well everything grips: what a thing is made of is not told yet. */
    private static final double GRIPS = 1;

    /** How much room there is to be round a line of sight, in centimetres. */
    private static final double ROOM = 12;

    /**
     * The level ground under everything, where the scene is taken to stand on one; none, where the ground is its own.
     */
    private final List<Walkable> ground;
    /** The solids that have been asked about in this scene, each where it stands. */
    private final Map<String, Solidly> standing = new TreeMap<>();
    private final Scene first;
    private Scene scene;
    private long changed;
    private double scale = 1;
    /** As it was before what moves in it last did, and how long before. */
    private Scene before;
    private double ticked = 1;

    /** Going about in {@code scene}, over level ground where height is nothing. */
    public InScene(final Scene scene) {
        this(scene, true);
    }

    /**
     * Going about in {@code scene}: over level ground where height is nothing if {@code grounded}; else with nothing
     * under anything but what the scene itself has, so that whatever is to be stood on is a thing of the scene, and
     * where there is none a figure falls.
     */
    public InScene(final Scene scene, final boolean grounded) {
        this.ground = grounded ? List.of(new Level("the ground", new SubWorlds.GenericOpenGround(), 0, GRIPS))
                : List.of();
        this.first = scene;
        this.scene = scene;
        this.before = scene;
    }

    /** It is as it was at first, for another run to begin in it; what this gives has it as it now is again. */
    public Runnable aside() {
        final Scene now = scene;
        final Scene last = before;
        final double since = ticked;
        become(first);
        before = first;
        return () -> {
            become(now);
            before = last;
            ticked = since;
        };
    }

    /** The scene as it now is. */
    public Scene scene() {
        return scene;
    }

    /** It is {@code other} from now on, if it is another. */
    public void become(final Scene other) {
        if (other != scene) {
            scene = other;
            standing.clear();
            changed++;
        }
    }

    /** It is {@code other}, in which nobody's way is other than it was: only whoever goes about in it has moved. */
    public void borne(final Scene other) {
        scene = other;
    }

    /** It is {@code other}, in which things have moved, so many {@code seconds} after what it was. */
    public void moved(final Scene other, final double seconds) {
        before = scene;
        ticked = seconds;
        become(other);
    }

    /** From now on a figure is taken to be {@code share} of its full size. */
    public void sized(final double share) {
        scale = share;
    }

    private Solidly solid(final Path path) {
        return standing.computeIfAbsent(path.toString(), name -> new Solidly(scene.standing(path), GRIPS));
    }

    private List<Solidly> solids(final Bounds where) {
        return scene.solids(new Place(where), 0).stream().map(this::solid).toList();
    }

    private List<Solidly> standing(final Collection<String> names) {
        return names.stream().map(standing::get).toList();
    }

    @Override
    public long changed() {
        return changed;
    }

    @Override
    public Spot going(final Walkable on, final Spot spot) {
        if (before == scene || !(on instanceof Solidly solidly)
                || !before.things().containsKey(solidly.solid().path().thing())
                || !scene.things().containsKey(solidly.solid().path().thing())) {
            return new Spot(0, 0, 0);
        }
        final Path path = solidly.solid().path();
        return spot.minus(before.frame(path).outward(scene.frame(path).inward(spot))).times(1 / ticked);
    }

    @Override
    public double scale() {
        return scale;
    }

    @Override
    public double wide() {
        return WIDE * scale;
    }

    @Override
    public double tall() {
        return TALL * scale;
    }

    @Override
    public Bounds figure(final Spot feet) {
        return new Bounds(feet.minus(new Spot(wide() / 2, 0, wide() / 2)),
                feet.plus(new Spot(wide() / 2, tall(), wide() / 2)));
    }

    @Override
    public List<Walkable> surfaces() {
        return ground;
    }

    @Override
    public SortedSet<String> named(final Bounds where) {
        return names(solids(where));
    }

    private SortedSet<String> names(final List<Solidly> solids) {
        return new TreeSet<>(solids.stream().map(Solidly::provider).toList());
    }

    @Override
    public List<Walkable> within(final SortedSet<String> names) {
        return List.copyOf(standing(names));
    }

    @Override
    public List<Solidly> solids(final SortedSet<String> names) {
        return standing(names);
    }

    @Override
    public Rooms.Near around(final Bounds perimeter) {
        final List<Solidly> solids = solids(perimeter);
        return new Rooms.Near(solids.size(), names(solids), solids.size(),
                box -> solids.stream().noneMatch(solid -> solid.solid().meets(box)));
    }

    @Override
    public double clear(final Spot from, final Spot to) {
        final Bounds round = new Bounds(from, from).and(new Bounds(to, to));
        final Spot more = new Spot(ROOM, ROOM, ROOM);
        return solids(new Bounds(round.least().minus(more), round.most().plus(more))).stream()
                .mapToDouble(solid -> solid.solid().clear(from, to, ROOM)).min().orElse(1);
    }

    @Override
    public SortedSet<String> barring(final Bounds figure) {
        return names(solids(figure).stream().filter(solid -> solid.solid().meets(figure)).toList());
    }
}
