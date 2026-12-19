package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Signs;

import java.util.List;
import java.util.Map;

/**
 * A hypothetical fast-food restaurant of two storeys as a tenancy, and what it is let: a room three bays of 4.5 m
 * wide, 12 m deep and two storeys high, of 4.2 m and 3.6 m; through it two shear walls on the bay lines from 50 cm
 * behind its middle to its back, leaving its front open across all three bays; about it the walls at its ends and
 * its back and the slabs under and over it, which are what it is let in and may not touch. Its own stair rises from
 * just inside its way in, in the middle bay; its counter and its kitchen are in the right bay, its tables upstairs
 * on either side. Its board is red with its name on it and nothing else: no mark of anybody's. All of it is in the
 * tenancy's own frame, the building having no say in it but the boxes it hands over.
 */
public record Restaurant(Tenancy kind) {

    /** Its room's half width and half depth, how high it is, and how thick what bounds it is. */
    private static final double WIDE = 675;
    private static final double DEEP = 600;
    private static final double HIGH = 780;
    private static final double WALL = 20;
    /** How high its upper floor is, and the line of each shear wall from its middle. */
    private static final double UPPER = 420;
    private static final double LINE = 225;
    /** How far along from its middle the shear walls begin. */
    private static final double WALLS = -50;

    public Restaurant() {
        this(new Tenancy());
    }

    /** How high its upper floor is over its lower. */
    public double upper() {
        return UPPER;
    }

    /** The room it is let. */
    public Bounds room() {
        return box(-WIDE, WIDE, 0, HIGH, -DEEP, DEEP);
    }

    /**
     * What of the building it may not touch: the slab under it and the one over it, the walls at its two ends and
     * at its back, and the two shear walls through its room.
     */
    public List<Bounds> kept() {
        final double out = WIDE + WALL;
        return List.of(box(-out, out, -WALL, 0, -DEEP, DEEP + WALL), box(-out, out, HIGH, HIGH + WALL, -DEEP,
                        DEEP + WALL), box(-out, -WIDE, 0, HIGH, -DEEP, DEEP + WALL), box(WIDE, out, 0, HIGH, -DEEP,
                        DEEP + WALL), box(-WIDE, WIDE, 0, HIGH, DEEP, DEEP + WALL),
                box(-LINE - WALL / 2, -LINE + WALL / 2, 0, HIGH, WALLS, DEEP),
                box(LINE - WALL / 2, LINE + WALL / 2, 0, HIGH, WALLS, DEEP));
    }

    /** Its own stair: 1.2 m wide, in the middle bay, its first riser 1.2 m inside its front. */
    public Stair stair() {
        return new Stair.Straight(0, -DEEP + 120, 120, 28);
    }

    /** All that is said of it, but for its stair. */
    public Map<Attribute, ValueObject> given(final Stair stair) {
        return Map.of(kind.room(), new Room(room()), kind.kept(), new Kept(kept()), kind.levels(),
                new Levels(List.of(0.0, UPPER)), kind.front(), new Front(140, 0, 300), kind.stair(), stair,
                kind.sign(), new Signs.Board("MCDONALDS", 0.78, 0.06, 0.05), kind.fitout(), new Fitout.Eatery(
                        box(300, 600, 0, 105, 0, 60), box(LINE + WALL / 2, 560, 0, UPPER - Renovation.SLAB, 300,
                        312), List.of(new Spot(-450, UPPER, -300), new Spot(-450, UPPER, 0), new Spot(-450, UPPER,
                        300), new Spot(450, UPPER, -300), new Spot(450, UPPER, 0), new Spot(450, UPPER, 300))));
    }

    /** It as an existence at {@code address}, its stair where it is meant to be. */
    public Existence existence(final String address) {
        return kind.existence(address, given(stair()));
    }

    /** Its renovation as it is said, with its stair {@code stair}, for the check of it. */
    public Renovation renovation(final Stair stair) {
        final Map<Attribute, ValueObject> given = given(stair);
        return kind.renovation(given::get);
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1));
    }
}
