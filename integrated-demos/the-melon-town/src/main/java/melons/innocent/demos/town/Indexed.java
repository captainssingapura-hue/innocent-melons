package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Volume;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.Mesh;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;
import melons.innocent.demos.village.Built;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;

/**
 * Melon town in the core's spatial index, stepping by ten: a kilometre, a hundred metres, ten metres and a metre.
 * Every block of flats, every stretch of street and every part of the elevated road is entered whole, by the box
 * round it, and again part by part, a part being one of the pieces it would be in the way as (a wall, a floor, a
 * column, a deck), each by its own box and each at the level its size calls for. What is asked of it is the
 * index's one question: in the cell of a size that a spot is in, what is there.
 */
final class Indexed {

    /** The levels: a kilometre at the top and three steps of ten under it, the finest a metre. */
    private static final double TOP = 100_000;
    private static final int LEVELS = 3;
    private static final int STEP = 10;

    private final Mesh mesh = new Mesh(TOP, LEVELS, STEP);
    private final Index index = new Index(mesh);
    private int wholes;
    private int parts;

    /** {@code town} entered, whole things and, where {@code inParts}, their parts. */
    Indexed(final Town town, final boolean inParts) {
        final List<List<Bounds>> designs = new ArrayList<>();
        for (int design = 0; design < town.designs().size(); design++) {
            designs.add(boxes(new Built(town.designs().get(design), new Vec3(0, 0, 0), 0).inTheWay()));
        }
        for (int block = 0; block < town.housing().size(); block++) {
            final Housing.Block stands = town.housing().get(block);
            entered("block " + (block + 1), moved(designs.get(stands.design()), stands.built()), inParts);
        }
        final List<Built> streets = town.roads().streets();
        for (int street = 0; street < streets.size(); street++) {
            entered("street " + (street + 1), boxes(streets.get(street).inTheWay()), inParts);
        }
        final List<Built> elevated = town.roads().elevatedRoad();
        for (int piece = 0; piece < elevated.size(); piece++) {
            entered("elevated road " + (piece + 1), boxes(elevated.get(piece).inTheWay()), inParts);
        }
    }

    /** What is in the cell of {@code size} that {@code spot} is in. */
    SortedSet<String> in(final Spot spot, final double size) {
        return index.at(spot, size, new While(true));
    }

    /** The cell of {@code size} that {@code spot} is in, as a box. */
    Bounds cell(final Spot spot, final double size) {
        return mesh.bounds(mesh.cell(mesh.level(size), spot));
    }

    /** How many whole things are entered, how many parts, and how many cells are kept for them. */
    String said() {
        return wholes + " things entered whole and " + parts + " parts, in " + index.kept() + " cells";
    }

    private void entered(final String name, final List<Bounds> boxes, final boolean inParts) {
        if (boxes.isEmpty()) {
            return;
        }
        Bounds whole = boxes.get(0);
        for (final Bounds box : boxes) {
            whole = whole.and(box);
        }
        index.entered(name, whole);
        wholes++;
        for (int part = 0; inParts && boxes.size() > 1 && part < boxes.size(); part++) {
            index.entered(name + " part " + (part + 1), boxes.get(part));
            parts++;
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
    private List<Bounds> moved(final List<Bounds> boxes, final Built built) {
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
