package melons.innocent.testkit.umbrella;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A spiral ramp, as an umbrella object that has no list of its parts: it is a line that climbs round a middle, cut into
 * stretches, and each stretch is worked out from its number when it is asked for. Which of them may be somewhere is
 * worked out too, from how high that is, since a stretch's number says how high it lies.
 *
 * @param out    how far its middle line is from the middle it goes round, in centimetres
 * @param wide   how wide it is
 * @param thick  how thick
 * @param climbs how far it climbs in a turn
 * @param turns  how many turns it goes
 */
record Ramp(double out, double wide, double thick, double climbs, double turns) implements Umbrella {

    /** How many stretches a turn is cut into. */
    private static final int ROUND = 48;
    private static final String NAMED = "stretch ";

    private int count() {
        return (int) Math.round(turns * ROUND);
    }

    /** How much it climbs in a stretch. */
    private double rise() {
        return climbs / ROUND;
    }

    private double steep() {
        return Math.atan2(climbs, 2 * Math.PI * out);
    }

    /** How far above or under its middle any of a stretch reaches. */
    private double tall() {
        return thick / 2 + rise();
    }

    @Override
    public Bounds bounds() {
        // out to the corner of a stretch, which is as straight as a box
        final double reach = Math.hypot(out + wide / 2, length() / 2) + thick;
        return new Bounds(new Spot(-reach, -thick - rise(), -reach),
                new Spot(reach, climbs * turns + rise(), reach));
    }

    private double length() {
        return 2 * Math.PI * (out + wide / 2) / ROUND / Math.cos(steep());
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds().overlaps(where)) {
            return List.of();
        }
        final int first = (int) Math.floor((where.least().up() - tall() + thick / 2) / rise() - 0.5);
        final int last = (int) Math.ceil((where.most().up() + tall() + thick / 2) / rise() - 0.5);
        return IntStream.rangeClosed(Math.max(0, first), Math.min(count() - 1, last))
                .filter(stretch -> part(stretch).round().overlaps(where))
                .mapToObj(stretch -> NAMED + stretch).sorted().toList();
    }

    @Override
    public Fitted part(final String name) {
        final int stretch = name.startsWith(NAMED) ? Integer.parseInt(name.substring(NAMED.length())) : -1;
        if (stretch < 0 || stretch >= count()) {
            throw new NoSuchElementException("it has no part called " + name);
        }
        return part(stretch);
    }

    private Fitted part(final int stretch) {
        final double round = 2 * Math.PI * (stretch + 0.5) / ROUND;
        final Turn turned = new Turn(new Spot(1, 0, 0), -steep()).then(new Turn(new Spot(0, 1, 0), round));
        final Spot at = new Spot(-Math.cos(round) * out, (stretch + 0.5) * rise() - thick / 2, Math.sin(round) * out);
        final Spot half = new Spot(wide / 2, thick / 2, length() / 2);
        return new Fitted(new Frame(at, turned), new Plain(new Bounds(half.times(-1), half)));
    }
}
