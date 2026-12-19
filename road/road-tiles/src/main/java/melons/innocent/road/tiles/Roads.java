package melons.innocent.road.tiles;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.defaults.Lookup;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A network's roads, laid out and parted into stretches, found by where they are; each stretch made into a piece when
 * it is asked for, the same every time, from any thread.
 */
public final class Roads {

    /** How long a stretch is, and how far apart its rows are, at most, in centimetres. */
    static final double LONG = 5_000;
    static final double ROWS = 500;
    /** How far round a stretch its box goes. */
    private static final double ROUND = 800;
    /** How high a road's surface is over what it is laid on. */
    static final double PAVED = 5;
    /** How far from where it joins another a road may come out, in centimetres. */
    private static final double ASTRAY = 10;
    /** How near a fork a road has a row, before it and after it: there its edge steps in or out by a lane. */
    static final double STEP = 1;

    private final Layout layout;
    private final Furnished furnished;
    private final Beside beside;
    private final Easing easing;
    private final Narrowing narrowing;
    private final Signs signs;
    private final Map<String, List<Fork>> forks;
    private final Map<String, List<double[]>> tunnels = new HashMap<>();
    private final Map<Key, List<Stretch>> tiles = new HashMap<>();
    private final Map<Key, List<Plate>> plates = new HashMap<>();

    /** The roads of {@code layout}, between which nothing is to be wrong: it is not for what builds them to mend. */
    public Roads(final Layout layout) {
        this(layout, new Furnishing());
    }

    /** The same, with what is said of the things along them. */
    public Roads(final Layout layout, final Furnishing furnishing) {
        sound(layout);
        this.layout = layout;
        this.furnished = new Furnished(new Lookup(layout.network(), layout.standards()), furnishing);
        this.beside = new Beside(layout);
        this.easing = new Easing(layout);
        this.narrowing = new Narrowing(layout);
        this.signs = new Signs(layout);
        this.forks = layout.network().forks().stream().collect(Collectors.groupingBy(Fork::road));
        layout.network().roads().forEach(road -> tunnels.put(road.name(), road.carried().stream().filter(carried ->
                carried.carrier() instanceof Carrier.Tunnel).map(carried -> new double[] {carried.from(), carried.to()})
                .toList()));
        layout.lines().values().forEach(this::parted);
        layout.network().junctions().stream().map(junction -> new Plate(new Area(layout, junction))).forEach(plate ->
                plates.computeIfAbsent(new Key(plate.area().junction().x(), plate.area().junction().z()), key ->
                        new ArrayList<>()).add(plate));
        signs.kept(new Standing(this)::clear);
    }

    /** Refuses {@code layout} if its specification leaves anything between its roads to be decided here. */
    private void sound(final Layout layout) {
        final List<String> wrong = Stream.of(new Soundness(layout.standards()).faults(layout.network()).stream()
                .map(Fault::said), layout.joined().stream().filter(joined -> joined.off() > ASTRAY).map(joined ->
                joined.road() + " ends " + Math.round(joined.off()) + " cm from where it joins "
                        + joined.fork().road()), layout.arrived().stream().filter(one -> one.off() > ASTRAY
                        || Math.abs(one.over()) > ASTRAY).map(one -> one.road() + " ends " + Math.round(one.off())
                                + " cm from its mouth at " + one.junction() + ", and " + Math.round(one.over())
                                + " cm over it")).flatMap(said -> said).toList();
        if (!wrong.isEmpty()) {
            throw new IllegalArgumentException("not to be built as it is said: " + String.join("; ", wrong));
        }
    }

    /** The layout they are of. */
    public Layout layout() {
        return layout;
    }

    /** The tiles any road crosses, or a junction is in. */
    public List<Key> tiles() {
        return Stream.concat(tiles.keySet().stream(), plates.keySet().stream()).distinct().toList();
    }

    /** Every junction. */
    public List<Plate> plates() {
        return plates.values().stream().flatMap(List::stream).toList();
    }

    /** The junctions whose middles are in {@code tile}. */
    public List<Plate> plates(final Key tile) {
        return plates.getOrDefault(tile, List.of());
    }

    /** The junctions any of which is within {@code reach} of a place. */
    public List<Plate> plates(final double x, final double z, final double reach) {
        return plates.values().stream().flatMap(List::stream).filter(plate -> plate.box().from(x, z) <= reach)
                .toList();
    }

    /** The signs whose feet are in {@code tile}; and those within {@code reach} of a place. */
    public List<Sign> signs(final Key tile) {
        return signs.in(tile);
    }

    public List<Sign> signs(final double x, final double z, final double reach) {
        return signs.near(x, z, reach);
    }

    /** The stretches whose middles are in {@code tile}. */
    public List<Stretch> in(final Key tile) {
        return tiles.getOrDefault(tile, List.of());
    }

    /** The stretches any of which is within {@code reach} of a place, the nearest first. */
    public List<Stretch> near(final double x, final double z, final double reach) {
        // a stretch may reach out of its tile by as much as it is long
        final int tilesOff = (int) Math.ceil((reach + LONG) / Key.SIDE);
        final Key here = new Key(x, z);
        final List<Stretch> near = new ArrayList<>();
        for (int i = -tilesOff; i <= tilesOff; i++) {
            for (int j = -tilesOff; j <= tilesOff; j++) {
                in(new Key(here.across() + i, here.along() + j)).stream().filter(stretch -> stretch.box().from(x, z)
                        <= reach).forEach(near::add);
            }
        }
        near.sort(Comparator.comparingDouble(stretch -> stretch.box().from(x, z)));
        return near;
    }

