package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.onfoot.Entered;
import com.example.fxsuite.vulkan.onfoot.Setting;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Cell;
import melons.innocent.core.index.Covering;
import melons.innocent.core.index.Levelled;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moves.Solid;
import melons.innocent.core.subworld.ByParts;
import melons.innocent.core.subworld.Feeding;
import melons.innocent.core.subworld.Inner;
import melons.innocent.core.subworld.Parted;
import melons.innocent.core.subworld.Pieces;
import melons.innocent.core.subworld.Room;
import melons.innocent.core.subworld.Rooms;
import melons.innocent.core.subworld.Topside;
import melons.innocent.core.subworld.Level;
import melons.innocent.core.subworld.Walkable;
import melons.innocent.demos.village.Built;
import melons.innocent.physics.existences.Pairing;
import melons.innocent.physics.existences.SubEngines;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.SortedSet;

/**
 * Melon town in the core's spatial index, stepping by ten: a kilometre, a hundred metres, ten metres and a metre.
 * Every block of flats and every road, a street, a part of the elevated road or a spiral ramp, is entered by a
 * composition of blocks at each level, covered from the pieces it would be in the way as (a wall, a floor, a
 * column, a deck): one or two blocks at the top, more and tighter level by level, the finer ones made only when a
 * question first comes down to that thing. What is asked of it is the index's one question, in the cell of a size
 * that a spot is in, what is there; and what a figure's box meets by the metre blocks, which is as fine as
 * meeting is found here.
 */
final class Indexed implements Setting {

    /** The finest level, a metre; and how a block of flats' name begins. */
    private static final int LEVELS = 3;
    private static final String FLATS = "block ";
    private static final double HAIR = 0.01;
    /** How near a road's pavement a piece's top is, in centimetres, for the piece to be the pavement's own. */
    private static final double PAVED = 30;

    private final Entered entered;
    private final Mesh mesh;
    private final Levelled index;
    private final List<Walkable> surfaces = new ArrayList<>();
    private final Map<String, List<Walkable>> floors = new TreeMap<>();
    private final Map<String, Walkable> tops = new TreeMap<>();
    private final Map<String, Solid> solids = new TreeMap<>();
    private final Map<String, Pieces> pieces = new TreeMap<>();
    /** Each road's pieces but its pavement's, which is said as it truly lies and not by its pieces. */
    private final Map<String, List<Bounds>> undecked = new TreeMap<>();

    /** {@code town} entered, whole things and, where {@code inParts}, their parts. */
    Indexed(final Town town) {
        final List<Inner> things = new ArrayList<>();
        final List<List<Bounds>> designs = new ArrayList<>();
        for (int design = 0; design < town.designs().size(); design++) {
            designs.add(new Boxed(new Built(town.designs().get(design), new Vec3(0, 0, 0), 0).inTheWay()).all());
        }
        for (final Housing.Block stands : town.housing()) {
            things.add(new Flats(FLATS + stands.number(), designs.get(stands.design()), stands.built(), this));
        }
        for (final Roads.Way way : town.roads().ways()) {
            final Boxed boxed = new Boxed(way.built().inTheWay());
            things.add(new Parted(way.name(), way.kind(), boxed.all()));
            // a built thing is set down a little over where it is said to be, and its pavement with it
            final double lift = way.built().placed().clip(new Vec3(0, 0, 0)).shown().y();
            final Swept pavement = new Swept(way.name(), way.kind(), way.section(), way.course(), lift, 1);
            surfaces.add(pavement);
            // a piece whose top is at the pavement where its middle is stands for the pavement, and is no top
            undecked.put(way.name(), boxed.but(piece -> pavement.under((piece.bounds().minX()
                    + piece.bounds().maxX()) / 2, (piece.bounds().minZ() + piece.bounds().maxZ()) / 2,
                    piece.top() + PAVED, 2 * PAVED).isPresent()));
        }
        this.entered = new Entered(things, bound());
        this.index = entered.index();
        this.mesh = index.mesh();
    }

    /** What is in the cell of {@code size} that {@code spot} is in. */
    SortedSet<String> in(final Spot spot, final double size) {
        return index.at(spot, size, new While(true));
    }

