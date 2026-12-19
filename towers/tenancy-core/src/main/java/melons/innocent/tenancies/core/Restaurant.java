package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Signs;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A hypothetical fast-food restaurant of two storeys as a tenancy, and what it is let: a room three bays of 4.5 m
 * wide, 12 m deep and two storeys high, of 4.2 m and 3.6 m; through it two shear walls on the bay lines from 50 cm
 * behind its middle to its back, leaving its front open across all three bays; about it the walls at its ends and
 * its back and the slabs under and over it, which are what it is let in and may not touch. It is the standard
 * fast-food restaurant let there, told nothing but that room, its levels and what is kept, and its sign, unless said a
 * red board saying BURGERS and nothing else: no mark of anybody's. All of it is in the tenancy's own frame, the
 * building having no say in it but the boxes it hands over.
 */
public record Restaurant(Tenancy kind, FastFood standard) {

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
        this(new Tenancy(), new FastFood(new Signage(new Signs.Board("BURGERS", 0.78, 0.06, 0.05))));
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

    private Levels levels() {
        return new Levels(List.of(0.0, UPPER));
    }

    /** Its own stair, as the standard puts it: along its left side. */
    public Stair stair() {
        return standard.stair(new Layout(new Room(room()), new Kept(kept()), levels())).orElseThrow();
    }

    /** All that is said of it, its stair {@code stair}. */
    public Map<Attribute, ValueObject> given(final Stair stair) {
        final Map<Attribute, ValueObject> given = new HashMap<>(standard.given(kind, new Room(room()),
                new Kept(kept()), levels()));
        given.put(kind.stair(), stair);
        return given;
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
