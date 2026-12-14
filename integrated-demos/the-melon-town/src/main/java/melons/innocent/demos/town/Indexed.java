package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Volume;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Blocked;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Cell;
import melons.innocent.core.index.Covering;
import melons.innocent.core.index.Levelled;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.subworld.ByBlocks;
import melons.innocent.core.subworld.ByParts;
import melons.innocent.core.subworld.Feeding;
import melons.innocent.core.subworld.Inner;
import melons.innocent.core.subworld.Paired;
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
 * Every block of flats, every stretch of street and every part of the elevated road is entered by a composition of
 * blocks at each level, covered from the pieces it would be in the way as (a wall, a floor, a column, a deck): one
 * or two blocks at the top, more and tighter level by level, the finer ones made only when a question first comes
 * down to that thing. What is asked of it is the index's one question, in the cell of a size that a spot is in,
 * what is there; and what a figure's box meets by the metre blocks, which is as fine as meeting is found here.
 */
final class Indexed {

    /** The levels: a kilometre at the top and three steps of ten under it, the finest a metre. */
    private static final double TOP = 100_000;
    private static final int LEVELS = 3;
    private static final int STEP = 10;

    /** How wide and how tall a figure is taken to be, in centimetres, and how a block of flats' name begins. */
    private static final double WIDE = 64;
    private static final double TALL = 188;
    private static final String FLATS = "block ";
    private static final String ELEVATED = "elevated road ";
    private static final double HAIR = 0.01;
    /** A deck's piece is thinner than this and at least so broad both ways, in centimetres. */
    private static final double DECK = 60;
    private static final double BROAD = 100;

    private final Mesh mesh = new Mesh(TOP, LEVELS, STEP);
    private final Levelled index = new Levelled(mesh);
    private final Map<String, Inner> worlds = new TreeMap<>();
    private final List<Walkable> surfaces = new ArrayList<>();
    private final Map<String, List<Walkable>> floors = new TreeMap<>();
    private final Map<String, Walkable> tops = new TreeMap<>();
    /** How far the elevated road's deck reaches to each side of its middle, parapets left out. */
    private final double elevated;
    private final Rooms rooms;
    /** How big a figure is, of its full size. */
    private double scale = 1;

    /** {@code town} entered, whole things and, where {@code inParts}, their parts. */
    Indexed(final Town town) {
        this.elevated = town.roads().elevated() - Roads.PARAPET;
        final List<List<Bounds>> designs = new ArrayList<>();
        for (int design = 0; design < town.designs().size(); design++) {
            designs.add(boxes(new Built(town.designs().get(design), new Vec3(0, 0, 0), 0).inTheWay()));
        }
        for (int block = 0; block < town.housing().size(); block++) {
            final Housing.Block stands = town.housing().get(block);
            final List<Bounds> design = designs.get(stands.design());
            entered(new Flats(FLATS + (block + 1), design, stands.built(), this));
        }
        final List<Built> streets = town.roads().streets();
        for (int street = 0; street < streets.size(); street++) {
            final List<Bounds> boxes = boxes(streets.get(street).inTheWay());
            entered("street " + (street + 1), boxes);
            surfaces.addAll(new Paved().street("street " + (street + 1), boxes));
        }
        final List<Built> elevated = town.roads().elevatedRoad();
        for (int piece = 0; piece < elevated.size(); piece++) {
            final List<Bounds> boxes = boxes(elevated.get(piece).inTheWay());
            if (!boxes.isEmpty()) {
                entered(new Parted(ELEVATED + (piece + 1), new SubWorlds.GenericElevatedRoad(), boxes));
            }
        }
        this.rooms = new Rooms(index, worlds, new Paired<>(new Pairing(new SubWorlds().tree(),
                new SubEngines().tree()), bound(), new ByBlocks(mesh.size(LEVELS))), new SubEngines.Jetpack());
    }

    /** What is in the cell of {@code size} that {@code spot} is in. */
    SortedSet<String> in(final Spot spot, final double size) {
        return index.at(spot, size, new While(true));
    }

    /** The cell of {@code size} that {@code spot} is in, as a box. */
    Bounds cell(final Spot spot, final double size) {
        return mesh.bounds(mesh.cell(mesh.level(size), spot));
    }

