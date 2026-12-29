package melons.innocent.maps.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The off-road park's land, 2.56 km square: a level field in its middle, 600 m across; round that hills, the
 * long ones with shorter ones over them, all of them waves; and along its four sides a bank that grows steeper the
 * further out it is, until no car climbs it, so that nobody drives off the map. On the field are the pieces made to
 * try one thing on: slopes, all of them grass however steep, so that nothing but their shape tells one from the next;
 * level strips, each of a ground of its own; what is uneven, humps, bumps, ditches and kerbs; and what is run into or
 * jumped off, walls, posts, drops and ramps. From the field's west a rally loop of gravel goes out through the hills
 * and comes back. Round all of that goes a banked oval, for which the hills are levelled.
 *
 * @param pieces   what stands on its field
 * @param levelled where its hills are levelled
 */
public record ParkLand(Pieces pieces, Levelled levelled) implements Heights {

    /** How far it reaches from edge to edge, how large its tiles are and how far apart their points, in centimetres. */
    private static final double SIDE = 256_000;
    private static final double TILE = 16_000;
    private static final double APART = 1_000;
    /** How many times finer than that it is drawn and driven on, as halvings: a point each metre and a quarter. */
    private static final int FINER = 3;
    private static final double CM = 100;

    // the rest in metres
    /** How high the field is over where the land begins, so that there is land to dig in and to fall away. */
    private static final double FIELD = 80;
    /** How far from its middle the field is level, and from where on the hills are whole. */
    private static final double LEVEL = 300;
    private static final double WHOLE = 600;
    /** How far out the bank begins on every side, how far it goes, and how high it is there. */
    private static final double BANK = 1_000;
    private static final double BROAD = 280;
    private static final double TALL = 160;
    /** How far under the field's level the land is only where it is dug, in centimetres. */
    private static final double DUG = 1;
    /** How gentle the ground is, of one that is level, for grass to grow on it, and for any earth to lie on it. */
    private static final double GRASSED = 0.9;
    private static final double EARTHED = 0.78;

    /** The park with all its pieces. */
    public ParkLand() {
        this(new Pieces());
    }

    /** With those pieces on its field. */
    public ParkLand(final Pieces pieces) {
        this(pieces, new Levelled());
    }

    @Override
    public double high(final double across, final double along) {
        final double x = across / CM;
        final double z = along / CM;
        if (Math.hypot(x, z) <= LEVEL) {
            return (FIELD + pieces.high(x, z)) * CM;
        }
        final double hills = share((Math.hypot(x, z) - LEVEL) / (WHOLE - LEVEL)) * (1 - share(bank(x))) * (1 - share(
                bank(z)));
        return (FIELD + levelled.hills(x, z) * (hills * waves(x, z) + TALL * (squared(bank(x)) + squared(bank(z)))))
                * CM;
    }

    /** How high the hills are over the field at a spot, where they are whole: each line as steep as 1 in 3 at most. */
    private double waves(final double x, final double z) {
        return 22 * Math.sin(x / 70 + 1.3) * Math.cos(z / 85 + 0.4)
                + 10 * Math.sin((x + 0.6 * z) / 38)
                + 3.5 * Math.sin((0.5 * x - z) / 17 + 2);
    }

    /** How far into the bank a spot is that is so far from the middle: nought before it, one at the land's edge. */
    private double bank(final double from) {
        return Math.clamp((Math.abs(from) - BANK) / BROAD, 0, 1);
    }

    /** From nought to one with no corner at either end. */
    private double share(final double of) {
        final double within = Math.clamp(of, 0, 1);
        return within * within * (3 - 2 * within);
    }

    private double squared(final double of) {
        return of * of;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return upward >= GRASSED ? Ground.GRASS : upward >= EARTHED ? Ground.SOIL : Ground.ROCK;
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        if (Math.hypot(across, along) > LEVEL * CM) {
            return levelled.paved(across / CM, along / CM) ? Ground.ASPHALT : cover(high, upward);
        }
        // the field is nowhere under its own level but where it is dug
        return high < FIELD * CM - DUG ? Ground.SOIL : pieces.ground(across / CM, along / CM);
    }

    @Override
    public double apart(final double usual) {
        return usual / (1 << FINER);
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        return Optional.of(new Spot(high(across - CM, along) - high(across + CM, along), 2 * CM, high(across, along
                - CM) - high(across, along + CM)).unit());
    }

    /** What is built on it and dug in it: its pieces, and its tracks. */
    public List<Laying> laid() {
        return Stream.concat(pieces.laid().stream(), tracks().stream().flatMap(track -> track.laid().laid().stream()))
                .toList();
    }

    /** Its rally loop, and its oval. */
    List<Track> tracks() {
        return List.of(new RallyLoop(relief(), datum()).track(), new Oval(relief(), datum()).track());
    }

    /** It, as a map is made of it. */
    public Relief relief() {
        return new Relief(this, SIDE, SIDE, TILE, APART);
    }

    /** What is added to a height of it to say how high that is over the field, in centimetres. */
    public double datum() {
        return -FIELD * CM;
    }
}
