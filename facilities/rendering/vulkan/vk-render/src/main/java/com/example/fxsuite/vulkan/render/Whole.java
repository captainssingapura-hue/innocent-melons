package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Answered;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Part;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Sent;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A thing of many pieces and several materials, a building, as one mesh on the card: what is of one look and one
 * colour, and wears one picture if any, lies together in it and is a draw. So it stands in the way of a ray as one
 * thing with its own bounds, and a ray that passes it by looks at none of it; what lies together is a group of it to a
 * ray as well, so a ray that meets it is answered in the colour and glow of the very part it met. What of it is seen
 * through is a mesh of its own, which casts no shadow. Where a picture shows none of it, it is not drawn on it.
 */
public final class Whole implements AutoCloseable {

    /**
     * One piece of it.
     *
     * @param look   what it is drawn in
     * @param tint   the colour that is told, for a look that takes one; else white
     * @param mesh   its form, in its own frame
     * @param placed where it stands in the whole's
     * @param wears  the place in the card's list of the picture it wears, for a look that reads one; else nothing. A
     *               copy of the whole that says a picture of its own has every piece wear that
     */
    public record Piece(Looked look, Vec3 tint, Mesh mesh, Mat4 placed, int wears) {

        /** A piece that wears no picture. */
        public Piece(final Looked look, final Vec3 tint, final Mesh mesh, final Mat4 placed) {
            this(look, tint, mesh, placed, 0);
        }
    }

    /** What lies together in it. */
    private record Alike(Looked look, Vec3 tint, int wears) {
    }

    /** A draw of it. */
    private record Drawn(Alike alike, Part part) {
    }

    /** One of its two meshes: what is seen through, or all else. */
    private record Lying(Shaped shape, List<Drawn> draws) {

        /** How each of its draws answers a ray, in order: the same every frame, so worked out once. */
        private List<Answered> answers() {
            return draws.stream().map(one -> one.alike().look().answered(one.alike().tint())).toList();
        }
    }

    /** What lies together as one mesh, and the draws it is: worked out, and not yet on the card. */
    record Lain(Mesh mesh, List<Drawn> draws) {
    }

    /**
     * A whole worked out and not yet on the card: its pieces lain together into the meshes it will be. Making one
     * touches no card, so it may be made on any thread, and only putting it on the card is left for the card's own.
     */
    public record Prepared(int triangles, List<Lain> solid, List<Lain> clear, Bounds box) {

        public Prepared(final List<Piece> pieces) {
            this(pieces.stream().mapToInt(piece -> piece.mesh().triangles()).sum(), new Laying(pieces, false).lain(),
                    new Laying(pieces, true).lain(), new Boxed(pieces).box());
        }
    }

    private record Laying(List<Piece> pieces, boolean seenThrough) {

        private List<Lain> lain() {
            final Map<Alike, List<Merged.Placed>> together = new LinkedHashMap<>();
            pieces.stream().filter(piece -> piece.look().seenThrough() == seenThrough && piece.mesh().triangles() > 0)
                    .forEach(piece -> together.computeIfAbsent(new Alike(piece.look(), piece.tint(), piece
                            .wears()),
                            any -> new ArrayList<>()).add(new Merged.Placed(piece.mesh(), piece.placed())));
            if (together.isEmpty()) {
                return List.of();
            }
            final List<Drawn> draws = new ArrayList<>();
            int from = 0;
            for (final Map.Entry<Alike, List<Merged.Placed>> one : together.entrySet()) {
                final int many = one.getValue().stream().mapToInt(placed -> placed.mesh().corners().size()).sum();
                draws.add(new Drawn(one.getKey(), new Part(from, many)));
                from += many;
            }
            return List.of(new Lain(new Merged(together.values().stream().flatMap(List::stream).toList()).mesh(),
                    draws));
        }
    }

