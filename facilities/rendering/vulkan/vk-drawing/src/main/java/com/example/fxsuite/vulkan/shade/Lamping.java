package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Arrays;
import java.util.List;

/**
 * Lights laid out for a shader to find, at a point, those that could reach it without going through all of them:
 * the level ground under them cut into square cells, and to each cell a short list of the lights that reach into
 * it, the strongest there first. Worked out in Java once, whenever the lights change, and written as numbers in
 * fours: what the shader reads ({@link #packed}).
 *
 * <p>The numbers: first two fours, the cells' corner across and along, a cell's side and how many cells across; how
 * many along, how many lights, where the lists begin, and how many numbers a list is. Then four fours to each
 * light: its middle and whether it is a point; its half-edge across and its reach; its half-edge up; its colour.
 * Then each cell's list, its lights by number, nothing left as less than nothing; the cells row by row along.
 */
public record Lamping(List<Lamp> lamps) {

    /** How many lights a cell keeps, at the most. */
    private static final int KEPT = 4;
    /** How many cells there are across or along at the most, and how small one is at the least, in centimetres. */
    private static final int MOST = 128;
    private static final double LEAST = 100;
    private static final int FOUR = 4;
    private static final int HEADER = 2;
    private static final double CLOSE = 10_000;

    public Lamping {
        lamps = List.copyOf(lamps);
    }

    /** How many lights a cell keeps, at the most. */
    public int kept() {
        return KEPT;
    }

    /** The numbers a shader reads, as above. */
    public float[] packed() {
        if (lamps.isEmpty()) {
            return new float[HEADER * FOUR];
        }
        final double[] bounds = bounds();
        final double side = Math.max(LEAST, Math.max(bounds[2] - bounds[0], bounds[3] - bounds[1]) / MOST);
        final int across = (int) Math.ceil((bounds[2] - bounds[0]) / side);
        final int along = (int) Math.ceil((bounds[3] - bounds[1]) / side);
        final int listed = HEADER + FOUR * lamps.size();
        final float[] all = new float[FOUR * (listed + across * along * KEPT / FOUR)];
        Arrays.fill(all, FOUR * listed, all.length, -1);
        all[0] = (float) bounds[0];
        all[1] = (float) bounds[1];
        all[2] = (float) side;
        all[3] = across;
        all[4] = along;
        all[5] = lamps.size();
        all[6] = listed;
        all[7] = KEPT;
        final double[] weights = new double[across * along * KEPT];
        for (int which = 0; which < lamps.size(); which++) {
            written(all, which);
            celled(all, weights, which, new double[] {bounds[0], bounds[1], side, across, along, listed});
        }
        return all;
    }

    /** Light {@code which} written in its four fours. */
    private void written(final float[] all, final int which) {
        final Lamp lamp = lamps.get(which);
        final int at = FOUR * (HEADER + FOUR * which);
        final Vec3[] fours = {lamp.middle(), lamp.across(), lamp.up(), lamp.colour()};
        for (int four = 0; four < FOUR; four++) {
            all[at + FOUR * four] = (float) fours[four].x();
            all[at + FOUR * four + 1] = (float) fours[four].y();
            all[at + FOUR * four + 2] = (float) fours[four].z();
        }
        all[at + FOUR - 1] = lamp.point() ? 1 : 0;
        all[at + 2 * FOUR - 1] = (float) lamp.reach();
    }

    /**
     * Light {@code which} put in the list of each cell it reaches into, in its place by how much it gives the cell,
     * the weakest falling off a full list. {@code grid} is the cells' corner across and along, their side, how many
     * across and along, and where their lists begin.
     */
    private void celled(final float[] all, final double[] weights, final int which, final double[] grid) {
        final Lamp lamp = lamps.get(which);
        final double reach = lamp.reach();
        final Vec3 middle = lamp.middle();
        final int first = Math.max(0, (int) Math.floor((middle.x() - reach - grid[0]) / grid[2]));
        final int last = Math.min((int) grid[3] - 1, (int) Math.floor((middle.x() + reach - grid[0]) / grid[2]));
        final int nearest = Math.max(0, (int) Math.floor((middle.z() - reach - grid[1]) / grid[2]));
        final int furthest = Math.min((int) grid[4] - 1, (int) Math.floor((middle.z() + reach - grid[1]) / grid[2]));
        for (int row = nearest; row <= furthest; row++) {
            for (int column = first; column <= last; column++) {
                final double left = grid[0] + column * grid[2];
                final double near = grid[1] + row * grid[2];
                final double dx = Math.max(Math.max(left - middle.x(), middle.x() - left - grid[2]), 0);
                final double dz = Math.max(Math.max(near - middle.z(), middle.z() - near - grid[2]), 0);
                final double far = dx * dx + dz * dz;
                if (far <= reach * reach && !behind(lamp, left, near, grid[2])) {
                    final double weight = lamp.strength() / Math.max(far, Math.max(grid[2] * grid[2] / FOUR, CLOSE));
                    kept(all, weights, (row * (int) grid[3] + column) * KEPT, (int) grid[5] * FOUR, which, weight);
                }
            }
        }
    }

    /** Whether all of a cell, at every height, is behind an oblong light that faces level: none of it lit. */
    private boolean behind(final Lamp lamp, final double left, final double near, final double side) {
        if (lamp.point() || Math.abs(lamp.facing().y()) > 0.1) {
            return false;
        }
        final Vec3 facing = lamp.facing();
        for (int corner = 0; corner < FOUR; corner++) {
            final double x = left + (corner & 1) * side - lamp.middle().x();
            final double z = near + (corner >> 1) * side - lamp.middle().z();
            if (x * facing.x() + z * facing.z() > 0) {
                return false;
            }
        }
        return true;
    }

    /** Light {@code which}, of {@code weight}, put in its place in the list at {@code list}, if it has one there. */
    private void kept(final float[] all, final double[] weights, final int list, final int begun, final int which,
                      final double weight) {
        int place = KEPT;
        while (place > 0 && (all[begun + list + place - 1] < 0 || weights[list + place - 1] < weight)) {
            place--;
        }
        if (place == KEPT) {
            return;
        }
        for (int after = KEPT - 1; after > place; after--) {
            all[begun + list + after] = all[begun + list + after - 1];
            weights[list + after] = weights[list + after - 1];
        }
        all[begun + list + place] = which;
        weights[list + place] = weight;
    }

    /** The least and most across and along any light reaches, in centimetres. */
    private double[] bounds() {
        final double[] bounds = {Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (final Lamp lamp : lamps) {
            bounds[0] = Math.min(bounds[0], lamp.middle().x() - lamp.reach());
            bounds[1] = Math.min(bounds[1], lamp.middle().z() - lamp.reach());
            bounds[2] = Math.max(bounds[2], lamp.middle().x() + lamp.reach());
            bounds[3] = Math.max(bounds[3], lamp.middle().z() + lamp.reach());
        }
        return bounds;
    }
}
