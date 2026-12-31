package melons.innocent.maps.airfield;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;

/**
 * The airfield's land, 9.6 km across and 12.8 km along: a level field in its middle, and round it hills with woods, all
 * of them waves, on ground that rises outward. Straight on from both ends of the runway, and before the foot of the
 * strip in the hills, they are lower, so that an aeroplane comes in and climbs out over them.
 *
 * @param out what is laid on it
 */
public record AirfieldLand(Laidout out) implements Heights {

    /** How far it reaches from edge to edge, how large its tiles are and how far apart their points, in centimetres. */
    private static final double SIDE = 960_000;
    private static final double DEEP = 1_280_000;
    private static final double TILE = 32_000;
    private static final double APART = 2_000;
    /** How many times finer than that it is drawn and driven on, as halvings: a point each two metres and a half. */
    private static final int FINER = 3;
    private static final double CM = 100;
    // the rest in metres
    /** How high the field is over where the land begins. */
    private static final double FIELD = 120;
    /** How far to either side and along the field is level, and over how far the hills come up from there. */
    private static final double LEVEL = 520;
    private static final double LONG = 1_300;
    private static final double EASES = 700;
    /** How far to either side of the runway's line they are lower, over how far, and how much is left of them there. */
    private static final double LOW = 250;
    private static final double LOWERS = 700;
    private static final double LEFT = 0.12;
    /** From how far out the ground rises, over how far, and how high. */
    private static final double RISES = 1_700;
    private static final double BROAD = 3_200;
    private static final double TALL = 150;
    /** How far beside the strip in the hills the land is as that is. */
    private static final double BESIDE = 14;
    private static final double BLENDS = 130;
    /** How far under a slab the land is, so that it is nowhere seen through it. */
    private static final double UNDER = 0.3;
    /** How gentle the ground is, of one that is level, for woods, for grass and for any earth to lie on it. */
    private static final double WOODED = 0.93;
    private static final double GRASSED = 0.86;
    private static final double EARTHED = 0.75;

    /** With all that is laid on it. */
    public AirfieldLand() {
        this(new Laidout());
    }

    @Override
    public double high(final double across, final double along) {
        final double x = across / CM;
        final double z = along / CM;
        final Slab hill = out.hills();
        final double off = share((hill.outside(x, z) - BESIDE) / BLENDS);
        final double high = off >= 1 ? natural(x, z) : hill.high(x, z) + off * (natural(x, z) - hill.high(x, z));
        final boolean dug = out.all().stream().anyMatch(slab -> slab.dug(x, z));
        return (FIELD + high - (dug ? UNDER : 0)) * CM;
    }

    /** How high it is over the field with nothing laid there. */
    private double natural(final double x, final double z) {
        final double out = Math.hypot(Math.max(0, Math.abs(x) - LEVEL), Math.max(0, Math.abs(z) - LONG));
        final double hills = share(out / EASES);
        if (hills == 0) {
            return 0;
        }
        final double runway = LEFT + (1 - LEFT) * share((Math.abs(x) - LOW) / LOWERS);
        final Spot foot = this.out.hill();
        final double before = x > foot.across() ? 1 : LEFT * 2 + (1 - LEFT * 2) * share((Math.abs(z - foot.along()) -
                LOW) / LOWERS);
        return hills * (Math.min(runway, before) * (HALF + waves(x, z)) + TALL * runway * share((Math.hypot(x, z / 1.3)
                - RISES) / BROAD));
    }

    /** What the waves go up and down from, so that hardly any of them goes under the field. */
    private static final double HALF = 55;

    private double waves(final double x, final double z) {
        return 42 * Math.sin(x / 430 + 1.3) * Math.cos(z / 520 + 0.4) + 22 * Math.sin((x + 0.6 * z) / 240)
                + 6 * Math.sin((0.5 * x - z) / 90 + 2);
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
        return upward >= WOODED && wooded(x, z) ? Ground.FOREST : cover(high, upward);
    }

    /** Woods in patches in the hills, none near where anything flies low. */
    private boolean wooded(final double x, final double z) {
        final boolean field = Math.abs(x) < LEVEL + 200 && Math.abs(z) < LONG + 900;
        return !field && out.hills().outside(x, z) > 180 && Math.sin(x / 210 + 1.9 * Math.sin(z / 370)) + Math.cos(z /
                260 - 1.3 * Math.sin(x / 480)) + 0.5 * Math.sin((x + z) / 77) > 0.75;
    }

    @Override
    public double apart(final double usual) {
        return usual / (1 << FINER);
    }

    /** What is laid on it. */
    public List<Laying> laid() {
        return out.all().stream().<Laying>flatMap(slab -> slab.laid(FIELD).stream()).toList();
    }

    /** What there is to take off from and to land on, as whoever flies there is told. */
    public List<Airstrip> strips() {
        return out.strips(FIELD);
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