    /** {@code stretch} made. */
    public Piece piece(final Stretch stretch) {
        final int rows = (int) Math.max(1, Math.ceil((stretch.to() - stretch.from()) / ROWS - 1e-9));
        final SortedSet<Double> places = new TreeSet<>();
        for (int k = 0; k <= rows; k++) {
            places.add(stretch.from() + (stretch.to() - stretch.from()) * k / rows);
        }
        forks.getOrDefault(stretch.road(), List.of()).stream().map(Fork::at).filter(at -> at - STEP > stretch.from()
                && at + STEP < stretch.to()).forEach(at -> {
                    places.add(at - STEP);
                    places.add(at + STEP);
                });
        tunnels.get(stretch.road()).stream().flatMapToDouble(Arrays::stream).filter(at -> at > stretch.from()
                && at < stretch.to()).forEach(places::add);
        return new Piece(stretch, places.stream().map(s -> row(stretch.road(), s)).toList());
    }

    /** {@code stretch} made, with every other road's piece it may share ground with. */
    public Shared shared(final Stretch stretch) {
        final Stretch.Box box = stretch.box();
        return new Shared(piece(stretch), near((box.x0() + box.x1()) / 2, (box.z0() + box.z1()) / 2, LONG).stream()
                .filter(other -> !other.road().equals(stretch.road()) && other.box().over(box)).map(this::piece)
                .toList());
    }

    /** The barriers along {@code shared}: wherever no other road goes on from its edge. */
    public List<Barrier> barriers(final Shared shared) {
        return new Barriers(shared, furnished, beside).barriers();
    }

    /** The things along them. */
    public Furnished furnished() {
        return furnished;
    }

    /** The ground along {@code shared} that it has between it and the other way, as it is laid. */
    public List<Padded> paddings(final Shared shared) {
        return new Paddings(shared, new Facing(this, shared.piece(), furnished.inner(shared.piece().stretch().road())),
                furnished).padded();
    }

    /** The mouths of tunnels along {@code shared}. */
    public List<Portal> portals(final Shared shared) {
        return new Boxed(this, shared.piece()).portals();
    }

    /** {@code road} straight across, {@code s} along it. */
    public Row row(final String road, final double s) {
        final Alignment line = layout.lines().get(road);
        final Pose at = line.at(s);
        final double heading = Math.toRadians(at.heading());
        final double wider = easing.wider(road, Side.LEFT, s) - narrowing.left(road, s);
        final double in = narrowing.right(road, s) - easing.wider(road, Side.RIGHT, s);
        final Row.Way right = new Row.Way(StrictMath.cos(heading), -StrictMath.sin(heading));
        return new Row(s, at.x(), at.z(), at.up() + PAVED, right,
                -line.road().edge(Side.LEFT, s) - wider, line.road().edge(Side.RIGHT, s) - in,
                roofed(road, s, at.up()), new LaneLines(line).at(s, wider, in));
    }

    /** Whether {@code road} goes on in a tunnel {@code s} along it: where it is said to, and is deep enough. */
    private boolean roofed(final String road, final double s, final double up) {
        return up < -Shared.INSIDE - Shared.ROOF / 2 && tunnels.get(road).stream().anyMatch(tunnel -> s >= tunnel[0]
                && s < tunnel[1]);
    }

    /** Where another road runs beside, in one carriageway. */
    Beside beside() {
        return beside;
    }

    private void parted(final Alignment line) {
        final String road = line.road().road().name();
        final double length = line.road().length();
        final int parts = (int) Math.max(1, Math.ceil(length / LONG));
        Row before = row(road, 0);
        for (int k = 1; k <= parts; k++) {
            final Row middle = row(road, length * (k - 0.5) / parts);
            final Row after = row(road, length * k / parts);
            final Stretch stretch = new Stretch(road, before.s(), after.s(), box(List.of(before, middle, after)));
            tiles.computeIfAbsent(new Key(middle.x(), middle.z()), key -> new ArrayList<>()).add(stretch);
            before = after;
        }
    }

    /** Round {@code rows}, and a little more, for how a road bends between them and for its banks. */
    private Stretch.Box box(final List<Row> rows) {
        double x0 = Double.POSITIVE_INFINITY;
        double z0 = Double.POSITIVE_INFINITY;
        double x1 = Double.NEGATIVE_INFINITY;
        double z1 = Double.NEGATIVE_INFINITY;
        for (final Row row : rows) {
            for (final double u : new double[] {row.left(), row.edge()}) {
                x0 = Math.min(x0, row.x(u));
                z0 = Math.min(z0, row.z(u));
                x1 = Math.max(x1, row.x(u));
                z1 = Math.max(z1, row.z(u));
            }
        }
        return new Stretch.Box(x0 - ROUND, z0 - ROUND, x1 + ROUND, z1 + ROUND);
    }
}
