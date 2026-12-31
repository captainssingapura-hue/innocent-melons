package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.form.Packed;
import com.example.fxsuite.vulkan.layout.Layout;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.lwjgl.vulkan.KHRAccelerationStructure.*;
import static org.lwjgl.vulkan.KHRRayTracingPositionFetch.VK_BUILD_ACCELERATION_STRUCTURE_ALLOW_DATA_ACCESS_KHR;
import org.lwjgl.vulkan.VkAccelerationStructureGeometryKHR;

import static org.lwjgl.vulkan.VK13.*;

/**
 * A mesh sent to the card, once: its points' bytes and its corners', there to be drawn from as often as wanted, and
 * the layout its points were packed by. On a card that answers rays its triangles are kept as well for a ray to be
 * asked of, built once here, so that it can stand in a frame ({@link Standing}): as one group, or in the groups of its
 * corners it is said to be in, in order, so a ray says which it met. Closed, it is gone from the card.
 *
 * <p>One that bends is sent to be sent again: its points are kept where Java reaches them and are filled again
 * whole, as often as it is posed, its corners never; and its triangles for rays are fitted again to them each time.
 * A frame is waited for before the next is begun, so nothing reads its points while they are filled; if frames are
 * ever let overlap, it wants a copy of its points for each frame in flight.
 */
public final class Sent implements AutoCloseable {

    /** Which of a point's fields says where it is: what a ray meets. */
    private static final String POINT = "point";

    private final Layout layout;
    private final Bytes points;
    private final Bytes corners;
    private final int count;
    private final Optional<Structured> solid;
    private final List<Part> groups;
    private final Optional<Recording> bends;
    /** What it keeps for the rule its points are worked out by on the card, where they are. */
    private final Optional<Posed> posed;
    private final int many;

    Sent(final Reach reach, final Recording recording, final Packed mesh) {
        this(reach, recording, mesh, true);
    }

    /**
     * The same; where not {@code standing}, its triangles are not kept for rays, so it stands in the way of none
     * and is spared what keeping them costs: for what is too far off for its shadow to matter.
     */
    Sent(final Reach reach, final Recording recording, final Packed mesh, final boolean standing) {
        this(reach, recording, mesh, standing, List.of());
    }

    /**
     * The same, its triangles kept for rays in {@code groups}, each so many of its corners, which together are all
     * of them in order; none said, and it is one group.
     */
    Sent(final Reach reach, final Recording recording, final Packed mesh, final boolean standing,
         final List<Part> groups) {
        this(reach, recording, mesh, standing, groups, false);
    }

    /** The same; where {@code bending}, its points are to be filled again as it bends ({@link #bent}). */
    Sent(final Reach reach, final Recording recording, final Packed mesh, final boolean standing,
         final List<Part> groups, final boolean bending) {
        this(reach, recording, mesh, standing, groups, bending, Optional.empty());
    }

    /**
     * A mesh whose points the card works out by {@code by}, with {@code more} said of each point besides, the rule
     * told {@code telling} bytes each time: its points are drawn from the card's own memory, and never filled by
     * Java again.
     */
    Sent(final Reach reach, final Recording recording, final Packed mesh, final Working by, final ByteBuffer more,
         final int telling) {
        this(reach, recording, mesh, true, List.of(), true, Optional.of(points -> new Posed(reach, recording, by,
                mesh.points(), more, telling, points)));
    }

    private Sent(final Reach reach, final Recording recording, final Packed mesh, final boolean standing,
                 final List<Part> groups, final boolean bending, final Optional<Function<Bytes, Posed>> worked) {
        this.many = mesh.mesh().points().size();
        this.bends = bending ? Optional.of(recording) : Optional.empty();
        this.layout = mesh.layout();
        this.count = mesh.mesh().corners().size();
        this.groups = groups.isEmpty() ? List.of(new Part(0, count)) : List.copyOf(groups);
        int next = 0;
        for (final Part group : this.groups) {
            next = group.from() == next ? next + group.many() : -1;
        }
        if (next != count) {
            throw new IllegalArgumentException("its groups are " + this.groups + ", and it has " + count + " corners");
        }
        // read where they are by what builds the triangles for rays, on a card that answers them
        final boolean kept = reach.rays() && standing;
        final int read = kept ? VK_BUFFER_USAGE_ACCELERATION_STRUCTURE_BUILD_INPUT_READ_ONLY_BIT_KHR
                | VK_BUFFER_USAGE_SHADER_DEVICE_ADDRESS_BIT : 0;
        // in the card's own memory, which is far the faster to draw from; or, asked for, where Java reaches them
        final boolean carded = !"host".equals(System.getProperty("vulkan.meshes", "card"));
        this.points = held(reach, recording, "a mesh's points", mesh.points(),
                VK_BUFFER_USAGE_VERTEX_BUFFER_BIT | read | (worked.isPresent() ? VK_BUFFER_USAGE_STORAGE_BUFFER_BIT
                        : 0), worked.isPresent() || carded && !bending);
        this.corners = held(reach, recording, "a mesh's corners", mesh.corners(),
                VK_BUFFER_USAGE_INDEX_BUFFER_BIT | read, carded);
        this.solid = kept ? Optional.of(solid(reach, recording, mesh.mesh().points().size()))
                : Optional.empty();
        this.posed = worked.map(made -> made.apply(points));
    }

