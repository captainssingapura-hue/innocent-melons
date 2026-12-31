package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.space.Mat4;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/**
 * A mesh that bends: a mesh as it stands at rest, and what each of its points follows. Posed, each point is where its
 * bones would take it, weighed by how much it follows each, and faces as they would turn it; where on its surface it
 * is stays as it was, so a pattern does not slide over what bends. A pose is a matrix a bone: how the bone stands
 * now, against how it stood when the mesh was bound to it.
 *
 * <p>It asks no card: it is what any other way of bending the same mesh is held to. Its bytes are packed as
 * {@link Packed} packs them, and are written again into the same bytes each time, so nothing is made for a pose.
 */
public final class Bending {

    private static final String POINT = "point";
    private static final String FACING = "facing";
    private static final int WAYS = 3;
    private static final int ROW = 4;

    private final Packed rest;
    private final int bones;
    private final float[] at;
    private final float[] faces;
    private final int[] by;
    private final float[] share;
    private final ByteBuffer bytes;

    /** {@code mesh}, packed as {@code layout} says a point is, each point following what {@code follows} says. */
    public Bending(final Layout layout, final Mesh mesh, final List<Follows> follows) {
        final int many = mesh.points().size();
        if (follows.size() != many) {
            throw new IllegalArgumentException("a mesh of " + many + " points is not bound by " + follows.size());
        }
        this.rest = new Packed(layout, mesh);
        this.at = new float[WAYS * many];
        this.faces = new float[WAYS * many];
        this.by = new int[Follows.MOST * many];
        this.share = new float[Follows.MOST * many];
        int highest = 0;
        for (int point = 0; point < many; point++) {
            put(at, point, mesh.points().get(point).x(), mesh.points().get(point).y(), mesh.points().get(point).z());
            put(faces, point, mesh.facings().get(point).x(), mesh.facings().get(point).y(),
                    mesh.facings().get(point).z());
            final Follows its = follows.get(point);
            for (int which = 0; which < its.bones().size(); which++) {
                by[Follows.MOST * point + which] = its.bones().get(which);
                share[Follows.MOST * point + which] = its.shares().get(which).floatValue();
                highest = Math.max(highest, its.bones().get(which));
            }
        }
        this.bones = highest + 1;
        final ByteBuffer packed = rest.points();
        this.bytes = ByteBuffer.allocate(packed.remaining()).order(ByteOrder.LITTLE_ENDIAN);
        this.bytes.put(packed).rewind();
    }

    private void put(final float[] into, final int point, final double x, final double y, final double z) {
        into[WAYS * point] = (float) x;
        into[WAYS * point + 1] = (float) y;
        into[WAYS * point + 2] = (float) z;
    }

    /** The mesh as it stands at rest, packed: what is sent to begin with, and what says its corners. */
    public Packed rest() {
        return rest;
    }

    /** How many bones a pose of it has: one more than the highest any point follows. */
    public int bones() {
        return bones;
    }

    /**
     * Its points' bytes in {@code pose}, a matrix a bone, from the first. They are the same bytes each time, written
     * again: to be used before the next pose is asked for.
     */
    public ByteBuffer bent(final List<Mat4> pose) {
        if (pose.size() < bones) {
            throw new IllegalArgumentException("its points follow " + bones + " bones, and the pose has "
                    + pose.size());
        }
        final float[] rows = rows(pose);
        final int each = rest.layout().packedBytes();
        final int pointAt = rest.layout().packedAt(POINT);
        final int facingAt = rest.layout().packedAt(FACING);
        final float[] moved = new float[WAYS];
        final float[] turned = new float[WAYS];
        for (int point = 0; point < at.length / WAYS; point++) {
            posed(rows, point, moved, turned);
            final double long2 = Math.sqrt(turned[0] * turned[0] + turned[1] * turned[1] + turned[2] * turned[2]);
            final float unit = long2 > 0 ? (float) (1 / long2) : 0;
            for (int way = 0; way < WAYS; way++) {
                bytes.putFloat(each * point + pointAt + Float.BYTES * way, moved[way]);
                bytes.putFloat(each * point + facingAt + Float.BYTES * way, turned[way] * unit);
            }
        }
        return bytes.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN).rewind();
    }

    /** Where {@code point} is taken and how its facing is turned, each bone's part of it added up. */
    private void posed(final float[] rows, final int point, final float[] moved, final float[] turned) {
        final float x = at[WAYS * point];
        final float y = at[WAYS * point + 1];
        final float z = at[WAYS * point + 2];
        final float fx = faces[WAYS * point];
        final float fy = faces[WAYS * point + 1];
        final float fz = faces[WAYS * point + 2];
        for (int way = 0; way < WAYS; way++) {
            moved[way] = 0;
            turned[way] = 0;
        }
        for (int which = 0; which < Follows.MOST; which++) {
            final float much = share[Follows.MOST * point + which];
            if (much == 0) {
                continue;
            }
            final int bone = WAYS * ROW * by[Follows.MOST * point + which];
            for (int way = 0; way < WAYS; way++) {
                final int row = bone + ROW * way;
                moved[way] += much * (rows[row] * x + rows[row + 1] * y + rows[row + 2] * z + rows[row + 3]);
                turned[way] += much * (rows[row] * fx + rows[row + 1] * fy + rows[row + 2] * fz);
            }
        }
    }

    /** The first three rows of each bone's matrix, one after another. */
    /**
     * What each point follows, for a card that bends the mesh itself: eight numbers a point, the four bones it
     * follows and then its share of each, nothing where it follows fewer.
     */
    public ByteBuffer followed() {
        final ByteBuffer all = ByteBuffer.allocate(2 * Follows.MOST * Float.BYTES * by.length / Follows.MOST)
                .order(ByteOrder.LITTLE_ENDIAN);
        for (int point = 0; point < by.length / Follows.MOST; point++) {
            for (int which = 0; which < Follows.MOST; which++) {
                all.putFloat(by[Follows.MOST * point + which]);
            }
            for (int which = 0; which < Follows.MOST; which++) {
                all.putFloat(share[Follows.MOST * point + which]);
            }
        }
        return all.flip().asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
    }

    /** How many bytes a pose is, as a card that bends the mesh is told it ({@link #rows}). */
    public int told() {
        return WAYS * ROW * Float.BYTES * bones;
    }

    /** {@code pose} as a card that bends the mesh is told it: twelve numbers a bone, its matrix's first three rows. */
    public ByteBuffer told(final List<Mat4> pose) {
        if (pose.size() < bones) {
            throw new IllegalArgumentException("its points follow " + bones + " bones, and the pose has "
                    + pose.size());
        }
        final ByteBuffer all = ByteBuffer.allocate(told()).order(ByteOrder.LITTLE_ENDIAN);
        for (final float number : rows(pose)) {
            all.putFloat(number);
        }
        return all.flip().asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN);
    }

    private float[] rows(final List<Mat4> pose) {
        final float[] rows = new float[WAYS * ROW * bones];
        for (int bone = 0; bone < bones; bone++) {
            for (int way = 0; way < WAYS; way++) {
                for (int column = 0; column < ROW; column++) {
                    rows[WAYS * ROW * bone + ROW * way + column] = (float) pose.get(bone).at(way, column);
                }
            }
        }
        return rows;
    }
}
