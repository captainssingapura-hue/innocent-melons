package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.layout.Layout;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static org.lwjgl.vulkan.VK13.VK_BUFFER_USAGE_VERTEX_BUFFER_BIT;

/**
 * Copies of whatever is drawn with them, kept on the card: each told what takes a mesh from its own frame to where the
 * copy stands and which picture it wears, as {@code copy} lays one out. One draw makes every copy
 * ({@link Pass#draw(Drawing, Sent, Filling, Copies)}), in the order they were filled, so what is seen through is
 * filled the furthest first. Filled afresh as often as wanted, more room made when there are more than there was room
 * for; but filled at most once for each picture drawn, and before anything is drawn with it in that picture, since the
 * card reads them only when the picture is drawn. Closed, they are gone from the card.
 */
public final class Copies implements AutoCloseable {

    private final Reach reach;
    private final Layout copy;
    private Bytes bytes;
    private int most;
    private List<Filling> each = List.of();
    /** Where each stands, in rows, worked out the first time they are gathered for rays since they were filled. */
    private Optional<List<double[]>> rows = Optional.empty();
    /** Whether the copies stand in the way of rays, when what a frame holds is gathered for them. */
    private boolean stand = true;
    /** What all of them were last written as for rays, and what that went by: nothing kept, until first asked. */
    private ByteBuffer written;
    private double[] stoodAs = new double[0];
    private long solid;
    private int group;

    /** Room for {@code most} copies, laid out as {@code copy}, none of them filled yet. */
    Copies(final Reach reach, final Layout copy, final int most) {
        if (copy.fields().stream().anyMatch(field -> copy.packedAt(field.name()) != copy.blockAt(field.name()))) {
            throw new IllegalArgumentException("a copy is laid out packed as a block is, but for what is left over"
                    + " after it: " + copy);
        }
        this.reach = reach;
        this.copy = copy;
        roomFor(Math.max(1, most));
    }

    private void roomFor(final int many) {
        this.most = many;
        this.bytes = new Bytes(reach, "copies of what is drawn", copy.packedBytes() * many,
                VK_BUFFER_USAGE_VERTEX_BUFFER_BIT);
    }

    /** Filled with {@code copies}, in their order, each laid out as a copy is; any laid out otherwise is refused. */
    public Copies filled(final List<Filling> copies) {
        for (final Filling one : copies) {
            if (!one.layout().equals(copy)) {
                throw new IllegalArgumentException("copies are laid out as " + copy + ", not as " + one.layout());
            }
        }
        if (copies.size() > most) {
            bytes.close();
            roomFor(Math.max(copies.size(), 2 * most));
        }
        final ByteBuffer all = ByteBuffer.allocate(copy.packedBytes() * most).order(ByteOrder.LITTLE_ENDIAN);
        // a copy's fields lie in a block as they do packed: its bytes as they are, but for what is left over after them
        copies.forEach(one -> all.put(one.filled().limit(copy.packedBytes())));
        bytes.filled(all.rewind());
        this.each = List.copyOf(copies);
        this.rows = Optional.empty();
        this.written = null;
        return this;
    }

    /**
     * Whether the copies stand in the way of rays, when what a frame holds is gathered for them: they do unless
     * said otherwise. Copies too far off for their shadows to matter are spared being gathered, which is work done
     * for each copy every frame. They are drawn all the same, and on a picture of depths too.
     */
    public Copies standing(final boolean stands) {
        this.stand = stands;
        return this;
    }

    /** Whether the copies stand in the way of rays. */
    /**
     * What all of them are written as for rays, their whole standing as {@code whole} says, their mesh kept at
     * {@code kept} and their groups beginning at {@code first}: as last made by {@code making} if none of those is
     * another and they have not been filled since, else made now and kept. So copies that do not move are worked out
     * once, however many frames they stand in.
     */
    ByteBuffer written(final double[] whole, final long kept, final int first, final Supplier<ByteBuffer> making) {
        if (written == null || kept != solid || first != group || !Arrays.equals(whole, stoodAs)) {
            written = making.get();
            stoodAs = whole.clone();
            solid = kept;
            group = first;
        }
        return written;
    }

    boolean stands() {
        return stand;
    }

    /** How many copies it holds. */
    public int count() {
        return each.size();
    }

    /** Each copy as it was filled: the very same list until they are filled again. */
    public List<Filling> each() {
        return each;
    }

    /** Where each stands, in rows ({@link Rows}): the same until they are filled again, and not to be written to. */
    List<double[]> rows() {
        if (rows.isEmpty()) {
            rows = Optional.of(each.stream().map(one -> new Rows().of(one.filled(), 0)).toList());
        }
        return rows.get();
    }

    /** Where those of them stand that {@code which} says, each by its place among them. */
    List<double[]> rows(final List<Integer> which) {
        return which.stream().map(rows()::get).toList();
    }

    Bytes bytes() {
        return bytes;
    }

    @Override
    public void close() {
        bytes.close();
    }
}
