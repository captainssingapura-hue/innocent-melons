package com.example.fxsuite.vulkan.form;

import com.example.fxsuite.vulkan.layout.Field;
import com.example.fxsuite.vulkan.layout.Kind;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.space.Vec3;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;

/**
 * A mesh as the bytes the card is sent: its points, one after another, each laid out as {@code layout} says; and its
 * corners. A mesh has three things to say of a point: where it is ({@code point}), the way its surface faces there
 * ({@code facing}), and where on the thing's surface it is ({@code on}); and one that knows a second height for each
 * ({@link Levelled}) says that too ({@code lies}). A layout asking anything else of it is refused.
 */
public record Packed(Layout layout, Mesh mesh, List<Double> lies) {

    private static final String POINT = "point";
    private static final String FACING = "facing";
    private static final String ON = "on";
    private static final String LIES = "lies";

    /** A mesh whose points are where it has them. */
    public Packed(final Layout layout, final Mesh mesh) {
        this(layout, mesh, List.of());
    }

    /** A mesh each of whose points knows a second height. */
    public Packed(final Layout layout, final Levelled levelled) {
        this(layout, levelled.mesh(), levelled.lies());
    }

    public Packed {
        lies = List.copyOf(lies);
        for (final Field field : layout.fields()) {
            final boolean known = field.name().equals(POINT) || field.name().equals(FACING)
                    || field.name().equals(ON);
            final boolean lying = field.name().equals(LIES) && field.kind() == Kind.REAL && lies.size() == mesh
                    .points().size();
            if (!lying && (!known || field.kind() != Kind.TRIPLE)) {
                throw new IllegalArgumentException("a mesh has no " + field.kind() + " called " + field.name()
                        + " to give " + layout.name());
            }
        }
    }

    /** Its points' bytes, packed, from the first. */
    public ByteBuffer points() {
        final int each = layout.packedBytes();
        final ByteBuffer bytes = ByteBuffer.allocate(each * mesh.points().size()).order(ByteOrder.LITTLE_ENDIAN);
        for (int point = 0; point < mesh.points().size(); point++) {
            for (final Field field : layout.fields()) {
                final int at = each * point + layout.packedAt(field.name());
                if (field.kind() == Kind.REAL) {
                    bytes.putFloat(at, lies.get(point).floatValue());
                    continue;
                }
                final Vec3 said = said(field.name(), point);
                bytes.putFloat(at, (float) said.x());
                bytes.putFloat(at + Float.BYTES, (float) said.y());
                bytes.putFloat(at + 2 * Float.BYTES, (float) said.z());
            }
        }
        return bytes.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN).rewind();
    }

    /** What the mesh says of {@code point} under the name {@code called}. */
    private Vec3 said(final String called, final int point) {
        return switch (called) {
            case POINT -> mesh.points().get(point);
            case FACING -> mesh.facings().get(point);
            default -> mesh.ons().get(point);
        };
    }

    /** Its corners' bytes: each the number of a point, four bytes, three to a triangle. */
    public ByteBuffer corners() {
        final ByteBuffer bytes = ByteBuffer.allocate(Integer.BYTES * mesh.corners().size())
                .order(ByteOrder.LITTLE_ENDIAN);
        for (int corner = 0; corner < mesh.corners().size(); corner++) {
            bytes.putInt(Integer.BYTES * corner, mesh.corners().get(corner));
        }
        return bytes.asReadOnlyBuffer().order(ByteOrder.LITTLE_ENDIAN).rewind();
    }
}