    private final List<Lying> solid = new ArrayList<>();
    private final List<Lying> clear = new ArrayList<>();
    private final List<List<Answered>> answers = new ArrayList<>();
    private final int triangles;
    private final boolean standing;
    private final Reaches reaches;

    public Whole(final Card card, final Laid laid, final List<Piece> pieces) {
        this(card, laid, new Prepared(pieces), true);
    }

    /**
     * One already worked out, put on the card. Where it is not {@code standing} it keeps nothing for rays and casts
     * no shadow by them, as suits what is far off.
     */
    public Whole(final Card card, final Laid laid, final Prepared prepared, final boolean standing) {
        this.triangles = prepared.triangles();
        this.standing = standing;
        this.reaches = new Reaches(laid, prepared.box());
        try {
            prepared.solid().forEach(lain -> solid.add(new Lying(standing ? new Shaped(card, laid, lain.mesh(),
                    lain.draws().stream().map(Drawn::part).toList()) : new Shaped(card, laid, lain.mesh(), false),
                    lain.draws())));
            solid.forEach(lying -> answers.add(lying.answers()));
            prepared.clear().forEach(lain -> clear.add(new Lying(new Shaped(card, laid, lain.mesh(), false),
                    lain.draws())));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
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

    /** The box round every one of {@code copies} of it, one at least, in the frame they are placed in. */
    public Bounds within(final Copies copies) {
        return reaches.of(copies);
    }

    /** It drawn as every one of {@code copies}, but what of it is seen through; or, gathered for rays, standing so. */
    public void drawn(final Pass pass, final Camera camera, final Copies copies) {
        drawn(pass, camera, copies, new Mat4(), 0);
    }

    /**
     * The same, its copies placed from where {@code stands} says, and every piece that wears no picture of its own
     * wearing the one at {@code wears} in the card's list, if any.
     */
    public void drawn(final Pass pass, final Camera camera, final Copies copies, final Mat4 stands, final int wears) {
        if (pass.gathers()) {
            stood(camera, stands, (mesh, told, groups) -> pass.stood(mesh, told, groups, copies));
        } else {
            drawn(pass, camera, copies, solid, stands, wears);
        }
    }

    /**
     * Gathered for rays, it standing as those of {@code copies} that {@code which} says and no others, each by its
     * place among them; drawing on a picture, nothing. For copies of which only the near matter to a ray.
     */
    public void standing(final Pass pass, final Camera camera, final Copies copies, final List<Integer> which) {
        if (pass.gathers() && !which.isEmpty()) {
            stood(camera, new Mat4(), (mesh, told, groups) -> pass.stood(mesh, told, groups, copies, which));
        }
    }

    /** One of its meshes put among what stands, told where, and how its groups answer. */
    private interface Stood {
        void stood(Sent mesh, Filling told, List<Answered> groups);
    }

    private void stood(final Camera camera, final Mat4 stands, final Stood each) {
        if (!standing) {
            return;
        }
        for (int one = 0; one < solid.size(); one++) {
            final Lying lying = solid.get(one);
            final Alike first = lying.draws().getFirst().alike();
            each.stood(lying.shape().sent(), first.look().told(stands, camera, 1, first.tint()), answers.get(one));
        }
    }

    /** What of it is seen through, the same way, after everything that is not. */
    public void seenThrough(final Pass pass, final Camera camera, final Copies copies) {
        if (!pass.gathers()) {
            drawn(pass, camera, copies, clear, new Mat4(), 0);
        }
    }

    private void drawn(final Pass pass, final Camera camera, final Copies copies, final List<Lying> all,
                       final Mat4 stands, final int wears) {
        if (all.isEmpty() || !reaches.seen(pass, camera, copies, stands)) {
            return;
        }
        for (final Lying lying : all) {
            for (final Drawn one : lying.draws()) {
                final Filling told = one.alike().look().told(stands, camera, 1, one.alike().tint(), one
                        .alike().wears() == 0 ? wears : one.alike().wears());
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
