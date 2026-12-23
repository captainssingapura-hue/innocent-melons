package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Seat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A length of something that is one shape all along and square to nothing: a purlin turned to its slope, a roof's deck,
 * the filling of a gable. A flat outline that bulges everywhere, moved so far and that way.
 *
 * @param outline its corners in order round it, all in one plane, three at the least
 * @param swept   how far and which way it goes from there
 * @param cover   what it is of
 */
public record Prism(List<Spot> outline, Spot swept, Cover cover) implements Scalar {

    public Prism {
        outline = List.copyOf(outline);
        if (outline.size() < 3 || !(swept.length() > 0)) {
            throw new IllegalArgumentException("an outline has three corners at least, and is swept some way");
        }
    }

    private List<Spot> far() {
        return outline.stream().map(corner -> corner.plus(swept)).toList();
    }

    private List<Spot> middleOf(final List<Spot> corners) {
        return List.of(corners.stream().reduce(Spot::plus).orElseThrow().times(1.0 / corners.size()));
    }

    /** The same, said in the frame of what it is attached to, where {@code seat} seats it. */
    Prism seated(final Seat seat) {
        final Spot from = seat.out(outline.getFirst());
        return new Prism(outline.stream().map(seat::out).toList(), seat.out(outline.getFirst().plus(swept)).minus(from),
                cover);
    }

    /** The box round it. */
    public Bounds bounds() {
        final List<Spot> all = new ArrayList<>(outline);
        all.addAll(far());
        return all.stream().map(at -> new Bounds(at, at)).reduce(Bounds::and).orElseThrow();
    }

    /** It as a solid, by its own shape. */
    public Umbrella solid() {
        final List<List<Spot>> faces = new ArrayList<>(List.of(outline, far()));
        faces.addAll(sides());
        final Faceted form = new Faceted(faces);
        return new Plain(form.bounds(), form);
    }

    private List<List<Spot>> sides() {
        final List<List<Spot>> sides = new ArrayList<>();
        for (int corner = 0; corner < outline.size(); corner++) {
            final Spot from = outline.get(corner);
            final Spot to = outline.get((corner + 1) % outline.size());
            sides.add(List.of(from, to, to.plus(swept), from.plus(swept)));
        }
        return sides;
    }

    /** Its faces, each in pieces of four corners that face out of it. */
    public List<Patch> patches() {
        final Spot middle = middleOf(outline).getFirst().plus(swept.times(0.5));
        final List<Patch> all = new ArrayList<>();
        sides().forEach(side -> all.add(patch(side, middle)));
        for (final List<Spot> end : List.of(outline, far())) {
            final List<Spot> round = new ArrayList<>(end);
            if (round.size() == 3) {
                // a triangle is a piece of four corners, one of them on the middle of its longest side
                round.add(1, round.get(0).plus(round.get(1)).times(0.5));
                Collections.rotate(round, -1);
            }
            for (int corner = 1; corner + 1 < round.size(); corner += 2) {
                all.add(patch(List.of(round.get(0), round.get(corner), round.get(corner + 1), round.get(Math.min(
                        corner + 2, round.size() - 1))), middle));
            }
        }
        return all;
    }

    private Patch patch(final List<Spot> corners, final Spot middle) {
        final Spot square = corners.get(1).minus(corners.get(0)).cross(corners.get(2).minus(corners.get(0))).unit();
        final Spot out = square.dot(corners.getFirst().minus(middle)) < 0 ? square.times(-1) : square;
        return new Patch(corners, List.of(out, out, out, out));
    }
}
