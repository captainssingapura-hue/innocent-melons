package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;
import java.util.Optional;

/**
 * What a road has besides its pavement, all of it: what is along either edge, and the lines along its lanes. It is a
 * part of a road's specification like any other, and construction chooses none of it. None of it takes anything from
 * the pavement, which is as wide with it as without.
 *
 * <p>One is made from another by saying what is otherwise with it: {@code base.with(marks)} is {@code base} but for
 * its lines. So what is said once, of any road at all, is had again by a standard, and from that by a road, and from
 * that by a section, each as a whole of its own.
 *
 * @param left  along its left edge, the way the road goes
 * @param right and along its right
 * @param marks the lines along its lanes
 */
public record Dressing(Edging left, Edging right, Marks marks) implements Scalar {

    public Dressing {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(marks, "marks");
    }

    /** Nothing but the pavement. */
    public Dressing() {
        this(new Edging(), new Edging(), new Marks());
    }

    /** The same but for its lines. */
    public Dressing with(final Marks other) {
        return new Dressing(left, right, other);
    }

    /** The same but for its kerbs, alike along both edges. */
    public Dressing with(final Kerb kerb) {
        return new Dressing(left.with(Optional.of(kerb)), right.with(Optional.of(kerb)), marks);
    }

    /** The same but for what is along its left edge. */
    public Dressing left(final Edging other) {
        return new Dressing(other, right, marks);
    }

    /** The same but for what is along its right edge. */
    public Dressing right(final Edging other) {
        return new Dressing(left, other, marks);
    }
}
