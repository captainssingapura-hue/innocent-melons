package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Attached;
import melons.innocent.towers.core.Attachments;
import melons.innocent.towers.core.Seat;
import melons.innocent.towers.core.Side;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Where;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything attached to a house and where each lies, from its skeleton, its frame and which of it is there: a wall to
 * every opening between two posts, and a pane where that has a window; the filling of each gable; and one covering over
 * the whole roof, said in the house's own frame. What each of them is like is theirs to say.
 */
public record EnclosedBy(Attribute skeleton, Attribute frame, Attribute enclosed) implements Derivation {

    @Override
    public String name() {
        return "what is attached to a house";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, frame, enclosed)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton lines = (Skeleton) given.get(0);
        final Framed framed = (Framed) given.get(1);
        final Enclosed there = (Enclosed) given.get(2);
        final List<Attached> all = new ArrayList<>();
        if (there.walls()) {
            for (final Side side : Side.values()) {
                walls(all, lines, framed, side);
            }
        }
        if (there.gables()) {
            for (final Side side : List.of(Side.LEFT, Side.RIGHT)) {
                final Where where = new Where(side, 0, 0);
                all.add(attached(Part.GABLE, where, new Opening(lines, framed, where).gable()));
            }
        }
        if (there.roof()) {
            all.add(attached(Part.ROOF, new Where(Side.FRONT, 0, 0), new Seat(Side.FRONT, 0, 0, 0)));
        }
        return new Attachments(all);
    }

    private void walls(final List<Attached> all, final Skeleton lines, final Framed framed, final Side side) {
        final int bays = (side.across() ? lines.across() : lines.along()).size() - 1;
        for (int storey = 0; storey < lines.storeys(); storey++) {
            for (int bay = 0; bay < bays; bay++) {
                final Where where = new Where(side, storey, bay);
                final Opening opening = new Opening(lines, framed, where);
                all.add(attached(Part.WALL, where, opening.seat()));
                if (opening.window()) {
                    all.add(attached(Part.PANE, where, opening.seat()));
                }
            }
        }
    }

    private Attached attached(final Part part, final Where where, final Seat seat) {
        return new Attached(new Kind(part.kind()), part.named(where), seat);
    }
}
