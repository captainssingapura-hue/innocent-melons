package melons.innocent.shophouses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * A row of shop houses as the pieces it is raised of, in its own frame: across along the street, up, and along
 * from its front, which faces the street, to its back; its middle on the ground at its plan's middle. A floor at
 * every level, right across; a shear wall on every line between two shops and at each end, storey by storey; a
 * back wall; a shopfront to each shop, back under the floors above where there is an arcade, which then stand on a
 * pier at each wall's end with a beam between; a front to each flat above; and a parapet round the roof. A shop's
 * name, where its board has one, is written on the board. A row that fronts toward the most along is all of this as
 * in a mirror, front for back, its names still reading rightly.
 */
record Raised(Skeleton frame, Arcade arcade, Shopfront front, Upper upper, Finish finish, Signs signs,
              Fronts fronts) {

    static final double WALL = 20;
    static final double SLAB = 20;
    private static final double PARAPET = 100;
    /** How wide a shop's way in is, how high its window, and how deep the beam over an arcade. */
    private static final double DOOR = 110;
    private static final double SHOP = 260;
    private static final double BEAM = 70;
    private static final double PIER = 40;

    /** How far back the shopfronts stand from the row's front. */
    double back() {
        return arcade instanceof Arcade.Walk walk ? walk.deep() : 0;
    }

    /** Its faces: the pieces it is raised of, and its shops' names. */
    Faces faces() {
        final List<Sheet> names = new ArrayList<>();
        final int bays = frame.across().size() - 1;
        if (signs instanceof Signs.Named named) {
            // named from the street's left, which is the other end of a mirrored row
            for (int which = 0; which < Math.min(bays, named.boards().size()); which++) {
                final int bay = mirrored() ? bays - 1 - which : which;
                names.add(new Lettered(named.boards().get(which), board(frame.across().get(bay),
                        frame.across().get(bay + 1)), mirrored()).sheet());
            }
        }
        final List<Panel> pieces = pieces();
        if (!mirrored()) {
            return new Faces(pieces, names);
        }
        return new Faces(pieces.stream().map(piece -> new Panel(mirrored(piece.box()), piece.cover())).toList(),
                names.stream().map(sheet -> new Sheet(sheet.patches().stream().map(patch -> new Patch(
                        patch.corners().stream().map(this::mirrored).toList(), patch.facings().stream().map(
                                this::mirrored).toList())).toList(), sheet.cover())).toList());
    }

    private boolean mirrored() {
        return fronts instanceof Fronts.TowardMore;
    }

    private Bounds mirrored(final Bounds box) {
        return new Bounds(new Spot(box.least().across(), box.least().up(), -box.most().along()), new Spot(
                box.most().across(), box.most().up(), -box.least().along()));
    }

    private Spot mirrored(final Spot spot) {
        return new Spot(spot.across(), spot.up(), -spot.along());
    }

    private List<Panel> pieces() {
        final List<Panel> all = new ArrayList<>();
        final double wide = frame.wide();
        final double deep = frame.deep();
        for (final double top : frame.levels()) {
            all.add(of(concrete(), -wide, wide, top - SLAB, top, -deep, deep));
        }
        for (int storey = 0; storey < frame.storeys(); storey++) {
            final double low = frame.levels().get(storey);
            final double high = frame.levels().get(storey + 1) - SLAB;
            final double face = storey == 0 ? -deep + back() : -deep;
            walls(all, low, high, face);
            all.add(of(outside(), -wide, wide, low, high, deep - WALL, deep));
            for (int bay = 0; bay + 1 < frame.across().size(); bay++) {
                final double from = frame.across().get(bay);
                final double to = frame.across().get(bay + 1);
                all.addAll(storey == 0 ? shop(bay, from, to, high, face) : flat(from, to, low, high));
            }
        }
        if (back() > 0) {
            final double under = frame.levels().get(1) - SLAB;
            all.add(of(outside(), -wide, wide, under - BEAM, under, -deep, -deep + PIER));
        }
        all.addAll(parapet());
        return all;
    }

    /** The shear walls of one storey: the two ends finished as the outside is, those between left as cast. */
    private void walls(final List<Panel> all, final double low, final double high, final double face) {
        final double wide = frame.wide();
        final double deep = frame.deep();
        for (final double line : frame.across()) {
            final boolean end = Math.abs(line) == wide;
            final double from = Math.clamp(line - WALL / 2, -wide, wide - WALL);
            all.add(end ? of(outside(), from, from + WALL, low, high, face, deep)
                    : of(concrete(), from, from + WALL, low, high, face + WALL, deep - WALL));
            if (low == 0 && back() > 0) {
                final double pier = Math.clamp(line - PIER / 2, -wide, wide - PIER);
                all.add(of(outside(), pier, pier + PIER, low, high, -deep, -deep + PIER));
            }
        }
    }

    /** One shop's front: the wall over its window with its board, and its window beside its way in, or its shutter. */
    private List<Panel> shop(final int bay, final double from, final double to, final double high,
                             final double at) {
        final List<Panel> all = new ArrayList<>(List.of(of(outside(), from, to, SHOP, high, at, at + WALL)));
        if (front instanceof Shopfront.Glazed) {
            all.add(of(glass(), from + WALL / 2 + DOOR, to, 0, SHOP, at + 6, at + 10));
            all.add(of(steel(), from + WALL / 2 + DOOR - 6, from + WALL / 2 + DOOR, 0, SHOP, at, at + WALL));
        } else {
            all.add(of(steel(), from, to, 0, SHOP, at + 4, at + 10));
        }
        if (!(signs instanceof Signs.None)) {
            all.add(new Panel(board(from, to), board(bay)));
        }
        return all;
    }

    /** Where a shop's board is: on the beam before an arcade, else on the wall over its window. */
    private Bounds board(final double from, final double to) {
        final double high = frame.levels().get(1) - SLAB;
        final double at = -frame.deep() + back();
        return back() > 0 ? box(from + 25, to - 25, high - BEAM + 8, high - 8, -frame.deep() - 6, -frame.deep())
                : box(from + 25, to - 25, SHOP + 15, high - 15, at - 8, at);
    }

    /** One flat's front: the wall round its window, or round its door with a balcony before it. */
    private List<Panel> flat(final double from, final double to, final double low, final double high) {
        final double at = -frame.deep();
        final boolean balcony = upper instanceof Upper.Balconies;
        final double half = (to - from) * (balcony ? 0.3 : 0.275);
        final double middle = (from + to) / 2;
        final double sill = balcony ? low : low + 90;
        final double head = Math.min(high - 20, low + (balcony ? 220 : 230));
        final List<Panel> all = new ArrayList<>(List.of(of(outside(), from, to, head, high, at, at + WALL),
                of(outside(), from, middle - half, sill, head, at, at + WALL),
                of(outside(), middle + half, to, sill, head, at, at + WALL),
                of(glass(), middle - half, middle + half, sill, head, at + 8, at + 12)));
        if (balcony) {
            final double out = at - 110;
            all.add(of(concrete(), from + 30, to - 30, low - SLAB, low, out, at));
            all.add(of(steel(), from + 30, to - 30, low, low + 100, out, out + 4));
            all.add(of(steel(), from + 30, from + 34, low, low + 100, out + 4, at));
            all.add(of(steel(), to - 34, to - 30, low, low + 100, out + 4, at));
        } else {
            all.add(of(outside(), from, to, low, sill, at, at + WALL));
        }
        return all;
    }

    private List<Panel> parapet() {
        final double wide = frame.wide();
        final double deep = frame.deep();
        final double top = frame.levels().getLast();
        return List.of(of(outside(), -wide, wide, top, top + PARAPET, -deep, -deep + WALL),
                of(outside(), -wide, wide, top, top + PARAPET, deep - WALL, deep),
                of(outside(), -wide, -wide + WALL, top, top + PARAPET, -deep + WALL, deep - WALL),
                of(outside(), wide - WALL, wide, top, top + PARAPET, -deep + WALL, deep - WALL));
    }

    private Panel of(final Cover cover, final double x0, final double x1, final double y0, final double y1,
                     final double z0, final double z1) {
        return new Panel(box(x0, x1, y0, y1, z0, z1), cover);
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)), new Spot(
                Math.max(x0, x1), Math.max(y0, y1), Math.max(z0, z1)));
    }

    private Cover concrete() {
        return new Cover(new Materials.Concrete());
    }

    private Cover steel() {
        return new Cover(new Materials.BrushedSteel());
    }

    private Cover glass() {
        return new Cover(new Materials.Glass(), 1, 1, 1, true);
    }

    /** What the outer walls are finished in. */
    private Cover outside() {
        return finish instanceof Finish.Painted painted ? new Cover(new Materials.Render(), painted.red(),
                painted.green(), painted.blue(), false) : new Cover(new Materials.CommonRedBrick());
    }

    /** A shop's board, each shop along the row in the next of a few colours. */
    private Cover board(final int bay) {
        final int bays = frame.across().size() - 1;
        final int which = mirrored() ? bays - 1 - bay : bay;
        if (signs instanceof Signs.Named named && which < named.boards().size()) {
            final Signs.Board one = named.boards().get(which);
            return new Cover(new Materials.GlossPaint(), one.red(), one.green(), one.blue(), false);
        }
        final double[][] colours = {{0.72, 0.12, 0.10}, {0.10, 0.30, 0.55}, {0.95, 0.80, 0.25}, {0.12, 0.42, 0.25},
            {0.90, 0.90, 0.86}, {0.15, 0.15, 0.17}};
        final double[] one = colours[(bay * 5 + frame.across().size()) % colours.length];
        return new Cover(new Materials.GlossPaint(), one[0], one[1], one[2], false);
    }
}
