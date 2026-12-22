package melons.innocent.tenancies.lettings;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.towers.core.Units;
import melons.innocent.tenancies.core.Kept;
import melons.innocent.tenancies.core.Levels;
import melons.innocent.tenancies.core.Room;

import java.util.ArrayList;
import java.util.List;

/**
 * A building as a letting sees it, asked of it as anyone may ask a building: the sub-units it offers and the pieces of
 * its structure. From them a letting's room, what is kept in it and its levels are worked out and turned into the
 * tenancy's own frame, whose middle is on its lowest floor at the middle of its plan, across along its front and along
 * from its front, which is the building's front there, to its back.
 *
 * @param units its units
 * @param faces its structure's pieces
 */
record Hosted(Units units, Faces faces) {

    /** How far round a letting's room the building's pieces are handed it as what it may not touch. */
    private static final double ROUND = 30;
    /** Half round, in degrees. */
    private static final double HALF = 180;

    /** Whether the units of {@code letting} are all of it. */
    boolean holds(final Letting letting) {
        return letting.bay() >= 0 && letting.storey() >= 0 && letting.bays() > 0 && letting.storeys() > 0
                && letting.bay() + letting.bays() <= units.divisions() && letting.storey() + letting.storeys()
                <= units.storeys();
    }

    /**
     * The room of all the units {@code letting} takes, in the building's frame: across and up all of theirs, and along
     * only what is in every one of them, so a ground storey that stands back under an arcade sets the front of all.
     */
    Bounds room(final Letting letting) {
        final List<Bounds> rooms = units.all().stream().filter(unit -> letting.takes(unit.division(), unit.storey()))
                .map(Units.Unit::room).toList();
        final Bounds all = rooms.stream().reduce(Bounds::and).orElseThrow();
        final double front = rooms.stream().mapToDouble(room -> room.least().along()).max().orElseThrow();
        final double back = rooms.stream().mapToDouble(room -> room.most().along()).min().orElseThrow();
        return new Bounds(new Spot(all.least().across(), all.least().up(), front), new Spot(all.most().across(),
                all.most().up(), back));
    }

    /**
     * Where the tenancy's frame lies in the building's: a tenancy is made fronting the least along, as a row is drawn,
     * and a row stands turned half round, so its tenancies are turned half round with it.
     */
    Frame frame(final Letting letting) {
        final Bounds room = room(letting);
        return new Frame(new Spot((room.least().across() + room.most().across()) / 2, room.least().up(),
                (room.least().along() + room.most().along()) / 2), HALF);
    }

    /** The room in the tenancy's own frame. */
    Room own(final Letting letting) {
        return new Room(inward(frame(letting), room(letting)));
    }

    /** What of the building passes through or bounds the room, in the tenancy's own frame. */
    Kept kept(final Letting letting) {
        final Bounds room = room(letting);
        final Bounds round = new Bounds(new Spot(room.least().across() - ROUND, room.least().up() - ROUND,
                room.least().along() - ROUND), new Spot(room.most().across() + ROUND, room.most().up() + ROUND,
                room.most().along() + ROUND));
        final Frame frame = frame(letting);
        return new Kept(faces.panels().stream().map(piece -> piece.box()).filter(box -> meets(box, round))
                .map(box -> inward(frame, box)).toList());
    }

    /** The heights of its floors over its lowest. */
    Levels levels(final Letting letting) {
        final double lowest = room(letting).least().up();
        final List<Double> tops = new ArrayList<>();
        for (int storey = letting.storey(); storey < letting.storey() + letting.storeys(); storey++) {
            final int on = storey;
            tops.add(units.all().stream().filter(unit -> unit.division() == letting.bay() && unit.storey() == on)
                    .findFirst().orElseThrow().room().least().up() - lowest);
        }
        return new Levels(tops);
    }

    private boolean meets(final Bounds one, final Bounds other) {
        return Math.min(one.most().across(), other.most().across()) > Math.max(one.least().across(),
                other.least().across()) && Math.min(one.most().up(), other.most().up()) > Math.max(one.least().up(),
                other.least().up()) && Math.min(one.most().along(), other.most().along()) > Math.max(
                one.least().along(), other.least().along());
    }

    private Bounds inward(final Frame frame, final Bounds box) {
        final Spot one = frame.inward(box.least());
        final Spot two = frame.inward(box.most());
        return new Bounds(new Spot(Math.min(one.across(), two.across()), Math.min(one.up(), two.up()),
                Math.min(one.along(), two.along())), new Spot(Math.max(one.across(), two.across()),
                Math.max(one.up(), two.up()), Math.max(one.along(), two.along())));
    }
}
