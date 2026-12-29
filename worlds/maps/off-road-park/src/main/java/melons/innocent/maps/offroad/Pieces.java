package melons.innocent.maps.offroad;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.Scalar;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.works.Laying;

/**
 * The pieces that stand on the park's field: north of its middle the climbs, south of it the side slopes, eight of each
 * side by side, from the gentlest in the west to one steeper than tyres hold on in the east. East of them the strips, a
 * kind of ground to each, beginning with what holds best. West of them what is uneven, a way along to each sort: humps,
 * small bumps, humps to the left and right in turn, ditches and kerbs. What is run into
 * and what is jumped off is driven from west to east, with room to come to it fast: walls side by side in the north;
 * posts, drops and, side by side, ramps in the south.
 */
public record Pieces(List<Piece> all) implements Scalar {

    /** How steep the gentlest is, how much steeper each next one, and how many there are, in degrees. */
    private static final int GENTLEST = 10;
    private static final int STEEPER = 5;
    private static final int MANY = 8;
    /** How far it is from one to the next, and how far across the first begins, in metres: from their sides' foot. */
    private static final double NEXT = 27.5;
    private static final double WEST = -110;
    /** How far across the first strip begins, in metres: on a line all the land's points lie on, as the others do. */
    private static final double STRIPS = 120;
    /** How far across the middle of the first uneven way is, and how far it is to the next one's, in metres. */
    private static final double UNEVEN = -131.25;
    private static final double BESIDE = -20;
    private static final double WESTMOST = -225;
    /** How far along the first of the walls and of the ramps are, and how far it is to the next, in metres. */
    private static final double WALLS = 195;
    private static final double NEXT_WALL = 20;
    private static final double RAMPS = -230;
    private static final double NEXT_RAMP = -15;
    /** How far along the posts are, and the drops, in metres. */
    private static final double POSTS = -190;
    private static final double DROPS = -210;
    /** How steep the way up to a drop is, in degrees, and how long the deck on top is, in metres. */
    private static final double GENTLE = 12;
    private static final double DECK = 8;

    public Pieces {
        all = List.copyOf(all);
    }

    /** All of them. */
    public Pieces() {
        this(new Pieces(List.of()).every());
    }

    private List<Piece> every() {
        return Stream.of(slopes(), uneven(), solid(), strips(), List.<Piece>of(new Marked("Rally loop, go north",
                new Piece.Plot(-266, -58, -258, -48)), new Marked("Oval, go south", new Piece.Plot(Levelled.WAY - 4,
                        -276, Levelled.WAY + 4, -266)))).flatMap(List::stream).toList();
    }

    private List<Piece> slopes() {
        return IntStream.range(0, MANY).boxed().<Piece>flatMap(one -> Stream.of(
                new Climb(GENTLEST + STEEPER * one, WEST + NEXT * (one + 0.5)),
                new SideSlope(GENTLEST + STEEPER * one, WEST + NEXT * one))).toList();
    }

    private List<Piece> uneven() {
        return List.of(new Hump(10, UNEVEN, -75), new Hump(20, UNEVEN, -25), new Hump(40, UNEVEN, 25),
                new Hump(80, UNEVEN, 75), new Bumps(UNEVEN + BESIDE),
                new Twist(30, UNEVEN + 2 * BESIDE, -60), new Twist(50, UNEVEN + 2 * BESIDE, 20),
                new Ditch(5, 30, UNEVEN + 3 * BESIDE, -50), new Ditch(10, 50, UNEVEN + 3 * BESIDE, 0),
                new Ditch(20, 70, UNEVEN + 3 * BESIDE, 50), new Kerb(10, UNEVEN + 4 * BESIDE, -50),
                new Kerb(20, UNEVEN + 4 * BESIDE, 0), new Kerb(30, UNEVEN + 4 * BESIDE, 50));
    }

    private List<Piece> solid() {
        final Node concrete = new Materials.Concrete();
        final Node timber = new Materials.Timber();
        return List.of(new Wall("Wall 0.5 m", 50, 0, 0, WALLS), new Wall("Wall 45°", 100, 45, 0, WALLS + NEXT_WALL),
                new Wall("Wall 2 m", 200, 0, 0, WALLS + 2 * NEXT_WALL), new Posts("Posts", 7, 15, true, -40, POSTS),
                new Posts("Gate 2.6 m", 2, 2.6, false, 60, POSTS),
                new Ramp("Drop 0.5 m", GENTLE, 0.5, DECK, concrete, -120, DROPS),
                new Ramp("Drop 1 m", GENTLE, 1, DECK, concrete, -50, DROPS),
                new Ramp("Drop 2 m", GENTLE, 2, DECK, concrete, 20, DROPS),
                new Ramp("Ramp 10°", 10, 1, 0, timber, 0, RAMPS),
                new Ramp("Ramp 15°", 15, 1, 0, timber, 0, RAMPS + NEXT_RAMP),
                new Ramp("Ramp 20°", 20, 1, 0, timber, 0, RAMPS + 2 * NEXT_RAMP));
    }

    private List<Piece> strips() {
        return List.of(new Strip("Tarmac", Ground.ASPHALT, STRIPS),
                new Strip("Gravel", Ground.SCREE, STRIPS + Strip.WIDE),
                new Strip("Dirt", Ground.SOIL, STRIPS + 2 * Strip.WIDE),
                new Strip("Grass", Ground.GRASS, STRIPS + 3 * Strip.WIDE),
                new Strip("Sand", Ground.SAND, STRIPS + 4 * Strip.WIDE),
                new Strip("Mud", Ground.MUD, STRIPS + 5 * Strip.WIDE),
                new Strip("Snow", Ground.SNOW, STRIPS + 6 * Strip.WIDE));
    }

    /** What the field is made of at a spot: what the piece there is, and grass where none is. */
    Ground ground(final double across, final double along) {
        for (final Piece piece : all) {
            if (piece.ground() != Ground.GRASS && piece.plot().has(across, along)) {
                return piece.ground();
            }
        }
        return Ground.GRASS;
    }

    /** Those that are built or dug, and not the land's own shape. */
    List<Laying> laid() {
        return all.stream().filter(Laying.class::isInstance).map(Laying.class::cast).toList();
    }

    /** How high they are over the field at a spot, in metres: nought where none is. */
    double high(final double across, final double along) {
        if (across < WESTMOST || across > -WEST) {
            return 0;
        }
        double most = 0;
        for (final Piece piece : all) {
            most = Math.max(most, piece.high(across, along));
        }
        return most;
    }
}