    /** The cell of {@code size} that {@code spot} is in, as a box. */
    Bounds cell(final Spot spot, final double size) {
        return mesh.bounds(mesh.cell(mesh.level(size), spot));
    }

    /** The surfaces said outright: the ground, level and without end, and each road's pavement, had of its own
     * section and course. */
    @Override
    public List<Walkable> surfaces() {
        final List<Walkable> all = new ArrayList<>();
        all.add(new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1));
        all.addAll(surfaces);
        return all;
    }

    /** How big a figure is, of its full size; and how wide and how tall that makes it, in centimetres. */
    @Override
    public double scale() {
        return entered.scale();
    }

    @Override
    public double wide() {
        return entered.wide();
    }

    @Override
    public double tall() {
        return entered.tall();
    }

    /** From now on a figure is taken to be {@code share} of its full size. */
    void sized(final double share) {
        entered.sized(share);
    }

    /** The box round a figure whose feet are at {@code feet}: as wide and deep as its shoulders, as tall as it is. */
    @Override
    public Bounds figure(final Spot feet) {
        return entered.figure(feet);
    }

    /** Every cell of {@code size} that {@code box} reaches into, each as a box. */
    List<Bounds> cells(final Bounds box, final double size) {
        final int level = mesh.level(size);
        final Cell least = mesh.cell(level, box.least());
        final Cell most = mesh.cell(level, box.most());
        final List<Bounds> cells = new ArrayList<>();
        for (long a = least.across(); a <= most.across(); a++) {
            for (long u = least.up(); u <= most.up(); u++) {
                for (long l = least.along(); l <= most.along(); l++) {
                    cells.add(mesh.bounds(new Cell(level, a, u, l)));
                }
            }
        }
        return cells;
    }

    /** What has a block of {@code size} anywhere in {@code box}. */
    SortedSet<String> in(final Bounds box, final double size) {
        return index.within(box, mesh.level(size), new While(true));
    }


    /**
     * What is bound to which pair of kinds: every sub-world, a building or a road, feeds every engine, one that
     * flies and one that walks alike, by their own pieces, so a figure goes through any opening it fits, comes
     * down to within a hand of a deck, and walks on it kept in by its parapets. With {@code -Dtown.fine=false}
     * nothing is bound, and every sub-world is fed by its plain blocks.
     */
    private Map<Pairing.Pair, Feeding<Room>> bound() {
        if (!Boolean.parseBoolean(System.getProperty("town.fine", "true"))) {
            return Map.of();
        }
        return Map.of(new Pairing.Pair(new SubWorlds.GenericSubWorld(), new SubEngines.GenericSubEngine()),
                new ByParts());
    }

    @Override
    public SortedSet<String> named(final Bounds where) {
        return entered.named(where);
    }

    /** The ground, and the pavement of each road named: a town has many roads, and all but a few are far off. */
    @Override
    public List<Walkable> surfaces(final SortedSet<String> names) {
        return surfaces().stream().filter(surface -> entered.world(surface.provider()).isEmpty()
                || names.contains(surface.provider())).toList();
    }

    /** What there is to stand on of each thing named: a block of flats' floors, and the tops of its pieces. */
    @Override
    public List<Walkable> within(final SortedSet<String> names) {
        final List<Walkable> all = new ArrayList<>(floors(names));
        all.addAll(tops(names));
        return all;
    }

    /** The floors of each block of flats among {@code names}, read the first time that block is come to. */
    private List<Walkable> floors(final SortedSet<String> names) {
        final List<Walkable> all = new ArrayList<>();
        for (final String name : names) {
            if (entered.world(name).orElse(null) instanceof Flats flats) {
                all.addAll(floors.computeIfAbsent(name, block -> new Storeys().of(block, flats.design(),
                        boxes -> moved(boxes, flats.built()))));
            }
        }
        return all;
    }

    /**
     * What there is to stand on of each sub-world among {@code names}, worked out from its own pieces the first
     * time it is come to. An elevated road's deck is left out of it: its deck is a slope, which its pieces only
     * stand for in steps, and is said apart as it truly lies.
     */
    private List<Walkable> tops(final SortedSet<String> names) {
        final List<Walkable> all = new ArrayList<>();
        for (final String name : names) {
            final Inner world = entered.world(name).orElse(null);
            if (world != null) {
                all.add(tops.computeIfAbsent(name, thing -> new Topside(thing + ": a top of its pieces",
                        world.kind(), undecked.containsKey(thing) ? new Pieces(undecked.get(thing)) : pieces(world),
                        1)));
            }
        }
        return all;
    }

    /** A thing's pieces in an index of their own, made once for whoever asks: a block of flats has many. */
    private Pieces pieces(final Inner world) {
        return pieces.computeIfAbsent(world.name(), name -> new Pieces(world.parts()));
    }

    /** Each thing named as it stands in a walker's way: a road with its pavement as it truly lies. */
    @Override
    public List<Solid> solids(final SortedSet<String> names) {
        final List<Solid> all = new ArrayList<>();
        for (final String name : names) {
            entered.world(name).ifPresent(world -> all.add(solids.computeIfAbsent(name,
                    thing -> new Solid(pieces(world), surfaces.stream()
                            .filter(surface -> surface.provider().equals(thing)).findFirst()))));
        }
        return all;
    }

    /** What is within {@code perimeter}, found once for a tick: by the ten-metre mesh, the metre mesh, then finely. */
    @Override
    public Rooms.Near around(final Bounds perimeter) {
        return entered.around(perimeter);
    }

    /** The sub-worlds that leave no room for the box {@code figure}: what a figure on its jets is kept out of. */
    @Override
    public SortedSet<String> barring(final Bounds figure) {
        return entered.barring(figure);
    }

    /** What the box {@code figure} meets, by the blocks things have at the finest level, a metre. */
    SortedSet<String> met(final Bounds figure) {
        // a hair within the box, so what it only touches the face of is not met
        final Spot hair = new Spot(HAIR, HAIR, HAIR);
        return index.within(new Bounds(figure.least().plus(hair), figure.most().minus(hair)), LEVELS,
                new While(true));
    }

    /** How many things are entered, and how many of them have had their metre blocks made. */
    String said() {
        return index.things() + " things entered by their blocks; " + index.made(2) + " made to ten metres and "
                + index.made(LEVELS) + " to a metre, as questions came down to them; " + entered.worlds()
                + " are sub-worlds, " + entered.made() + " with their room made";
    }

    /**
     * A block of flats as the index sees it: its design's parts, turned and moved to where it stands only when its
     * blocks at a fineness are first asked for, and covered there as any thing is.
     *
     * @param name   what it is called
     * @param design the boxes round its design's parts, in the design's own frame
     * @param built  where it stands, and how turned
     * @param town   the town's index, which turns and moves a design's boxes
     */
    private record Flats(String name, List<Bounds> design, Built built, Indexed town) implements Inner {

        @Override
        public SubWorlds.BlockOfFlats kind() {
            return new SubWorlds.BlockOfFlats();
        }

        @Override
        public List<Bounds> parts() {
            return town.moved(design, built);
        }

        @Override
        public List<Bounds> blocks(final double size) {
            return new Covering(town.moved(design, built), size).blocks();
        }
    }

    /** The box round each of a design's {@code boxes} once it is turned and moved to where {@code built} stands. */
    List<Bounds> moved(final List<Bounds> boxes, final Built built) {
        // the design's boxes are already lifted as a built thing is, so only turned and moved here
        final Mat4 placed = new Mat4(built.stands()).times(
                new Turned(new Vec3(0, 1, 0), built.turned()).matrix());
        final List<Bounds> moved = new ArrayList<>();
        for (final Bounds box : boxes) {
            double x0 = Double.POSITIVE_INFINITY;
            double x1 = Double.NEGATIVE_INFINITY;
            double z0 = Double.POSITIVE_INFINITY;
            double z1 = Double.NEGATIVE_INFINITY;
            for (final double across : new double[] {box.least().across(), box.most().across()}) {
                for (final double along : new double[] {box.least().along(), box.most().along()}) {
                    final Vec3 at = placed.clip(new Vec3(across, 0, along)).shown();
                    x0 = Math.min(x0, at.x());
                    x1 = Math.max(x1, at.x());
                    z0 = Math.min(z0, at.z());
                    z1 = Math.max(z1, at.z());
                }
            }
            moved.add(new Bounds(new Spot(x0, box.least().up(), z0), new Spot(x1, box.most().up(), z1)));
        }
        return moved;
    }
}
