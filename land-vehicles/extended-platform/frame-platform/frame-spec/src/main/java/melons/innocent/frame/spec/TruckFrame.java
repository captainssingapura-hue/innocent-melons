package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.existences.FrameParts;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * A truck's ladder frame, said as figures: two open channels, straight and level from end to end but that they come in
 * a little behind the cab, for the engine is let down between them ahead of there; and the crossmembers between them,
 * bolted, not welded, their steel being hardened. After a long-bonneted three-axled tractor's: how big its rails are,
 * how far apart, where they come in, how far they reach past its axles and how high they stand are published; where the
 * crossmembers by its rear axles are, and how big their plates, is read off its maker's drawing from above, to a
 * centimetre or two; and what is ahead of the front axle off that and a picture.
 *
 * <p>Chosen: where the crossmembers under the engine and behind the gearbox are, how many more there are from there
 * back, none further than a metre and a half from the next; how high they all are, those ahead of the driven axles
 * shallow and high up for the propeller shaft to run under; what the engine stands on; and how thick all but the rails
 * is.
 *
 * @param wheelbase how far behind the front axle the middle of its rear ones is, in centimetres
 * @param spread    how far apart its two rear axles are; nought, and it has but one
 * @param ground    how high the bottom of its rails stands over the ground, laden
 * @param rail      how big its rails are
 * @param thick     how thick each kind of part's steel is
 */
