package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * The things of a frame as they are gathered to be kept for rays: each a mesh and where it stands, taken from what
 * the thing is told when it is drawn. Written out, each is as Vulkan reads one piece of the frame: where it stands,
 * row by row; that any ray may meet it, from either side; and where on the card its mesh's triangles are kept. And
 * a table of what each group of each thing's triangles answers a ray that meets it: a colour and a glow to a group,
 * each three colours of eight bits, the groups of one thing one after another; what Vulkan keeps with each thing
 * for whoever asks of it is where in the table its groups begin. Copies of one thing share their groups.
 */
final class Gathered {

    /** How many bytes one thing is written in, and one group of the table. */
    static final int EACH = 64;
    static final int ENTRY = 2 * Integer.BYTES;
    private static final int ROWS = 3;
    private static final int ACROSS = 4;
    /** Met by every ray, in the last byte of its fourth number. */
    private static final int ANY_RAY = 0xff << 24;
    /** Met from either side: Vulkan's own flag for it, in the last byte of its fifth number. */
    private static final int EITHER_SIDE = 1 << 24;
    /** The most a thing's first group may be: twenty-four bits. */
    private static final int MOST = (1 << 24) - 1;

    /** Some things written out as Vulkan reads them, one after another: {@code count} of them. */
    private record Run(ByteBuffer written, int count) {
    }

    /** Three colours, each from nothing to one, kept to eight bits each in twenty-four: red highest. */
    record Eight() {

        int of(final double red, final double green, final double blue) {
            return (int) Math.round(Math.clamp(red, 0, 1) * 255) << 16 | (int) Math.round(Math.clamp(green, 0, 1)
                    * 255) << 8 | (int) Math.round(Math.clamp(blue, 0, 1) * 255);
        }
    }

    private final List<Run> all = new ArrayList<>();
    private int count;
    private int[] table = new int[64];
    private int filled;

    /**
     * {@code mesh} added once for each of {@code copies}, each standing where {@code placed} says the whole does,
     * after its copy has taken it there: read as a look laid out by {@code laid} is told. Its groups answer a ray as
     * {@code groups} say, one to each, in order: the colour and glow of the look each is drawn with, each scaled by
     * the colour that group is told.
     */
    void stood(final Laid laid, final Sent mesh, final Filling placed, final List<Filling> copies,
               final List<Answered> groups) {
        stood(laid, mesh, placed, copies, groups, Optional.empty());
    }

    /**
     * The same, {@code whole} being the copies those are all of, if they are: which keeps what they are written as
     * from one gathering to the next, for as long as neither it nor where the whole stands is another.
     */
    void stood(final Laid laid, final Sent mesh, final Filling placed, final List<Filling> copies,
               final List<Answered> groups, final Optional<Copies> kept) {
        if (!placed.layout().equals(laid.draw())) {
            throw new IllegalArgumentException("a thing is told what is laid out as " + laid.draw() + ", not as "
                    + placed.layout());
        }
        if (groups.size() != mesh.groups()) {
            throw new IllegalArgumentException("a thing of " + mesh.groups() + " groups is told how " + groups.size()
                    + " answer");
        }
        final Structured solid = mesh.solid().orElseThrow(() -> new IllegalStateException(
                "the mesh was not kept for rays to be asked of"));
        final double[] whole = matrix(placed.filled(), placed.layout().blockAt(laid.stands()));
        final int first = filled / 2;
        if (first > MOST) {
            throw new IllegalStateException("more groups stand than twenty-four bits can count");
        }
        for (final Answered group : groups) {
            final Filling told = group.told();
            final int at = told.layout().blockAt(group.drawing().laid().tinted());
            final ByteBuffer bytes = told.filled();
            added(tinted(group.drawing().answers(), bytes, at), tinted(group.drawing().glows(), bytes, at));
        }
        final long where = solid.address();
        all.add(new Run(kept.map(copied -> copied.written(whole, where, first, () -> written(whole, copies, where,
                first))).orElseGet(() -> written(whole, copies, where, first)), copies.size()));
        count += copies.size();
    }

    /** Each of {@code copies} written out as Vulkan reads a thing, standing where {@code whole} takes its copy. */
    private ByteBuffer written(final double[] whole, final List<Filling> copies, final long kept, final int first) {
        final ByteBuffer bytes = ByteBuffer.allocate(EACH * copies.size()).order(ByteOrder.LITTLE_ENDIAN);
        for (final Filling copy : copies) {
            final double[] each = matrix(copy.filled(), 0);
            for (int row = 0; row < ROWS; row++) {
                for (int across = 0; across < ACROSS; across++) {
                    double sum = 0;
                    for (int k = 0; k < ACROSS; k++) {
                        sum += whole[row * ACROSS + k] * each[k * ACROSS + across];
                    }
                    bytes.putFloat((float) sum);
                }
            }
            bytes.putInt(ANY_RAY | first).putInt(EITHER_SIDE).putLong(kept);
        }
        return bytes.rewind();
    }

    /** A group's colour and glow added to the table. */
    private void added(final int colour, final int glow) {
        if (filled + 2 > table.length) {
            table = Arrays.copyOf(table, 2 * table.length);
        }
        table[filled++] = colour;
        table[filled++] = glow;
    }

    /**
     * {@code answers}, three colours of eight bits, each scaled by the colour told from {@code at} on in
     * {@code told}; whatever eight bits it keeps over them kept as they are.
     */
    private int tinted(final int answers, final ByteBuffer told, final int at) {
        int all = 0;
        for (int part = 0; part < ROWS; part++) {
            final int own = answers >> 8 * (ROWS - 1 - part) & 0xff;
            final long scaled = Math.round(own * Math.clamp(told.getFloat(at + Float.BYTES * part), 0f, 1f));
            all = all << 8 | (int) scaled;
        }
        return all | answers & 0xff000000;
    }

    /** The matrix told from {@code at} on in {@code told}, a column at a time: as rows, four numbers to a row. */
    private double[] matrix(final ByteBuffer told, final int at) {
        final double[] rows = new double[ACROSS * ACROSS];
        for (int row = 0; row < ACROSS; row++) {
            for (int across = 0; across < ACROSS; across++) {
                rows[row * ACROSS + across] = told.getFloat(at + Float.BYTES * (across * ACROSS + row));
            }
        }
        return rows;
    }

    /** How many things were gathered. */
    int count() {
        return count;
    }

    /** How many groups the table holds. */
    int entries() {
        return filled / 2;
    }

    /**
     * All of them, written out, in room for {@code most}: what is left over is nothing. What Vulkan keeps with each
     * thing for whoever asks of it is where its groups begin in the table.
     */
    ByteBuffer written(final int most) {
        final ByteBuffer bytes = ByteBuffer.allocate(EACH * most).order(ByteOrder.LITTLE_ENDIAN);
        for (final Run run : all) {
            bytes.put(run.written().duplicate().rewind());
        }
        return bytes.rewind();
    }

    /** The table, written out, in room for {@code most} groups: each its colour and then its glow. */
    ByteBuffer table(final int most) {
        final ByteBuffer bytes = ByteBuffer.allocate(ENTRY * most).order(ByteOrder.LITTLE_ENDIAN);
        bytes.asIntBuffer().put(table, 0, filled);
        return bytes.rewind();
    }
}
