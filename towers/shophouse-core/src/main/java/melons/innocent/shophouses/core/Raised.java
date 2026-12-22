package melons.innocent.shophouses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Glue;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A row of shop houses as the structure it is raised of and nothing else, in its own frame: across along the street,
 * up, and along from its front, which faces the street, to its back; its middle on the ground at its plan's middle. A
 * floor at every level, right across but where a unit under it is said to be open, a strip of it left over each wall's
 * line as a beam; a wall at each end, storey by storey; on each line between two bays a shear wall in
 * the segments said, the same through every storey; under an arcade a pier at each line's front and a beam between;
 * and a parapet round the roof; and its own fronts and back windows ({@link Openings}), the front of each unit a tenant
 * fits out left out. It is drawn fronting the least along, and stands turned half round, fronting the most along as
 * everything is made.
 */
record Raised(Bays bays, Finish finish, Walls walls, Open open, Taken taken) {

    private static final double PARAPET = 100;
    /** How deep the beam over an arcade is, and how wide a pier. */
    private static final double BEAM = 70;

    /** Its faces: the pieces it is raised of. */
    Faces faces() {
        return new Faces(pieces().stream().map(piece -> new Panel(bays.stood(piece.box()), piece.cover())).toList());
    }

    private Skeleton frame() {
        return bays.frame();
    }

    private List<Panel> pieces() {
        final List<Panel> all = new ArrayList<>();
        final double wide = frame().wide();
        final double deep = frame().deep();
        for (int level = 0; level < frame().levels().size(); level++) {
            floor(all, level);
        }
        for (int storey = 0; storey < frame().storeys(); storey++) {
            final double low = frame().levels().get(storey);
            final double high = frame().levels().get(storey + 1) - Bays.SLAB;
            walls(all, low, high, bays.face(storey));
        }
        final Openings openings = new Openings(bays, outside(), taken);
        all.addAll(openings.fronts());
        all.addAll(openings.backs());
        if (bays.back() > 0) {
            final double under = frame().levels().get(1) - Bays.SLAB;
            all.add(of(outside(), -wide, wide, under - BEAM, under, -deep, -deep + RowBearsOf.PIER));
        }
        all.addAll(parapet());
        return all;
    }

    /** The floor whose top is level {@code level}: whole, or left out over each open unit of the storey under it. */
    private void floor(final List<Panel> all, final int level) {
        final double wide = frame().wide();
        final double deep = frame().deep();
        final double top = frame().levels().get(level);
        final List<Bounds> holes = open.cells().stream().filter(cell -> level > 0 && cell.storey() == level - 1
                && level < frame().storeys()).map(cell -> bays.room(cell.bay(), cell.storey()))
                .sorted(Comparator.comparingDouble(room -> room.least().across())).toList();
        if (holes.isEmpty()) {
            // the lowest is what it is joined to its groundwork by
            all.add(of(concrete(), -wide, wide, top - (level == 0 ? new Glue().thick() : Bays.SLAB), top, -deep, deep));
            return;
        }
        final double front = holes.getFirst().least().along();
        slab(all, -wide, wide, top, -deep, front);
        slab(all, -wide, wide, top, bays.backWall(), deep);
        double from = -wide;
        for (final Bounds hole : holes) {
            slab(all, from, hole.least().across(), top, front, bays.backWall());
            from = hole.most().across();
        }
        slab(all, from, wide, top, front, bays.backWall());
    }

    /** A piece of floor so far each way under {@code top}, where it is more than nothing each way. */
    private void slab(final List<Panel> all, final double x0, final double x1, final double top, final double z0,
                      final double z1) {
        if (x1 > x0 && z1 > z0) {
            all.add(of(concrete(), x0, x1, top - Bays.SLAB, top, z0, z1));
        }
    }

    /** The walls of one storey: the two ends finished as the outside is, the segments between left as cast. */
    private void walls(final List<Panel> all, final double low, final double high, final double face) {
        final double wide = frame().wide();
        final double deep = frame().deep();
        for (final double line : frame().across()) {
            final double from = Math.clamp(line - Bays.WALL / 2, -wide, wide - Bays.WALL);
            if (Math.abs(line) == wide) {
                all.add(of(outside(), from, from + Bays.WALL, low, high, face, deep));
            } else {
                walls.spans(bays.face(0), bays.backWall()).forEach(span -> all.add(of(concrete(), from,
                        from + Bays.WALL, low, high, span.from(), span.to())));
            }
            if (low == 0 && bays.back() > 0) {
                final double pier = Math.clamp(line - RowBearsOf.PIER / 2, -wide, wide - RowBearsOf.PIER);
                all.add(of(outside(), pier, pier + RowBearsOf.PIER, low, high, -deep, -deep + RowBearsOf.PIER));
            }
        }
    }

    private List<Panel> parapet() {
        final double wide = frame().wide();
        final double deep = frame().deep();
        final double top = frame().levels().getLast();
        return List.of(of(outside(), -wide, wide, top, top + PARAPET, -deep, -deep + Bays.WALL),
                of(outside(), -wide, wide, top, top + PARAPET, deep - Bays.WALL, deep),
                of(outside(), -wide, -wide + Bays.WALL, top, top + PARAPET, -deep + Bays.WALL, deep - Bays.WALL),
                of(outside(), wide - Bays.WALL, wide, top, top + PARAPET, -deep + Bays.WALL, deep - Bays.WALL));
    }

    private Panel of(final Cover cover, final double x0, final double x1, final double y0, final double y1,
                     final double z0, final double z1) {
        return new Panel(new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)), new Spot(
                Math.max(x0, x1), Math.max(y0, y1), Math.max(z0, z1))), cover);
    }

    private Cover concrete() {
        return new Cover(new Materials.Concrete());
    }

    /** What the outer walls are finished in. */
    private Cover outside() {
        return finish instanceof Finish.Painted painted ? new Cover(new Materials.Render(), painted.red(),
                painted.green(), painted.blue(), false) : new Cover(new Materials.CommonRedBrick());
    }
}
