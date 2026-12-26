package melons.innocent.grounds.works.under;

import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a box tunnel, what it supports and the land fit, each as it is stated and none knowing the others: there is
 * room in it for a lorry; where the land is dug away beside its walls, that has come out of the land where it ends; and
 * its windows are within it, with no land before them.
 *
 * @param box   the box tunnel
 * @param under the underside of each thing it supports, in centimetres and over the sea
 * @param land  the land as it lies
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedBox(BoxTunnel box, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How high it is at the least, over its surface and so a little less over its road. */
    private static final double ROOM = 5.5;

    /** How far what is dug beside a wall is out of a land where it ends. */
    record Out(Relief land, double datum) {

        /** The least that is from one of the bed's places to the next, in centimetres. */
        double clear(final Formed formed, final boolean right, final int place) {
            final int places = formed.bed().left().size();
            return new Rim(land, datum).clear(formed, right ? 2 * places - 2 - place : place, 1);
        }

        /** The least that is at one of its ends. */
        double clear(final Formed formed, final boolean first) {
            final int places = formed.bed().left().size();
            return new Rim(land, datum).clear(formed, first ? 2 * places - 1 : places - 1, 1);
        }
    }

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Strip bed = new Bed(box, under).strip();
        if (box.high() < ROOM) {
            problems.add(String.format("it is only %.1f m high", box.high()));
        }
        final BuiltBox built = new BuiltBox(box, bed);
        for (final boolean right : new boolean[] {false, true}) {
            final Formed beside = built.beside(right);
            double least = Double.POSITIVE_INFINITY;
            for (int k = 0; k + 1 < beside.bed().left().size(); k++) {
                least = Math.min(least, new Out(land, datum).clear(beside, right, k));
            }
            if (least < 0) {
                problems.add(String.format("where the land is dug away on its %s that ends %.0f cm under the land",
                        right ? "right" : "left", -least));
            }
        }
        for (final boolean first : new boolean[] {true, false}) {
            if ((first ? box.behind().first() : box.behind().last()) && new Out(land, datum).clear(built.round(), first)
                    < 0) {
                problems.add("where the land is dug away behind it that ends under the land");
            }
        }
        box.windows().ifPresent(windows -> {
            if (windows.ends() >= bed.along().getLast() / METRE) {
                problems.add("its windows go on past its end");
            }
            if (box.beside(windows.right()).high() > windows.sill()) {
                problems.add("there is land before its windows");
            }
        });
        return problems;
    }
}
