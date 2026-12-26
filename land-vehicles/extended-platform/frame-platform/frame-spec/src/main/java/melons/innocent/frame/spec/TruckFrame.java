package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.existences.FrameParts;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;

/**
 * A truck's ladder frame, said as figures: two open channels, straight and level from end to end but that they come
 * in a little behind the cab, for the engine is let down between them ahead of there; and the crossmembers between
 * them, bolted, not welded, their steel being hardened. After a long-bonneted three-axled tractor's: how big its
 * rails are, how far apart, where they come in, how far they reach past its axles and how high they stand are
 * published; where the crossmembers by its rear axles are, and how big their plates, is read off its maker's drawing
 * from above, to a centimetre or two; and what is ahead of the front axle off that and a picture, but that its rails
 * end 4 cm sooner there than published, for its fan is low between their ends.
 *
 * <p>Chosen: where the crossmembers under the engine and behind the gearbox are, how many more there are from there
 * back, none further than a metre and a half from the next; how high they all are, those ahead of the driven axles
 * shallow and high up for the propeller shaft to run under; what the engine stands on; and how thick all but the
 * rails is.
 *
 * @param wheelbase how far behind the front axle the middle of its rear ones is, in centimetres
 * @param spread    how far apart its two rear axles are; nought, and it has but one
 * @param tail      what it is behind the last of them, and what for
 * @param ground    how high the bottom of its rails stands over the ground, laden
 * @param rail      how big its rails are
 * @param thick     how thick each kind of part's steel is
 * @param carries   what cab it is made for
 */
