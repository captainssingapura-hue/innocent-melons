package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Part;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A thing of many pieces and several materials, a building, as one mesh on the card: what is of one look and one colour
 * lies together in it and is a draw. So it stands in the way of a ray as one thing with its own bounds, and a ray that
 * passes it by looks at none of it. What of it is seen through is a mesh of its own, which casts no shadow.
 */
public final class Whole implements AutoCloseable {

    /**
     * One piece of it.
     *
     * @param look   what it is drawn in
     * @param tint   the colour that is told, for a look that takes one; else white
     * @param mesh   its form, in its own frame
     * @param placed where it stands in the whole's
     */
    public record Piece(Looked look, Vec3 tint, Mesh mesh, Mat4 placed) {
    }

    /** What lies together in it. */
    private record Alike(Looked look, Vec3 tint) {
    }

    /** A draw of it. */
    private record Drawn(Alike alike, Part part) {
    }

    /** One of its two meshes: what is seen through, or all else. */
    private record Lying(Shaped shape, List<Drawn> draws) {
    }

    private final List<Lying> solid = new ArrayList<>();
    private final List<Lying> clear = new ArrayList<>();
    private final int triangles;

    /** {@code pieces}, on {@code card}, every look of them laid out by {@code laid}. */
    public Whole(final Card card, final Laid laid, final List<Piece> pieces) {
        this.triangles = pieces.stream().mapToInt(piece -> piece.mesh().triangles()).sum();
        try {
            lain(card, laid, pieces.stream().filter(piece -> !piece.look().seenThrough()).toList(), true, solid);
            lain(card, laid, pieces.stream().filter(piece -> piece.look().seenThrough()).toList(), false, clear);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    private void lain(final Card card, final Laid laid, final List<Piece> pieces, final boolean standing,
                      final List<Lying> into) {
        final Map<Alike, List<Merged.Placed>> together = new LinkedHashMap<>();
        pieces.stream().filter(piece -> piece.mesh().triangles() > 0).forEach(piece -> together.computeIfAbsent(
                new Alike(piece.look(), piece.tint()), any -> new ArrayList<>()).add(
                new Merged.Placed(piece.mesh(), piece.placed())));
        if (together.isEmpty()) {
            return;
        }
        final List<Drawn> draws = new ArrayList<>();
        int from = 0;
        for (final Map.Entry<Alike, List<Merged.Placed>> one : together.entrySet()) {
            final int many = one.getValue().stream().mapToInt(placed -> placed.mesh().corners().size()).sum();
            draws.add(new Drawn(one.getKey(), new Part(from, many)));
            from += many;
        }
        into.add(new Lying(new Shaped(card, laid, new Merged(together.values().stream().flatMap(List::stream).toList())
                .mesh(), standing), draws));
    }

    /** How many triangles it has. */
    public int triangles() {
        return triangles;
    }

    /** How many draws it takes. */
    public int draws() {
        return solid.stream().mapToInt(lying -> lying.draws().size()).sum()
                + clear.stream().mapToInt(lying -> lying.draws().size()).sum();
    }

    /** It drawn as every one of {@code copies}, but what of it is seen through; or, gathered for rays, standing so. */
    public void drawn(final Pass pass, final Camera camera, final Copies copies) {
        if (pass.gathers()) {
            solid.forEach(lying -> lying.draws().getFirst().alike().look().drawn(pass, lying.shape(), new Mat4(),
                    camera, 1, new Vec3(1, 1, 1), copies));
        } else {
            drawn(pass, camera, copies, solid);
        }
    }

    /** What of it is seen through, the same way, after everything that is not. */
    public void seenThrough(final Pass pass, final Camera camera, final Copies copies) {
        if (!pass.gathers()) {
            drawn(pass, camera, copies, clear);
        }
    }

    private void drawn(final Pass pass, final Camera camera, final Copies copies, final List<Lying> all) {
        for (final Lying lying : all) {
            for (final Drawn one : lying.draws()) {
                final Filling told = one.alike().look().told(new Mat4(), camera, 1, one.alike().tint());
                one.alike().look().drawn(pass, lying.shape(), one.part(), told, copies);
            }
        }
    }

    @Override
    public void close() {
        solid.forEach(lying -> lying.shape().close());
        clear.forEach(lying -> lying.shape().close());
        solid.clear();
        clear.clear();
    }
}
