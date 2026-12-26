package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Padding;

import java.util.ArrayList;
import java.util.List;

/**
 * The trees that stand on the ground a piece of road has beside it, as its padding has them: so far apart along the
 * road, in the middle of their layer; none where that is too narrow, nor where a road passes over within their crown.
 *
 * @param roads the roads
 * @param road  the piece's, by name
 * @param laid  the ground
 */
public record Avenue(Roads roads, String road, List<Padded> laid) implements Scalar {

    /** How much higher a road is that passes over. */
    private static final double OVER = 300;
    /** In how many ways from a trunk, and how often on the way, such a road is looked for. */
    private static final int WAYS = 8;
    private static final int TIMES = 3;
    /** What mixes a tree's place along its road into a number. */
    private static final int MIXED = 0x9e3779b9;

    /** Them, in order along the road. */
    public List<Stood> stood() {
        final List<Stood> stood = new ArrayList<>();
        for (final Padded length : laid) {
            for (int k = 0; k < length.padding().layers().size(); k++) {
                final int layer = k;
                length.padding().layers().get(k).trees().ifPresent(trees -> along(length, layer, trees, stood));
            }
        }
        return stood;
    }

    private void along(final Padded length, final int layer, final Padding.Trees trees, final List<Stood> stood) {
        final double from = length.one().s();
        final double to = length.other().s();
        for (long k = (long) Math.ceil(from / trees.every()); k * trees.every() < to; k++) {
            final double on = (k * trees.every() - from) / (to - from);
            final double gap = length.from().gap() * (1 - on) + length.to().gap() * on;
            final List<Double> widths = length.padding().widths(gap);
            double out = widths.get(layer) / 2;
            for (int before = 0; before < layer; before++) {
                out += widths.get(before);
            }
            final Sheet.Point foot = length.place(on, out);
            if (widths.get(layer) >= trees.room() && open(foot, trees.crown())) {
                final int mixed = (road.hashCode() + (int) k) * MIXED;
                stood.add(new Stood(trees.name(), foot.x(), foot.z(), foot.y(), (mixed ^ mixed >>> 15) >>> 1));
            }
        }
    }

    /** Whether nothing passes over a place, as far round as {@code crown}. */
    private boolean open(final Sheet.Point foot, final double crown) {
        for (final Stretch stretch : roads.near(foot.x(), foot.z(), crown)) {
            final Piece piece = roads.piece(stretch);
            if (piece.highest() < foot.y() + OVER) {
                continue;
            }
            for (int way = 0; way < WAYS; way++) {
                for (int time = 0; time <= TIMES; time++) {
                    final double off = crown * time / TIMES;
                    final double turned = 2 * Math.PI * way / WAYS;
                    if (piece.top(foot.x() + off * StrictMath.cos(turned), foot.z() + off * StrictMath.sin(turned))
                            > foot.y() + OVER) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
