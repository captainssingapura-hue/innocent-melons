package melons.innocent.frame.trailer.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.LadderFrame;
import melons.innocent.frame.spec.Thicknesses;

import java.util.ArrayList;
import java.util.List;

/**
 * The frame of a trailer that carries a 53 foot container and is nothing but a frame, said as figures: two I-beams all
 * its length, stepped up at the front to a shallow neck that goes into the tunnel under the container's floor and lies
 * on what draws it; crossmembers and slanting braces between them; and a bolster across each end that the container is
 * locked to; legs to stand on, and a guard behind. After a maker's published sheet: its length and
 * its width, how far its pin is behind the front bolster,
 * how its bolsters are shaped, how big its neck's beams are and its main ones, and what is welded to what; where each
 * is, read off the same sheet's drawing to scale, to a centimetre or so.
 *
 * <p>Along it nought is its pin; ahead is more. Chosen: how thick the crossmembers, the plates and the coupler are.
 *
 * @param level how high the underside of its neck's beams is over the ground, the coupler's plate under that
 * @param beam  how big its main beams are
 * @param neck  how big its neck's are
 * @param slid  how many holes its axles are forward from their rearmost place
 * @param down  how far its landing legs are wound down
 * @param thick how thick each kind of part's steel is
 */
public record ContainerTrailerFrame(double level, IBeamSize beam, IBeamSize neck, int slid, double down,
                                    Thicknesses thick)
        implements LadderFrame {

    /** What its two beams a side are called. */
    public static final String NECK = "neck beam";
    public static final String MAIN = "main beam";
    /** How far out the beams' middles are, and the bolsters' ends. */
    private static final double OUT = 45.6;
    private static final double HALF = 121.92;
    private static final double LOCKS = 112.9;
    /** The bolsters, 8 inches along: the front one's rear face, 36 inches ahead of the pin, the rear one's front. */
    private static final double BROAD = 20.32;
    private static final double PIN = 91.44;
    private static final double REAR = -1498.5;
    /** Where all of it ends, the rear guard behind what is left of the main beams under the rear bolster. */
    private static final double END = -1524.05;
    /** How far over the main beams' top the neck's is, and how high the front bolster is, at its front and
     *  its back, what is cut off its corners, and how far up its locks are. */
    private static final double STEP = 8.4;
    private static final double FRONT_HIGH = 25.4;
    private static final double FRONT_LOW = 17;
    private static final double FRONT_CUT = 9;
    private static final double LOCK_UP = 6.4;
    private static final double REAR_HIGH = 20;
    /** How deep under the main beams' top the main crossmembers are, those by the rear axles, and the braces. */
    private static final double DOWN = 4.6;
    private static final double SHALLOW_DOWN = 0.8;
    private static final double BRACE_DOWN = 5.5;
    private static final double BRACE_WIDE = 9.9;
    private static final double BRACE_DEEP = 6.2;
    /** How far a brace's front end is behind the crossmember there. */
    private static final double CLEAR = 1;
    private static final List<Double> NECK_BARS = List.of(-75.5, -113.0, -150.4, -187.7);
    private static final List<Double> LEG_BARS = List.of(-225.2, -251.4);
    private static final List<Double> MAIN_BARS = List.of(-362.4, -473.2, -584.3, -695.2, -806.1, -917.1);
    private static final List<Double> REAR_BARS = List.of(-1031.2, -1112.1, -1193.0, -1274.0, -1355.2, -1436.1);
    private static final List<Double> STIFFENED = List.of(-466.0, -688.0, -910.0, -1126.5, -1295.0, -1416.0);
    private static final double NECK_STIFFENED = -152;

    public ContainerTrailerFrame {
        if (level < beam.high() - neck.high() - STEP + 20) {
            throw new IllegalArgumentException("a trailer's main beams well over the ground: " + level);
        }
        if (slid < 0 || slid >= SlidingAxleFrame.HOLES) {
            throw new IllegalArgumentException("its axles at one of its holes: " + slid);
        }
    }

    /** The one 53 feet long, as high as a tractor's fifth wheel has it. */
    public ContainerTrailerFrame() {
        this(121.25, new IBeamSize(30.45, 10.13, 0.673), new IBeamSize(11.12, 10.13, 1.588), 0, 0,
                new Thicknesses(0.64)
                .with(new FrameParts.IBeamRail(), 0.559).with(new FrameParts.NeckRail(), 0.794)
                .with(new FrameParts.NeckStrap(), 0.95).with(new FrameParts.NeckJoint(), 0.95)
                .with(new FrameParts.ChannelCrossmember(), 0.476).with(new FrameParts.DiagonalBrace(), 0.476)
                .with(new FrameParts.CouplerPlate(), 0.95).with(new FrameParts.CouplerStiffener(), 0.476)
                .with(new FrameParts.FrontBolster(), 0.476).with(new FrameParts.RearBolster(), 0.476)
                .with(new FrameParts.BolsterPlate(), 0.794).with(new FrameParts.HoleStrip(), 0.8)
                .with(new FrameParts.SlidePlate(), 0.95).with(new FrameParts.SlidePad(), 0.6)
                .with(new FrameParts.SlidePinHousing(), 0.95).with(new FrameParts.SpringHanger(), 0.95)
                .with(new FrameParts.LegBracket(), 0.476).with(new FrameParts.GuardBar(), 0.476)
                .with(new FrameParts.LampBox(), 0.3).with(new FrameParts.PlateBoard(), 0.3));
    }

    @Override
    public ContainerTrailerFrame thickened(final Leaf<?> part, final double centimetres) {
        return new ContainerTrailerFrame(level, beam, neck, slid, down, thick.with(part, centimetres));
    }

    /** The same, its axles {@code holes} forward from their rearmost place. */
    public ContainerTrailerFrame slid(final int holes) {
        return new ContainerTrailerFrame(level, beam, neck, holes, down, thick);
    }

    /** The same, its landing legs wound down until they stand on the ground. */
    public ContainerTrailerFrame standing() {
        return new ContainerTrailerFrame(level, beam, neck, slid, down + legs().stands(), thick);
    }

    /** What it stands on in front when nothing draws it. */
    public LandingLegs legs() {
        final double ahead = LEG_BARS.getFirst();
        final double behind = LEG_BARS.getLast();
        return new LandingLegs((ahead + behind) / 2, 71.2, 13.97, 112.7, 40.4, 103.2, 63.5, (ahead - behind) / 2, 32.6,
                down);
    }

    /** What keeps a car from running in under it. */
    public RearGuard guard() {
        return new RearGuard(OUT, 10.26, -1515, END, 121.2, -1513.8, 119.4, 52.8, 62.96);
    }

    /** What its axles hang in. */
    public SlidingAxleFrame axleFrame() {
        return new SlidingAxleFrame(this);
    }

    /** How far out its beams' webs' middles are. */
    public double out() {
        return OUT;
    }

    /** How high the main beams' top is, which the container's corners are level with. */
    public double top() {
        return level + neck.high() - STEP;
    }

    /** How high their bottom is. */
    public double bottom() {
        return top() - beam.high();
    }

    /** Where its beams end, the rear guard's posts against them. */
    public double end() {
        return END + thick.of(new FrameParts.GuardPost());
    }

    /** How its beams step up. */
    public Gooseneck gooseneck() {
        return new Gooseneck(PIN, -154.7, -192, -197.8, -44.6, -290, 12.7, 13.7, 8);
    }

    /** What its pin is in. */
    public CouplerDeck coupler() {
        return new CouplerDeck(level, PIN, gooseneck().strapFrom(), -50, -70, 51.95, new CouplerDeck.Within(
                OUT - gooseneck().strapWide() / 2, 22), new CouplerDeck.Hats(37.5, 12.7, -13, -38, 5),
                OUT - neck.wide() / 2, 7.5, new CouplerDeck.Ribs(11.8, 18.4), 7.5);
    }

    /** The bolster the container's front corners are against, and the one its rear ones stand on. */
    public ContainerBolster front() {
        final double bottom = level - 0.95;
        return new ContainerBolster(ContainerBolster.FRONT, PIN + BROAD, PIN, bottom, bottom + FRONT_HIGH, HALF, LOCKS,
                bottom + LOCK_UP, bottom + FRONT_LOW, FRONT_CUT);
    }

    public ContainerBolster rear() {
        return new ContainerBolster(ContainerBolster.REAR, REAR, REAR - BROAD, top() - REAR_HIGH, top(), HALF, LOCKS,
                top(), top(), 0);
    }

    /** The crossmembers between the neck's beams. */
    public List<CrossChannel> neckBars() {
        return bars("neck crossmember", NECK_BARS, level + neck.high() - neck.flange() - 0.2, 7.5, 5);
    }

    /** Those between the main beams, from the front: two for the landing legs, six more, and six over the axles. */
    public List<CrossChannel> mainBars() {
        final List<CrossChannel> all = new ArrayList<>(bars("landing leg crossmember", LEG_BARS, top() - DOWN, 22,
                6.2));
        all.addAll(bars("main crossmember", MAIN_BARS, top() - DOWN, 22.3, 6.2));
        all.addAll(bars("rear crossmember", REAR_BARS, top() - SHALLOW_DOWN, 12, 5));
        return all;
    }

    private List<CrossChannel> bars(final String name, final List<Double> along, final double top, final double high,
                                    final double flange) {
        final List<CrossChannel> bars = new ArrayList<>();
        for (int k = 0; k < along.size(); k++) {
            bars.add(new CrossChannel(name + " " + (k + 1), along.get(k), top, high, flange));
        }
        return bars;
    }

    /** The braces, one in each bay from the landing legs back to the rear bolster, slanting to and fro. */
    public List<SlantBrace> braces() {
        final List<CrossChannel> bars = mainBars();
        final List<SlantBrace> braces = new ArrayList<>();
        for (int k = LEG_BARS.size() - 1; k < bars.size(); k++) {
            final double back = k + 1 < bars.size() ? bars.get(k + 1).along() : REAR;
            braces.add(new SlantBrace("diagonal brace " + (braces.size() + 1), braces.size() % 2 == 0,
                    bars.get(k).behind() - CLEAR, back, top() - BRACE_DOWN, BRACE_WIDE, BRACE_DEEP));
        }
        return braces;
    }

    /** Where plates stiffen the main beams' webs outside, and the neck's. */
    public List<Double> stiffened() {
        return STIFFENED;
    }

    public double neckStiffened() {
        return NECK_STIFFENED;
    }
}