public record TruckFrame(double wheelbase, double spread, double ground, ChannelSize rail, Thicknesses thick)
        implements LadderFrame {

    /** The bar just behind the radiator. */
    public static final String RADIATOR = "radiator crossmember";
    /** The bar under the engine's rear, and the crossmember behind the gearbox. */
    public static final String UNDER = "engine crossmember";
    public static final String BEHIND_GEARBOX = "gearbox crossmember";
    /** The rails' front ends, and how far behind the last axle their back ones are. */
    private static final double FRONT = 87.8;
    private static final double BEHIND = 77.85;
    /** How far out the rails' webs are ahead of where they come in, and behind it; and from where to where they do. */
    private static final double ENGINE_OUT = 45;
    private static final double OUT = 42.8;
    private static final double IN_FROM = -160;
    private static final double IN_TO = -200;
    /** Where the crossmembers under the engine and behind the gearbox are. */
    private static final double UNDER_ENGINE = -55;
    private static final double GEARBOX = -320;
    /** How far over the rails' middle those are that a propeller shaft runs under, and how high. */
    private static final double RAISED = 3.5;
    private static final double SHALLOW = 12;
    /** Where the engine's front mounts are and its rear ones, how high they stand, and how far out. */
    private static final double FRONT_MOUNTS = 26.9;
    private static final double REAR_MOUNTS = -78;
    private static final double MOUNTS_UP = 90;
    private static final double MOUNTS_OUT = 37;
    /** How far ahead of each rear axle the one that its springs' hangers are bolted by is. */
    private static final double HANGERS = 60.1;
    /** The least the gearbox's is ahead of the next, or it is left out; and the most any is from the next. */
    private static final double CLOSE = 60;
    private static final double FAR = 150;
    /** The rails' free holes: how far one is from the next, how far their rows are off the middle, how far across. */
    private static final double HOLES = 25;
    private static final double ROW = 7.5;
    private static final double HOLE = 1.7;

    public TruckFrame {
        if (spread < 0 || wheelbase - spread / 2 < 340) {
            throw new IllegalArgumentException("a truck's rear axles 3.4 m behind its front one at least: "
                    + wheelbase);
        }
    }

    /** The long sleeper tractor's, its rear axles driven both. */
    public TruckFrame() {
        this(587.5, 129.5);
    }

    /** One with rails and plates as that has, its axles elsewhere. */
    public TruckFrame(final double wheelbase, final double spread) {
        this(wheelbase, spread, 73.8, new ChannelSize(28.7, 8.5, 1.2), new Thicknesses(0.8)
                .with(new FrameParts.ChannelRail(), 1.1).with(new FrameParts.FrontHorn(), 1.2)
                .with(new FrameParts.SpringHanger(), 1.2).with(new FrameParts.DamperBracket(), 1.2)
                .with(new FrameParts.SpringSeat(), 1.2).with(new FrameParts.PanhardBracket(), 1.2)
                .with(new FrameParts.ExhaustFluidTankBracket(), 0.5).with(new FrameParts.BatteryBearer(), 0.4)
                .with(new FrameParts.CouplingAngle(), 0.97).with(new FrameParts.CouplingPlate(), 0.95));
    }

    @Override
    public TruckFrame thickened(final Leaf<?> part, final double centimetres) {
        return new TruckFrame(wheelbase, spread, ground, rail, thick.with(part, centimetres));
    }

    /** Where its rear axles are along it, the first first. */
    public List<Double> axles() {
        return spread == 0 ? List.of(-wheelbase) : List.of(-wheelbase + spread / 2, -wheelbase - spread / 2);
    }

    /** Where its rails' front ends are. */
    public double front() {
        return FRONT;
    }

    /** Where their back ends are. */
    public double back() {
        return axles().getLast() - BEHIND;
    }

    /** A rail's flanges' edges and its web's outer side, out from the frame's middle. */
    public Edges across() {
        return new Edges(List.of(web(FRONT, ENGINE_OUT), web(IN_FROM, ENGINE_OUT), web(IN_TO, OUT), web(back(), OUT)));
    }

    /** How far out a rail's web's inner side is at {@code along}. */
    public double inside(final double along) {
        return across().at(along).far() - thick.of(new FrameParts.ChannelRail());
    }

    /** How high the rails' own middle is over the ground. */
    public double middle() {
        return ground + rail.high() / 2;
    }

    /** The holes through a rail's web: an oval one ahead of the axle, and two rows of free ones behind the cab. */
    public List<Hole> holes() {
        final List<Hole> all = new ArrayList<>(List.of(new Hole(36, 0, 12, 8)));
        for (double along = IN_TO - HOLES / 2; along > back() + HOLES / 2; along -= HOLES) {
            if (free(along)) {
                all.add(new Hole(along, ROW, HOLE));
                all.add(new Hole(along, -ROW, HOLE));
            }
        }
        return all;
    }

    /** The crossmembers bolted by plates over and under them, from the front. */
    public List<GussetedCrossmember> crossmembers() {
        final GussetSize small = new GussetSize(23.3, 13, 19.7, 2, 3.7);
        final double hangers = axles().getFirst() + HANGERS;
        final List<GussetedCrossmember> all = new ArrayList<>();
        if (GEARBOX - hangers >= CLOSE) {
            all.add(new GussetedCrossmember(BEHIND_GEARBOX, new FrameParts.GearboxCrossmember(), GEARBOX, RAISED, 13,
                    SHALLOW, small));
            middles(hangers).forEach(along -> all.add(new GussetedCrossmember("middle crossmember "
                    + all.size(), new FrameParts.MiddleCrossmember(), along, RAISED, 13, SHALLOW, small)));
        }
        all.add(new GussetedCrossmember("first axle crossmember", new FrameParts.AxleCrossmember(), hangers, RAISED, 13,
                SHALLOW, small));
        if (spread > 0) {
            all.add(new GussetedCrossmember("second axle crossmember", new FrameParts.AxleCrossmember(),
                    axles().getLast() + HANGERS, 0, 13, 19, new GussetSize(33.5, 13, 23.2, 3, 2.5)));
        }
        return all;
    }

    /** The one the first rear axle's springs' hangers are bolted by, which the frame is put together from. */
    public GussetedCrossmember root() {
        return crossmembers().stream().filter(c -> c.kind() instanceof FrameParts.AxleCrossmember).findFirst()
                .orElseThrow();
    }

    /** The closed bars between the rails: two dipping deep, and those the batteries' box stands on. */
    public List<Crossmember> dipped() {
        final List<Crossmember> all = new ArrayList<>(List.of(
                dipped(RADIATOR, new FrameParts.RadiatorCrossmember(), 74),
                dipped(UNDER, new FrameParts.EngineCrossmember(), UNDER_ENGINE)));
        for (final double along : hung().bearers()) {
            all.add(new Crossmember("battery bearer " + (all.size() - 1), new FrameParts.BatteryBearer(), along, 6, 4,
                    1, Crossmember.Met.BOLTED));
        }
        return all;
    }

    private Crossmember dipped(final String name, final Leaf<?> kind, final double along) {
        return new Crossmember(name, kind, along, 14, 8, 1.5, 22, 22, 4, List.of(new Hole(-9, 0, 3),
                new Hole(9, 0, 3)), Crossmember.Met.BOLTED);
    }

    /** What its engine's mounts stand on, the front ones first. */
    public List<MountShelf> mounts() {
        return List.of(new MountShelf("front engine mount bracket", FRONT_MOUNTS, MOUNTS_UP, MOUNTS_OUT, 6, 12, 12),
                new MountShelf("rear engine mount bracket", REAR_MOUNTS, MOUNTS_UP, MOUNTS_OUT, 6, 12, 12));
    }

    /** What is across its very front. */
    public BumperBar bumper() {
        return new BumperBar(118.5, 66, new ChannelSize(17, 8.5, 1), Stream.concat(Stream.of(new Hole(0, 0, 8, 5)),
                DoubleStream.of(-40, -19, 19, 40).mapToObj(x -> new Hole(x, 0, 15, 6.5))).toList());
    }

    /** What its exhaust is carried by. */
    public ExhaustMounts exhaust() {
        return new ExhaustMounts(axles().getFirst());
    }

    /** What its tanks and its batteries are carried by. */
    public HungMounts hung() {
        return new HungMounts(axles().getFirst(), crossmembers().stream().map(GussetedCrossmember::along).toList());
    }

    /** What it draws its trailer by is carried by, over two driven axles; over one it is not worked out. */
    public Optional<CouplingMounts> coupling() {
        return spread == 0 ? Optional.empty() : Optional.of(new CouplingMounts(axles().getFirst()));
    }

    /** What closes it at its back. */
    public EndBar end() {
        return new EndBar(back(), 20, 1, 17.3, 5.2);
    }

    /** What its front axle is carried by. */
    public SteerMounts steer() {
        return new SteerMounts();
    }

    /** What each of its rear axles is carried by, the first first. */
    public List<TandemMounts> rear() {
        return spread == 0 ? List.of(new TandemMounts("rear ", axles().getFirst()))
                : List.of(new TandemMounts("first rear ", axles().getFirst()),
                        new TandemMounts("second rear ", axles().getLast()));
    }

    /** What carries its right rail on ahead to the bumper's crossmember, and its spring's front hanger under it. */
    public Horn horn() {
        return new Horn(ENGINE_OUT + 0.02, rail.high() / 2);
    }

    /** As many as leave none too far from the next, evenly between the gearbox's and the one at {@code hangers}. */
    private List<Double> middles(final double hangers) {
        final int gaps = (int) Math.ceil((GEARBOX - hangers) / FAR);
        final List<Double> all = new ArrayList<>();
        for (int k = 1; k < gaps; k++) {
            all.add(GEARBOX + (hangers - GEARBOX) * k / gaps);
        }
        return all;
    }

    /** Whether no crossmember's plates are at {@code along}. */
    private boolean free(final double along) {
        return crossmembers().stream().allMatch(c -> Math.abs(c.along() - along) > c.gussets().foot() / 2 + HOLE)
                && hung().bearers().stream().allMatch(b -> Math.abs(b - along) > 6 + HOLE)
                && along > back() + end().broad() + HOLE;
    }

    private Station web(final double along, final double out) {
        return new Station(along, out - rail.flange(), out);
    }
}