    /** The surfaces there are to walk on: the ground, level and without end, and each street's top. */
    List<Walkable> surfaces() {
        final List<Walkable> all = new ArrayList<>();
        all.add(new Level("the ground", new SubWorlds.GenericOpenGround(), 0, 1));
        all.addAll(surfaces);
        all.addAll(new Paved().elevated(elevated));
        return all;
    }

    /** How big a figure is, of its full size; and how wide and how tall that makes it, in centimetres. */
    double scale() {
        return scale;
    }

    double wide() {
        return WIDE * scale;
    }

    double tall() {
        return TALL * scale;
    }

    /** From now on a figure is taken to be {@code share} of its full size. */
    void sized(final double share) {
        scale = share;
    }

    /** The box round a figure whose feet are at {@code feet}: as wide and deep as its shoulders, as tall as it is. */
    Bounds figure(final Spot feet) {
        final double half = WIDE * scale / 2;
        return new Bounds(feet.minus(new Spot(half, 0, half)), feet.plus(new Spot(half, TALL * scale, half)));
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
     * What is bound to which pair of kinds: buildings and the elevated road feed every engine, one that flies and
     * one that walks alike, by their own pieces, so a figure goes through any opening it fits, comes down to within a
     * hand of a deck, and walks on it kept in by its parapets. With {@code -Dtown.fine=false} nothing is bound, and
     * every sub-world is fed by its plain blocks.
     */
    private Map<Pairing.Pair, Feeding<Room>> bound() {
        if (!Boolean.parseBoolean(System.getProperty("town.fine", "true"))) {
            return Map.of();
        }
        return Map.of(new Pairing.Pair(new SubWorlds.GenericBuilding(), new SubEngines.GenericSubEngine()),
                new ByParts(), new Pairing.Pair(new SubWorlds.GenericElevatedRoad(),
                        new SubEngines.GenericSubEngine()), new ByParts());
    }

    private void entered(final Inner world) {
        worlds.put(world.name(), world);
        index.entered(world);
    }

    /** The floors of each block of flats among {@code names}, read the first time that block is come to. */
    List<Walkable> floors(final SortedSet<String> names) {
        final List<Walkable> all = new ArrayList<>();
        for (final String name : names) {
            if (worlds.get(name) instanceof Flats flats) {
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
    List<Walkable> tops(final SortedSet<String> names) {
        final List<Walkable> all = new ArrayList<>();
        for (final String name : names) {
            final Inner world = worlds.get(name);
            if (world != null) {
                all.add(tops.computeIfAbsent(name, thing -> new Topside(thing + ": a top of its pieces",
                        world.kind(), new Pieces(world instanceof Flats ? world.parts() : undecked(world.parts())),
                        1)));
            }
        }
        return all;
    }

    /** {@code parts} but for the broad thin ones a deck is made of. */
    private List<Bounds> undecked(final List<Bounds> parts) {
        return parts.stream().filter(part -> part.most().up() - part.least().up() >= DECK
                || Math.min(part.most().across() - part.least().across(),
                        part.most().along() - part.least().along()) < BROAD).toList();
    }

    /** What is within {@code perimeter}, found once for a tick: by the ten-metre mesh, the metre mesh, then finely. */
    Rooms.Near around(final Bounds perimeter) {
        return rooms.around(perimeter);
    }

    /** The sub-worlds that leave no room for the box {@code figure}: what a figure on its jets is kept out of. */
    SortedSet<String> barring(final Bounds figure) {
        return rooms.barring(figure);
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
                + index.made(LEVELS) + " to a metre, as questions came down to them; " + worlds.size()
                + " are sub-worlds, " + rooms.made() + " with their room made";
    }

    private void entered(final String name, final List<Bounds> boxes) {
        if (!boxes.isEmpty()) {
            index.entered(new Blocked(name, boxes));
        }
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

    /** The box round each of {@code volumes}, where it is. */
    private List<Bounds> boxes(final List<Volume> volumes) {
        final List<Bounds> boxes = new ArrayList<>();
        for (final Volume volume : volumes) {
            if (volume instanceof Prism prism) {
                final Volume.Bounds flat = prism.bounds();
                boxes.add(new Bounds(new Spot(flat.minX(), prism.bottom(), flat.minZ()),
                        new Spot(flat.maxX(), prism.top(), flat.maxZ())));
            }
        }
        return boxes;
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
