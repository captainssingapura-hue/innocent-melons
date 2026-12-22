package melons.innocent.shophouses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A row's own fronts and its back windows, as a row is drawn, fronting the least along. Every unit has the row's own
 * front unless a tenant fits it out: on the ground a shopfront, its way in open at the street's left of it, a steel jamb
 * beside it and a pane of glass to the next wall, the wall over them; over the ground a wall with a window in its
 * middle. The back wall has a window to each bay on every storey whatever is let, being the row's own.
 *
 * @param bays    where its bays and storeys lie
 * @param outside what its outer walls are finished in
 * @param taken   which units a tenant fits out, whose fronts it leaves out
 */
record Openings(Bays bays, Cover outside, Taken taken) {

    /** How wide a shop's way in is, how high its window, and how thick its jamb. */
    private static final double DOOR = 110;
    private static final double SHOP = 260;
    private static final double JAMB = 6;
    /** How much of a bay a window takes each side of its middle, and its sill and head over the floor. */
    private static final double HALF = 0.275;
    private static final double SILL = 90;
    private static final double HEAD = 230;
    /** How far under the floor over it a window's head is at the highest, and where a pane stands in a wall. */
    private static final double UNDER = 20;
    private static final double PANE = 8;
    private static final double GLASS = 4;

    /** The fronts of every unit not taken. */
    List<Panel> fronts() {
        final List<Panel> all = new ArrayList<>();
        for (int storey = 0; storey < bays.frame().storeys(); storey++) {
            for (int bay = 0; bay < bays.count(); bay++) {
                if (!taken.takes(bay, storey)) {
                    all.addAll(storey == 0 ? shop(bay) : flat(bay, storey));
                }
            }
        }
        return all;
    }

    /** The back wall of every storey, with a window to each bay. */
    List<Panel> backs() {
        final List<Panel> all = new ArrayList<>();
        final double wide = bays.frame().wide();
        final double at = bays.backWall();
        final double deep = bays.frame().deep();
        for (int storey = 0; storey < bays.frame().storeys(); storey++) {
            final double low = low(storey);
            final double high = high(storey);
            final double sill = low + SILL;
            final double head = Math.min(high - UNDER, low + HEAD);
            all.add(of(outside, -wide, wide, bays.frame().levels().get(storey), sill, at, deep));
            all.add(of(outside, -wide, wide, head, high, at, deep));
            double from = -wide;
            for (int bay = 0; bay < bays.count(); bay++) {
                final double middle = (bays.left(bay) + bays.right(bay)) / 2;
                final double half = (bays.right(bay) - bays.left(bay)) * HALF;
                all.add(of(outside, from, middle - half, sill, head, at, deep));
                all.add(of(glass(), middle - half, middle + half, sill, head, at + PANE, at + PANE + GLASS));
                from = middle + half;
            }
            all.add(of(outside, from, wide, sill, head, at, deep));
        }
        return all;
    }

    /** A shop's own front: its way in at its left, a jamb, a pane to the next wall, and the wall over them. */
    private List<Panel> shop(final int bay) {
        final double from = bays.left(bay);
        final double to = bays.right(bay);
        final double at = bays.face(0);
        final double low = low(0);
        final double high = high(0);
        final double top = Math.min(high - UNDER, low + SHOP);
        final double jamb = from + DOOR;
        return List.of(of(outside, from, to, top, high, at, at + Bays.WALL),
                of(steel(), jamb, jamb + JAMB, low, top, at, at + Bays.WALL),
                of(glass(), jamb + JAMB, to, low, top, at + PANE, at + PANE + GLASS));
    }

    /** A flat's own front: a wall with a window in its middle. */
    private List<Panel> flat(final int bay, final int storey) {
        final double from = bays.left(bay);
        final double to = bays.right(bay);
        final double at = bays.face(storey);
        final double low = low(storey);
        final double high = high(storey);
        final double middle = (from + to) / 2;
        final double half = (to - from) * HALF;
        final double sill = low + SILL;
        final double head = Math.min(high - UNDER, low + HEAD);
        return List.of(of(outside, from, to, low, sill, at, at + Bays.WALL),
                of(outside, from, to, head, high, at, at + Bays.WALL),
                of(outside, from, middle - half, sill, head, at, at + Bays.WALL),
                of(outside, middle + half, to, sill, head, at, at + Bays.WALL),
                of(glass(), middle - half, middle + half, sill, head, at + PANE, at + PANE + GLASS));
    }

    /** Where a storey's floor is. */
    private double low(final int storey) {
        return bays.frame().levels().get(storey);
    }

    /** Where the underside of the floor over a storey is. */
    private double high(final int storey) {
        return bays.frame().levels().get(storey + 1) - Bays.SLAB;
    }

    private Panel of(final Cover cover, final double x0, final double x1, final double y0, final double y1,
                     final double z0, final double z1) {
        return new Panel(new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)), new Spot(
                Math.max(x0, x1), Math.max(y0, y1), Math.max(z0, z1))), cover);
    }

    private Cover glass() {
        return new Cover(new Materials.Glass(), 1, 1, 1, true);
    }

    private Cover steel() {
        return new Cover(new Materials.BrushedSteel());
    }
}
