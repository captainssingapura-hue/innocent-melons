package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;

/**
 * Where a house's roof lies over its frame, in the house's own frame: the underside of its deck rests on the outer top
 * edge of the beams along the front and the back, and rises from there at the roof's pitch to meet over the middle.
 * Everything of the roof is said from here: so far down the slope from where its deck ends, and so far off its deck.
 *
 * @param skeleton the lines the frame stands on
 * @param framed   what the frame is of, which says where its beams' outer edges are
 * @param roof     the roof
 */
record Roofline(Skeleton skeleton, Framed framed, Gable roof) implements Scalar {

    /** How thick the deck of boards under the tiles is, square to the slope. */
    static final double DECK = 6;

    private double pitch() {
        return Math.toRadians(roof.pitch());
    }

    double sine() {
        return Math.sin(pitch());
    }

    double cosine() {
        return Math.cos(pitch());
    }

    private double tangent() {
        return Math.tan(pitch());
    }

    /** How high the tops of the tie beams are, which all of the roof stands on. */
    double foot() {
        return skeleton.levels().getLast();
    }

    /** How far from the middle the outer edges of the beams along the front and the back are. */
    double arris() {
        return skeleton.deep() - (framed.post() - framed.beam()) / 2;
    }

    /** How high the underside of the deck is, so far front or back of the middle. */
    double under(final double along) {
        return foot() + (arris() - Math.abs(along)) * tangent();
    }

    /** How far across the roof reaches, each way. */
    double wide() {
        return skeleton.wide() + roof.verge();
    }

    /** How far from the middle the top of the deck ends. */
    private double edge() {
        return skeleton.deep() + roof.eaves() + DECK * sine();
    }

    /** How long a slope is, over the top of its deck, from where the deck ends to the ridge. */
    double length() {
        return edge() / cosine();
    }

    /** Where the top of the front slope's deck ends, across the house's middle. */
    Spot eave() {
        return new Spot(0, under(skeleton.deep() + roof.eaves()) + DECK * cosine(), edge());
    }

    /** How high the tops of the two slopes' decks meet. */
    double ridge() {
        return under(0) + DECK / cosine();
    }

    /** A spot of the front slope at its middle: so far {@code up} it from where its deck ends, {@code off} its deck. */
    Spot at(final double up, final double off) {
        return eave().plus(new Spot(0, up * sine() + off * cosine(), -up * cosine() + off * sine()));
    }

    /** The spot over the middle that is {@code off} the front slope's deck, square to it. */
    Spot over(final double off) {
        return new Spot(0, ridge() + off / cosine(), 0);
    }
}
