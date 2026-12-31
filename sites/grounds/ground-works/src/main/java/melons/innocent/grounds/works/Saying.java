package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.scene.Underfoot;
import melons.innocent.grounds.core.Trodden;
import melons.innocent.grounds.walk.HousesInScene;
import melons.innocent.grounds.walk.Stacked;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Whether all on a base says what it is made of, and says of itself what is seen: for whoever checks a map. The land,
 * its trees and its stand-in houses are too many to go through one by one; the land is looked at beside what is laid.
 */
public record Saying(Composed composed) {

    /** How far over a spot, and under it, whoever stands there may have what they stand on. */
    private static final double OVER = 30;
    private static final double UNDER = 60;
    /** How far beside what is laid the land is looked at, in centimetres. */
    private static final double BESIDE = 900;
    /** Two tops nearer each other than this are not told apart. */
    private static final double SAME = 2;
    /** Laid and land nearer each other than this lie in one another, and either may be what is seen. */
    private static final double TIE = 0.1;
    /** How far round a spot the same is to be seen, for it not to be on the edge of two things. */
    private static final double EDGE = 1;
    /**
     * So many times the scene is made afresh while all of it is gone through: it keeps what it has worked out of
     * whatever it was asked about, and of every solid on a large base at once that is more than there is room for.
     */
    private static final int AFRESH = 8;
    private static final Set<String> MANY = Set.of(Stacked.LAND, HousesInScene.NAME);

    /**
     * Every solid of it that has a top to stand on and says nothing of what that is made of, by its name. A top that
     * something else is over is none: a tunnel's crown is in the ground, and a bank's is under its road.
     */
    public List<String> nothing() {
        final Set<String> trees = composed.sited().land().trees().keySet();
        final List<String> names = composed.scene().things().keySet().stream().filter(name -> !MANY.contains(name)
                && !trees.contains(name)).toList();
        return IntStream.range(0, AFRESH).boxed().flatMap(part -> {
            final Scene scene = composed.scene();
            return part(names.size(), part).mapToObj(names::get).flatMap(name -> solids(scene, new Path(name)))
                    .flatMap(path -> silent(scene, path).stream());
        }).toList();
    }

    /** One part of so many, of as many as there are times the scene is made afresh: those next to each other. */
    private IntStream part(final int many, final int part) {
        return IntStream.range(many * part / AFRESH, many * (part + 1) / AFRESH);
    }

    private Stream<Path> solids(final Scene scene, final Path path) {
        final Umbrella one = scene.umbrella(path);
        return one.form().isPresent() ? Stream.of(path) : one.parts(one.bounds()).stream().flatMap(part -> solids(scene,
                path.down(part)));
    }

    private Optional<String> silent(final Scene scene, final Path path) {
        final Standing standing = scene.standing(path);
        final Spot middle = standing.round().middle();
        final Optional<Standing.Top> top = standing.top(middle.across(), middle.along(), standing.round().most().up()
                + 1, standing.round().size() + 2);
        final double land = composed.sited().relief().high(middle.across(), middle.along());
        return top.map(one -> new Spot(middle.across(), one.high(), middle.along())).filter(spot -> spot.up() >= land
                - SAME && scene.madeOf(path, spot).isEmpty() && new Underfoot(scene).at(spot).filter(on -> on.path()
                        .equals(path)).isPresent()).map(spot -> path + " at " + spot + ", " + (spot.up() - land)
                                + " over the land");
    }

    /**
     * Where what is said is not what is seen, of so {@code many} spots: on what is laid along it, spread evenly over
     * all of that, and beside each of them. A spot on the very edge of two things is passed over, one where two lie in
     * one another, and one where what is met is not as high as what is seen: that is no matter of what any is made of.
     */
    public List<String> otherwise(final int many) {
        final Drawn drawn = new Drawn(composed.stretches());
        final Trodden land = new Trodden(composed.sited().relief().finer(composed.sited().relief().fine()));
        final int every = Math.max(1, drawn.all().size() / many);
        return IntStream.range(0, AFRESH).boxed().flatMap(part -> {
            final Underfoot underfoot = new Underfoot(composed.scene());
            return part(drawn.all().size() / every, part).mapToObj(k -> drawn.all().get(k * every)).flatMap(one ->
                    Stream.of(one.middle(), beside(one.middle(), BESIDE), beside(one.middle(), -BESIDE)).flatMap(
                            spot -> otherwise(one.of(), spot, drawn, underfoot, land).stream()));
        }).toList();
    }

    /** A spot of the land so far beside another. */
    private Spot beside(final Spot spot, final double far) {
        final double across = spot.across() + far;
        return new Spot(across, composed.sited().relief().high(across, spot.along()), spot.along());
    }

    private Optional<String> otherwise(final String by, final Spot spot, final Drawn drawn, final Underfoot underfoot,
                                       final Trodden land) {
        final Optional<Drawn.Seen> seen = seen(spot, drawn, land);
        final Optional<Underfoot.On> on = underfoot.at(spot).filter(one -> seen.isPresent() && Math.abs(one.spot().up()
                - seen.get().high()) < SAME);
        if (on.isEmpty() || tie(spot, drawn) || on.get().of().equals(seen.map(Drawn.Seen::of)) || edge(spot, seen,
                drawn, land)) {
            return Optional.empty();
        }
        return Optional.of(String.format("by %s at %s: %s is said by %s, and %s seen", by, spot, on.get().of().map(
                Node::name).orElse("nothing"), on.get().path(), seen.get().of().name()));
    }

    /** What is seen there, looked straight down on: whatever is laid, or the land where that is over it. */
    private Optional<Drawn.Seen> seen(final Spot spot, final Drawn drawn, final Trodden land) {
        final double ground = composed.sited().relief().high(spot.across(), spot.along());
        return drawn.down(spot, OVER, UNDER).filter(one -> one.high() > ground || ground > spot.up() + OVER).or(() ->
                land.at(spot.across(), spot.along()).map(cover -> new Drawn.Seen(ground, cover.trodden())));
    }

    private boolean tie(final Spot spot, final Drawn drawn) {
        final double ground = composed.sited().relief().high(spot.across(), spot.along());
        return drawn.down(spot, OVER, UNDER).filter(one -> Math.abs(one.high() - ground) < TIE).isPresent();
    }

    private boolean edge(final Spot spot, final Optional<Drawn.Seen> seen, final Drawn drawn, final Trodden land) {
        return Stream.of(new Spot(EDGE, 0, 0), new Spot(-EDGE, 0, 0), new Spot(0, 0, EDGE), new Spot(0, 0, -EDGE))
                .anyMatch(way -> !seen(spot.plus(way), drawn, land).map(Drawn.Seen::of).equals(seen.map(
                        Drawn.Seen::of)));
    }
}