    /** How many points it has. */
    int many() {
        return many;
    }

    /** Its rule, which is {@code rule}, told {@code bytes} for the next time it is run. */
    void told(final Working rule, final ByteBuffer bytes) {
        posed.orElseThrow(() -> new IllegalStateException("a mesh's points are worked out on the card only if it "
                + "was sent to be")).told(rule, bytes);
    }

    /** What its rule reads, bound. */
    Kept<Of.Bound> worked() {
        return posed.orElseThrow().bound();
    }

    /** Its triangles for rays fitted again to its points as they now are, by {@code strokes}. */
    void refitted(final Strokes strokes) {
        solid.ifPresent(triangles -> triangles.refitted(strokes, groups.stream().mapToInt(group -> group.many() / 3)
                .toArray()));
    }

    /**
     * {@code bytes} kept on the card to be used as {@code use} says: where Java reaches them; or, where
     * {@code carded}, in the card's own memory, filled by way of bytes Java reaches that are let go once copied.
     */
    private Bytes held(final Reach reach, final Recording recording, final String name, final ByteBuffer bytes,
                       final int use, final boolean carded) {
        if (!carded) {
            final Bytes reached = new Bytes(reach, name, bytes.remaining(), use);
            reached.filled(bytes);
            return reached;
        }
        final Bytes staged = new Bytes(reach, name + ", on their way", bytes.remaining(),
                VK_BUFFER_USAGE_TRANSFER_SRC_BIT);
        try {
            staged.filled(bytes);
            final Bytes own = new Bytes(reach, name, bytes.remaining(), use | VK_BUFFER_USAGE_TRANSFER_DST_BIT,
                    VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT);
            recording.begun().copied(staged, own);
            recording.sent();
            return own;
        } finally {
            staged.close();
        }
    }

    /**
     * Its triangles kept for rays, built and done: of {@code many} points, three corners to a triangle, a group of
     * the structure to each of its groups, read from where that group's corners begin.
     */
    private Structured solid(final Reach reach, final Recording recording, final int many) {
        final long pointsAt = points.address() + layout.packedAt(POINT);
        final int each = layout.packedBytes();
        final int[] triangles = groups.stream().mapToInt(group -> group.many() / 3).toArray();
        final List<Consumer<VkAccelerationStructureGeometryKHR>> read = new ArrayList<>();
        for (final Part group : groups) {
            final long cornersAt = corners.address() + (long) group.from() * Integer.BYTES;
            read.add(of -> {
                of.geometryType(VK_GEOMETRY_TYPE_TRIANGLES_KHR);
                of.geometry().triangles().sType$Default().vertexFormat(VK_FORMAT_R32G32B32_SFLOAT)
                        .vertexStride(each).maxVertex(many - 1).indexType(VK_INDEX_TYPE_UINT32);
                of.geometry().triangles().vertexData().deviceAddress(pointsAt);
                of.geometry().triangles().indexData().deviceAddress(cornersAt);
            });
        }
        // one that bends is built quickly and so that it can be fitted again, and keeps what it is worked out with
        final int how = bends.isPresent() ? VK_BUILD_ACCELERATION_STRUCTURE_PREFER_FAST_BUILD_BIT_KHR
                | VK_BUILD_ACCELERATION_STRUCTURE_ALLOW_UPDATE_BIT_KHR
                : VK_BUILD_ACCELERATION_STRUCTURE_PREFER_FAST_TRACE_BIT_KHR;
        final Structured made = new Structured(reach, "a mesh's triangles",
                VK_ACCELERATION_STRUCTURE_TYPE_BOTTOM_LEVEL_KHR,
                how | VK_BUILD_ACCELERATION_STRUCTURE_ALLOW_DATA_ACCESS_KHR, triangles, read);
        made.built(recording.begun(), triangles);
        recording.sent();
        if (bends.isEmpty()) {
            made.settled();
        }
        return made;
    }

    /**
     * Bent: its points filled again with {@code posed}, as many bytes as it was sent with and laid out the same,
     * and its triangles for rays fitted again to them, done before this comes back. Between frames, never while one
     * is drawn. Only one sent to bend takes it.
     */
    public void bent(final ByteBuffer posed) {
        final Recording recording = bends.filter(any -> this.posed.isEmpty()).orElseThrow(
                () -> new IllegalStateException("a mesh sent once is not bent, nor one the card works out: it is "
                        + "sent to bend, or sent again"));
        points.filled(posed);
        if (solid.isPresent()) {
            solid.get().refitted(recording.begun(), groups.stream().mapToInt(group -> group.many() / 3).toArray());
            recording.sent();
        }
    }

    /** How its points are laid out. */
    public Layout layout() {
        return layout;
    }

    /** How many groups a ray tells its triangles apart by: one, unless it was sent in several. */
    int groups() {
        return groups.size();
    }

    /** How many corners it has: three to a triangle. */
    public int count() {
        return count;
    }

    Bytes points() {
        return points;
    }

    Bytes corners() {
        return corners;
    }

    /** Its triangles as they are kept for rays, on a card that answers them. */
    Optional<Structured> solid() {
        return solid;
    }

    @Override
    public void close() {
        posed.ifPresent(Posed::close);
        solid.ifPresent(Structured::close);
        corners.close();
        points.close();
    }
}
