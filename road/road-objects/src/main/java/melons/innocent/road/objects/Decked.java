package melons.innocent.road.objects;

import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.sheet.Line;
import melons.innocent.road.surface.Section;

import java.util.List;

/**
 * A deck as objects: the road on it, the deck under the road, and a parapet along each side, each one solid laid
 * along the deck's line for all its length, whatever the line does. The road is crowned as its section falls to
 * each side. What the pieces are and how big is the road works' own; their figures for the parapets are copied
 * here, the road works keeping them to themselves.
 *
 * @param name    what the structure is called, which each piece's name begins with
 * @param section the road it carries
 * @param line    the line it is laid along
 * @param depth   how deep the deck is under the line, in centimetres
 */
record Decked(String name, Section section, Line line, double depth) {

    /** How wide a parapet is and how high over the deck, in centimetres: the road works' deck's own figures. */
    static final double PARAPET = 50;
    static final double HIGH = 110;

    /** Half the deck's width: half the road's and a parapet. */
    double half() {
        return section.wide() / 2 + PARAPET;
    }

    /** One solid laid along the deck's line for all its length, between two sides and two heights. */
    private Laid along(final double left, final double right, final double low, final double high) {
        return new Laid(line, 0, line.length(), left, right, low, high);
    }

    /** The deck's pieces. */
    List<Piece> pieces() {
        final Placed frame = new Placed(new Spot(0, 0, 0));
        final double wide = section.wide();
        return List.of(
                new Piece(name + " road", along(-wide / 2, wide / 2, 0, Section.LOWEST)
                        .crowned(section.fall() * wide / 2), frame),
                new Piece(name + " deck", along(-half(), half(), -depth, 0), frame),
                new Piece(name + " left parapet", along(-half(), -half() + PARAPET, 0, HIGH), frame),
                new Piece(name + " right parapet", along(half() - PARAPET, half(), 0, HIGH), frame));
    }
}