public record TruckFrame(double wheelbase, double spread, TruckTail tail, double ground, ChannelSize rail,
                         Thicknesses thick, CabKind carries) implements LadderFrame {

    /** The bar the radiator stands on, low between the horns. */
    public static final String RADIATOR = "radiator crossmember";
    /** The bar under the engine's rear, and the crossmember behind the gearbox. */
    public static final String UNDER = "engine crossmember";
    public static final String BEHIND_GEARBOX = "gearbox crossmember";
    /** What each between that and the first axle's is called, but for its number. */
    public static final String MIDDLE = "middle crossmember ";
    /** The rails' front ends, just behind the fan's shroud. */
    private static final double FRONT = 83.5;
    /** How far out the rails' webs are ahead of where they come in, and behind it; and where they begin to and have. */
    private static final double ENGINE_OUT = 45;
    private static final double OUT = 42.8;
    private static final double IN_FROM = -160;
    private static final double IN_TO = -200;
    /** Where the bar under the engine is. */
    private static final double UNDER_ENGINE = -55;
    /** Where the engine's front mounts are and its rear ones, how high they stand, and how far out. */
    private static final double FRONT_MOUNTS = 26.9;
    private static final double REAR_MOUNTS = -78;
    private static final double MOUNTS_UP = 86;
    private static final double MOUNTS_OUT = 38.2;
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
        this(TruckKind.TRACTOR);
    }

    /** That of a truck of a {@code kind}. */
    public TruckFrame(final TruckKind kind) {
        this(kind.wheelbase(), kind.spread(), kind.tail());
    }

    /** A tractor's, its axles elsewhere. */
    public TruckFrame(final double wheelbase, final double spread) {
        this(wheelbase, spread, new TruckTail());
    }

    /** One with rails and plates as the tractor has, its axles and its ends elsewhere. */
    public TruckFrame(final double wheelbase, final double spread, final TruckTail tail) {
        this(wheelbase, spread, tail, 73.8, new ChannelSize(28.7, 8.5, 1.2), new Thicknesses(0.8)
                .with(new FrameParts.ChannelRail(), 1.1).with(new FrameParts.FrontHorn(), 1.2)
                .with(new FrameParts.SpringHanger(), 1.2).with(new FrameParts.DamperBracket(), 1.2)
                .with(new FrameParts.SpringSeat(), 1.2).with(new FrameParts.PanhardBracket(), 1.2)
                .with(new FrameParts.ExhaustFluidTankBracket(), 0.5).with(new FrameParts.BatteryBearer(), 0.4)
                .with(new FrameParts.BatteryTray(), 0.5).with(new FrameParts.CabMount(), 1)
                .with(new FrameParts.CouplingAngle(), 0.97).with(new FrameParts.CouplingPlate(), 0.95), CabKind.DAY);
    }

    /** The same, made for a cab of a {@code kind}. */
    public TruckFrame carrying(final CabKind kind) {
        return new TruckFrame(wheelbase, spread, tail, ground, rail, thick, kind);
    }

    @Override
    public TruckFrame thickened(final Leaf<?> part, final double centimetres) {
        return new TruckFrame(wheelbase, spread, tail, ground, rail, thick.with(part, centimetres), carries);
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
        return axles().getLast() - tail.behind();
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
        return new TruckCrossmembers(axles(), back()).all();
    }

    /** The one the first rear axle's springs' hangers are bolted by, which the frame is put together from. */
    public GussetedCrossmember root() {
        return crossmembers().stream().filter(c -> c.kind() instanceof FrameParts.AxleCrossmember).findFirst()
                .orElseThrow();
    }

    /** The closed bars between the rails: one dipping deep, and those the batteries' box stands on. */
    public List<Crossmember> dipped() {
        final List<Crossmember> all = new ArrayList<>(List.of(
                new Crossmember(UNDER, new FrameParts.EngineCrossmember(), UNDER_ENGINE, 14, 8, 1.5, 41, 20, 1.5,
                        List.of(new Hole(-9, 0, 3), new Hole(9, 0, 3)), Crossmember.Met.BOLTED)));
        for (final double along : hung().bearers()) {
            all.add(new Crossmember("battery bearer " + all.size(), new FrameParts.BatteryBearer(), along, 6, 4,
                    1, Crossmember.Met.BOLTED));
        }
        return all;
    }

    /** What its radiator stands in, between its horns. */
    public RadiatorSling sling() {
        return new RadiatorSling(95.5, 52.94, 10, 7, 59.48, 92, 49);
    }

    /** What its engine's mounts stand on, the front ones first. */
    public List<MountShelf> mounts() {
        return List.of(new MountShelf("front engine mount bracket", FRONT_MOUNTS, MOUNTS_UP, MOUNTS_OUT, 4.2, 12, 9.5),
                new MountShelf("rear engine mount bracket", REAR_MOUNTS, MOUNTS_UP, MOUNTS_OUT, 4.2, 12, 9.5));
    }

    /** What is across its very front. */
    public BumperBar bumper() {
        return new BumperBar(118.5, 66, new ChannelSize(17, 8.5, 1), Stream.concat(Stream.of(new Hole(0, 0, 8, 5)),
                DoubleStream.of(-40, -19, 19, 40).mapToObj(x -> new Hole(x, 0, 15, 6.5))).toList(), 55, 40, 62.6);
    }

    /** What its exhaust is carried by. */
    public ExhaustMounts exhaust() {
        return new ExhaustMounts(axles().getFirst());
    }

    /** What its tanks and its batteries are carried by. */
    public HungMounts hung() {
        return new HungMounts(axles().getFirst(), crossmembers().stream().map(GussetedCrossmember::along).toList(),
                tail.draws());
    }

    /**
     * What it draws its trailer by is carried by, if it does, over two driven axles; over one it is not worked out.
     */
    public Optional<CouplingMounts> coupling() {
        return spread == 0 || !tail.draws() ? Optional.empty() : Optional.of(new CouplingMounts(axles().getFirst()));
    }

    /** What a body is held to it by, if it carries one. */
    public Optional<BodyMounts> body() {
        return tail.draws() ? Optional.empty() : Optional.of(new BodyMounts(axles(), back()));
    }

    /** What its cab is held to it by. */
    public CabMounts cab() {
        return new CabMounts(carries);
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

    /** Whether no crossmember's plates and none of what holds a body or the cab are at {@code along}. */
    private boolean free(final double along) {
        return crossmembers().stream().allMatch(c -> Math.abs(c.along() - along) > c.gussets().foot() / 2 + HOLE)
                && hung().bearers().stream().allMatch(b -> Math.abs(b - along) > 6 + HOLE)
                && Stream.concat(body().stream().flatMap(b -> b.taken().stream()), cab().taken().stream())
                        .allMatch(b -> Math.abs(b.along() - along) > b.wide() / 2 + HOLE)
                && along > back() + end().broad() + HOLE;
    }

    private Station web(final double along, final double out) {
        return new Station(along, out - rail.flange(), out);
    }
}
