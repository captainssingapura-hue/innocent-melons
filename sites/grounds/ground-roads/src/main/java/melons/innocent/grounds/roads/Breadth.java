package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Begun;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * The top of a part of a road all across: strips beside each other from its left edge to its right, the one's right
 * edge the next one's left. Of most roads it is one; where a branch leaves one, that leans its own way.
 *
 * @param each   them
 * @param places how far along the section each place is that they are told at, in centimetres
 */
record Breadth(List<Strip> each, List<Double> places) implements Scalar, Begun {

    Breadth {
        each = List.copyOf(each);
        places = List.copyOf(places);
        for (int k = 1; k < each.size(); k++) {
            if (!each.get(k).left().equals(each.get(k - 1).right())) {
                throw new IllegalArgumentException("strips that are not beside each other");
            }
        }
    }

    @Override
    public Spot begins() {
        return each.getFirst().begins();
    }

    /** From its left edge to its right, as if there were no line between. */
    Strip whole() {
        return new Strip(each.getFirst().left(), each.getLast().right());
    }

    /** What is along its right edge, or its left. */
    Strip beside(final boolean right) {
        return right ? each.getLast() : each.getFirst();
    }

    List<Flat> flats() {
        return each.stream().flatMap(strip -> strip.flats().stream()).toList();
    }

    Breadth from(final Spot corner) {
        return new Breadth(each.stream().map(strip -> strip.from(corner)).toList(), places);
    }

    /**
     * What is under each strip of it where all of it has one flat underside: so far under either edge, and straight
     * across from the one to the other.
     */
    List<Strip> under(final double thick) {
        final List<Strip> under = new ArrayList<>();
        for (final Strip strip : each) {
            under.add(new Strip(under(strip.left(), thick), under(strip.right(), thick)));
        }
        return under;
    }

    private List<Spot> under(final List<Spot> line, final double thick) {
        final Strip whole = whole();
        final List<Spot> under = new ArrayList<>();
        for (int k = 0; k < line.size(); k++) {
            final Spot left = whole.left().get(k);
            final Spot way = whole.right().get(k).minus(left);
            final Spot here = line.get(k).minus(left);
            final double share = Math.hypot(here.across(), here.along()) / Math.hypot(way.across(), way.along());
            under.add(new Spot(line.get(k).across(), left.up() + share * way.up() - thick, line.get(k).along()));
        }
        return under;
    }
}
