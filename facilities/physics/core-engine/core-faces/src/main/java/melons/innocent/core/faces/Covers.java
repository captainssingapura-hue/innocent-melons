package melons.innocent.core.faces;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * What a thing is covered with at a spot of its surface, told from its faces as they are drawn: so what it says and
 * what is seen there are one. Paint is drawn a little over what it is on, and a finish over the slab under it, and
 * neither is met: of several faces that lie over a spot and face alike, the outermost is seen, and is the answer.
 * Nothing is sorted out till the first spot is asked about.
 */
public final class Covers {

    /** How far from the nearest face a spot may be and still be of the surface, in centimetres. */
    private static final double NEAR = 5;
    /** How far a coat may be drawn over what it is on. */
    private static final double COAT = 3;
    /** How far beside a face a spot may be and still be under it; and how near two are to be equally far. */
    private static final double BESIDE = 0.05;
    /** How much alike two faces are to face, to be coats of one surface. */
    private static final double ALIKE = 0.7;

    private final Supplier<Faces> faces;
    private Known known;

    /** The faces by where they are: the panels by their numbers, and every patch after them. */
    private record Known(Index index, List<Piece> pieces) {
    }

    /** One panel or one patch, and what it is of. */
    private record Piece(Optional<Panel> panel, Optional<Patch> patch, Cover cover) {

        private List<Side> sides() {
            return patch.map(one -> List.of(new Side(one))).orElseGet(() -> new Sides(panel.orElseThrow().box()).all());
        }
    }

    /** A spot as a face has it. */
    private record Seen(Side.Off off, Cover cover) {
    }

    public Covers(final Faces faces) {
        this(() -> faces);
    }

    /** Of faces that are laid out only once a spot is asked about. */
    public Covers(final Supplier<Faces> faces) {
        this.faces = faces;
    }

    private synchronized Known known() {
        if (known == null) {
            final List<Piece> pieces = new ArrayList<>();
            final Index index = new Index();
            final Faces laid = faces.get();
            for (final Panel panel : laid.panels()) {
                index.entered(String.valueOf(pieces.size()), panel.box());
                pieces.add(new Piece(Optional.of(panel), Optional.empty(), panel.cover()));
            }
            for (final Sheet sheet : laid.sheets()) {
                for (final Patch patch : sheet.patches()) {
                    index.entered(String.valueOf(pieces.size()), patch.corners().stream().map(corner -> new Bounds(
                            corner, corner)).reduce(Bounds::and).orElseThrow());
                    pieces.add(new Piece(Optional.empty(), Optional.of(patch), sheet.cover()));
                }
            }
            known = new Known(index, pieces);
        }
        return known;
    }

    /** What it is covered with at {@code spot} of its own frame; nothing, where none of its faces is near. */
    public Optional<Cover> at(final Spot spot) {
        return at(spot, NEAR);
    }

    /** The same, of what is met in a simpler shape than it is drawn: a face may be {@code reach} centimetres off. */
    public Optional<Cover> at(final Spot spot, final double reach) {
        final Known all = known();
        final List<Seen> near = new ArrayList<>();
        synchronized (all.index()) {
            for (final String name : all.index().within(new Bounds(spot, reach), new While())) {
                final Piece piece = all.pieces().get(Integer.parseInt(name));
                piece.sides().forEach(side -> side.off(spot).filter(off -> off.far() <= reach).ifPresent(
                        off -> near.add(
                        new Seen(off, piece.cover()))));
            }
        }
        final double nearest = near.stream().mapToDouble(seen -> seen.off().far()).min().orElse(0);
        // at an edge two faces are as near as each other, and what is asked about is mostly what is stood on
        return near.stream().filter(seen -> seen.off().far() <= nearest + BESIDE).max(Comparator.comparingDouble(
                seen -> seen.off().faces().up())).map(first -> near.stream().filter(seen -> coat(seen.off(), first
                        .off())).max(Comparator.comparingDouble(seen -> seen.off().over())).orElse(first).cover());
    }

    /** Whether {@code one} is over or under the spot that {@code first} is at, and faces as that does. */
    private boolean coat(final Side.Off one, final Side.Off first) {
        return one.beside() <= BESIDE && Math.abs(one.over()) <= COAT && one.faces().dot(first.faces()) >= ALIKE;
    }
}
