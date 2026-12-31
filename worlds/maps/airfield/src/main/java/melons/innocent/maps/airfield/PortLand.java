package melons.innocent.maps.airfield;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;

/**
 * The airport's land, 20 km across and 40 km along: level about the runway, and a plain of fields and copses round it
 * that hardly rises, but for hills along its far sides. Straight on from both ends of the runway it is plain all the
 * way.
 *
 * @param slabs what is laid on it
 */
public record PortLand(List<Slab> slabs) implements Heights {

    /** How far it reaches from edge to edge, how large its tiles are and how far apart their points, in centimetres. */
    private static final double SIDE = 2_000_000;
    private static final double DEEP = 4_000_000;
    private static final double TILE = 100_000;
    private static final double APART = 2_000;
    /** How many times finer than that it is drawn and driven on, as halvings: a point each two metres and a half. */
    private static final int FINER = 3;
    private static final double CM = 100;
    // the rest in metres
    private static final double FIELD = 120;
    /** How far to either side and along it is level, and over how far the plain comes in from there. */
    private static final double LEVEL = 900;
    private static final double LONG = 3_400;
    private static final double EASES = 2_500;
    /** From how far to the side hills rise, over how far, and how high. */
    private static final double RISES = 5_500;
    private static final double BROAD = 4_000;
    private static final double TALL = 170;
    /** Nothing is laid further out than this, to either side and along. */
    private static final double PAVED = 500;
    private static final double PAVED_LONG = 2_000;
    /** How far under a slab the land is, so that it is nowhere seen through it. */
    private static final double UNDER = 0.3;
    /** How gentle the ground is, of one that is level, for woods, for grass and for any earth to lie on it. */
    private static final double WOODED = 0.93;
    private static final double GRASSED = 0.86;
    private static final double EARTHED = 0.75;
    /** How large a field is, across and along; and what share of them is ploughed. */
    private static final double ACROSS = 420;
    private static final double ALONG = 300;
    private static final double PLOUGHED = 0.28;

    public PortLand {
        slabs = List.copyOf(slabs);
    }

    /** With all that is laid on it. */
    public PortLand() {
        this(new PortLaid().all());
    }

    @Override
    public double high(final double across, final double along) {
        final double x = across / CM;
        final double z = along / CM;
        final boolean dug = Math.abs(x) < PAVED && Math.abs(z) < PAVED_LONG && slabs.stream().anyMatch(slab -> slab.dug(
                x, z));
        return (FIELD + natural(x, z) - (dug ? UNDER : 0)) * CM;
    }

    /** How high it is over the field with nothing laid there. */
    private double natural(final double x, final double z) {
        final double plain = share(Math.hypot(Math.max(0, Math.abs(x) - LEVEL), Math.max(0, Math.abs(z) - LONG))
                / EASES);
        if (plain == 0) {
            return 0;
        }
        final double hills = share((Math.abs(x) - RISES) / BROAD);
        return plain * (6 + 4 * Math.sin(x / 700 + 0.7) * Math.cos(z / 900) + 2 * Math.sin((x - z) / 310)) + hills
                * (TALL + 55 * Math.sin(z / 1_300 + 1.1) + 30 * Math.sin((z + x) / 520));
    }

    /** From nought to one with no corner at either end. */
    private double share(final double of) {
        final double within = Math.clamp(of, 0, 1);
        return within * within * (3 - 2 * within);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return upward >= GRASSED ? Ground.GRASS : upward >= EARTHED ? Ground.SOIL : Ground.ROCK;
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        final double x = across / CM;
        final double z = along / CM;
        final boolean near = Math.abs(x) < LEVEL && Math.abs(z) < LONG;
        if (near || upward < WOODED) {
            return cover(high, upward);
        }
        return wooded(x, z) ? Ground.FOREST : ploughed(x, z) ? Ground.SOIL : Ground.GRASS;
    }

    /** Copses on the plain, more of them in the hills; none where anything comes in low. */
    private boolean wooded(final double x, final double z) {
        final double patches = Math.sin(x / 260 + 1.9 * Math.sin(z / 470)) + Math.cos(z / 330 - 1.3 * Math.sin(x / 610))
                + 0.5 * Math.sin((x + z) / 97);
        return Math.abs(x) > LEVEL && patches > (Math.abs(x) > RISES + BROAD / 3 ? 0.6 : 1.75);
    }

    /** Whether the field a spot is in is ploughed: some are, by no order that is seen. */
    private boolean ploughed(final double x, final double z) {
        final double row = Math.floor(z / ALONG);
        final double drawn = Math.sin(127.1 * Math.floor(x / ACROSS + 0.5 * row) + 311.7 * row) * 43_758.5453;
        return drawn - Math.floor(drawn) < PLOUGHED && Math.abs(x) < RISES;
    }

    @Override
    public double apart(final double usual) {
        return usual / (1 << FINER);
    }

    /** What is laid on it, and its lights. */
    public List<Laying> laid() {
        return Stream.<Laying>concat(slabs.stream().flatMap(slab -> slab.laid(FIELD).stream()), new Lighted(
                PortLaid.RUNWAY, PortLaid.WIDE, FIELD).all().stream()).toList();
    }

    /** What there is to take off from and to land on, as whoever flies there is told. */
    public List<Airstrip> strips() {
        return new PortLaid().strips(FIELD);
    }

    /** It, as a map is made of it. */
    public Relief relief() {
        return new Relief(this, SIDE, DEEP, TILE, APART);
    }

    /** What is added to a height of it to say how high that is over the field, in centimetres. */
    public double datum() {
        return -FIELD * CM;
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        return Optional.of(new Spot(high(across - CM, along) - high(across + CM, along), 2 * CM, high(across, along
                - CM) - high(across, along + CM)).unit());
    }
}
