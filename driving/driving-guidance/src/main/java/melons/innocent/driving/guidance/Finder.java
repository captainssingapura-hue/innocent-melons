package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Finds which lane of which road a car is in: of all the lanes there are, the one whose middle is nearest, that goes as
 * the car heads and is as high as it is. Where roads are over one another that is the one it stands on; where they
 * share their ground, as at a fork, every one of them is found, the likeliest first.
 */
public final class Finder {

    /** How far apart places along a lane are at which it is known, in centimetres. */
    private static final double APART = 500;
    /** How large the tiles are that the map is looked through by; and how far from a lane's middle a car is in it. */
    private static final double TILE = 2_000;
    private static final double REACH = 600;
    /** How far over or under the road a car on it may be found. */
    private static final double STANDS = 150;
    /** How much further off a lane seems that goes square across where the car heads: twice as much, the other way. */
    private static final double ACROSS = 150;

    /** The middle of a lane through a section, how far along it each place of it is, and how long the section is. */
    private record Line(String of, String section, Way way, List<Pose> places, double[] gone, double length) {
    }

    /** Of a line, from one place to the next. */
    private record Piece(Line line, int from) {
    }

    private record Tile(long x, long z) implements Scalar {
    }

    /** Somewhere a car may be, and how far that is from where it was looked for, all told. */
    private record Found(Spot spot, double far) {
    }

    private record Through(String section, String comes, String goes) implements Scalar {
    }

    private final MapWorks map;
    private final Map<Tile, List<Piece>> tiles = new HashMap<>();

    public Finder(final MapWorks map) {
        this.map = map;
        map.works().forEach((name, works) -> works.ways().forEach(way -> laid(new Laying(name, works, way).line())));
    }

    /** A lane being told. */
    private final class Laying {

        private final String name;
        private final Works works;
        private final Way way;

        Laying(final String name, final Works works, final Way way) {
            this.name = name;
            this.works = works;
            this.way = way;
        }

        Line line() {
            final List<Pose> places = works.path(way, APART);
            final double[] gone = new double[places.size()];
            for (int k = 1; k < gone.length; k++) {
                // a plain section's places are evenly along its edge, and so it is told: not along a lane, which goes
                // less far round a hairpin than that, or further
                gone[k] = gone[k - 1] + (works instanceof PlainWorks ? 1 : StrictMath.hypot(places.get(k).x() - places
                        .get(k - 1).x(), places.get(k).z() - places.get(k - 1).z()));
            }
            return new Line(map.owned(name).of().name(), name, way, places, gone, works.length(way.comes(), way
                    .goes()));
        }
    }

    private void laid(final Line line) {
        for (int k = 0; k + 1 < line.places().size(); k++) {
            final Pose one = line.places().get(k);
            final Pose other = line.places().get(k + 1);
            for (long x = tile(Math.min(one.x(), other.x()) - REACH); x <= tile(Math.max(one.x(), other.x())
                    + REACH); x++) {
                for (long z = tile(Math.min(one.z(), other.z()) - REACH); z <= tile(Math.max(one.z(), other.z())
                        + REACH); z++) {
                    tiles.computeIfAbsent(new Tile(x, z), none -> new ArrayList<>()).add(new Piece(line, k));
                }
            }
        }
    }

    private long tile(final double at) {
        return (long) Math.floor(at / TILE);
    }

    /** Where {@code fix} likeliest is; nothing, where it is on no road. */
    public Optional<Spot> spot(final Fix fix) {
        return spots(fix).stream().findFirst();
    }

    /**
     * The lane at a place on the map as it is seen from above, whatever its height and whichever way it goes: the one
     * whose middle is nearest, if that is no further than {@code within}.
     */
    public Optional<Spot> picked(final double x, final double z, final double within) {
        Optional<Found> best = Optional.empty();
        for (long across = tile(x - within); across <= tile(x + within); across++) {
            for (long along = tile(z - within); along <= tile(z + within); along++) {
                for (final Piece piece : tiles.getOrDefault(new Tile(across, along), List.of())) {
                    final Optional<Found> found = told(piece, new Fix(x, z, 0, 0));
                    if (found.isPresent() && found.get().spot().off() <= within && (best.isEmpty() || found.get().spot()
                            .off() < best.get().spot().off())) {
                        best = found;
                    }
                }
            }
        }
        return best.map(Found::spot);
    }

    /** Everywhere it may be, the likeliest first: one place for each way there is through a section from end to end. */
    public List<Spot> spots(final Fix fix) {
        final Map<Through, Found> best = new LinkedHashMap<>();
        for (final Piece piece : tiles.getOrDefault(new Tile(tile(fix.x()), tile(fix.z())), List.of())) {
            found(piece, fix).ifPresent(found -> {
                final Way way = found.spot().way();
                best.merge(new Through(found.spot().section(), way.comes(), way.goes()), found, (one, other) -> one
                        .far() <= other.far() ? one : other);
            });
        }
        return best.values().stream().filter(found -> on(found.spot(), fix)).sorted(Comparator.comparingDouble(
                Found::far)).map(Found::spot).toList();
    }

    private Optional<Found> found(final Piece piece, final Fix fix) {
        return told(piece, fix).filter(found -> found.spot().off() <= REACH && Math.abs(found.spot().up() - fix.up())
                <= STANDS);
    }

    /** Where {@code fix} is told from a piece of a lane, however far off. */
    private Optional<Found> told(final Piece piece, final Fix fix) {
        final Line line = piece.line();
        final Pose one = line.places().get(piece.from());
        final Pose other = line.places().get(piece.from() + 1);
        final double dx = other.x() - one.x();
        final double dz = other.z() - one.z();
        final double long2 = dx * dx + dz * dz;
        if (!(long2 > 0)) {
            return Optional.empty();
        }
        final double on = Math.clamp(((fix.x() - one.x()) * dx + (fix.z() - one.z()) * dz) / long2, 0, 1);
        final double off = StrictMath.hypot(fix.x() - one.x() - on * dx, fix.z() - one.z() - on * dz);
        final double up = one.up() + on * (other.up() - one.up());
        final double yaw = StrictMath.toRadians(fix.yaw());
        final double with = (dx * StrictMath.sin(yaw) + dz * StrictMath.cos(yaw)) / Math.sqrt(long2);
        final double[] gone = line.gone();
        final double share = (gone[piece.from()] + on * (gone[piece.from() + 1] - gone[piece.from()]))
                / gone[gone.length - 1];
        return Optional.of(new Found(new Spot(line.of(), line.section(), line.way(), share * line.length(), line
                .length(), off, up, with > 0), off + Math.abs(up - fix.up()) + ACROSS * (1 - with)));
    }

    /** Whether the section is under the car at all, and not only a lane of it near. */
    private boolean on(final Spot spot, final Fix fix) {
        return map.works().get(spot.section()).heights(fix.x(), fix.z()).stream().anyMatch(up -> Math.abs(up - fix.up())
                <= STANDS);
    }
}
