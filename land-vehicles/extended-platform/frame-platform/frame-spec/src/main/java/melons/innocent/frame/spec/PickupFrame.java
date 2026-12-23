package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.existences.FrameParts;

import java.util.List;
import java.util.stream.Stream;

/**
 * The light pickup's ladder frame, said as figures: four doors and a short bed. Its rails' lines are read off published
 * drawings of a light pickup's bare frame, to about a centimetre; the front ones placed from the front axle, the back
 * ones from the rear axle, so only the straight piece between them is longer or shorter with the wheelbase.
 *
 * <p>What is not published is chosen here: how thick each kind of part is, the bends and the laps; how high it stands;
 * every hole, and where the cab's crossmembers and middle mount are under a cab of four doors.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 * @param pressed   how the rails are pressed and closed
 * @param thick     how thick each kind of part's steel is
 * @param kind      which rear axle it is made for
 */
public record PickupFrame(double wheelbase, double ground, Pressed pressed, Thicknesses thick, RearKind kind) {

    /** As the pickup has it: on tyres 87 cm high, every part 5 mm thick until it is given its own; for {@code kind}. */
    public PickupFrame(final RearKind kind) {
        this(369.4, 35, new Pressed(0.5, 1.8), new Thicknesses(0.5), kind);
    }

    /** One for an independent rear axle. */
    public PickupFrame(final double wheelbase, final double ground, final Pressed pressed, final Thicknesses thick) {
        this(wheelbase, ground, pressed, thick, RearKind.INDEPENDENT);
    }

    /** The pickup's, for an independent rear axle. */
    public PickupFrame() {
        this(RearKind.INDEPENDENT);
    }

    /** The same, {@code part} {@code centimetres} thick: as wide and as deep outside, so only its walls change. */
    public PickupFrame thickened(final Leaf<?> part, final double centimetres) {
        return new PickupFrame(wheelbase, ground, pressed, thick.with(part, centimetres), kind);
    }

    /** The same, made for {@code other} kind of rear axle. */
    public PickupFrame on(final RearKind other) {
        return new PickupFrame(wheelbase, ground, pressed, thick, other);
    }

    /** The rail's inner and outer sides, out from the frame's middle. */
    public Edges across() {
        final double r = -wheelbase;
        return new Edges(List.of(new Station(77.6, 37.9, 47.9), new Station(23, 38.5, 47.9),
                new Station(-35.6, 41, 48.4), new Station(-98, 50.3, 59.6), new Station(-125, 50.4, 60.6),
                new Station(r + 98, 50.4, 60.6), new Station(r + 82, 49.5, 59), new Station(r + 46.5, 41.7, 52.5),
                new Station(r + 27, 41.7, 48.6), new Station(r, 41.4, 48.6), new Station(r - 89, 41.4, 48.6)));
    }

    /** The rail's bottom and top, over the ground. */
    public Edges upright() {
        final double r = -wheelbase;
        return new Edges(List.of(over(77.6, 14.7, 23.9), over(40, 13, 29.2), over(0, 20.4, 35.8),
                over(-43, 7.5, 26.5), over(-64.1, 2.2, 20.9), over(-95.7, 0, 20.2), over(r + 146.8, 0, 20.2),
                over(r + 109.2, 0.6, 21.5), over(r + 81, 11, 30.1), over(r + 58.2, 19.1, 36.3),
                over(r + 35.3, 23.8, 36.3), over(r, 26.1, 36.4), over(r - 89, 26.1, 36.4)));
    }

    /**
     * The rail's middle piece: all of the rail that is straight and level, whatever the wheelbase. The crossmembers
     * under the cab dip between the rails, for the propeller shaft to go over them.
     */
    public MiddlePiece middle() {
        final double from = -125;
        final double to = -wheelbase + 147;
        final double length = from - to;
        return new MiddlePiece(from, to, 10,
                List.of(new Hole(from - 0.17 * length, 0, 3.6), new Hole(from - 0.57 * length, 2.5, 7, 5),
                        new Hole(from - 0.70 * length, 0, 3.6), new Hole(from - 0.30 * length, -7, 3, 1.2),
                        new Hole(from - 0.80 * length, -7, 3, 1.2)),
                List.of(new Hole(from - 0.17 * length, 0, 2), new Hole(from - 0.70 * length, 0, 2)),
                List.of(new Crossmember("front cab crossmember", new FrameParts.CabCrossmember(),
                        from - 0.25 * length, 7.8, 7.8, 3.9, 5, 18, List.of(), Crossmember.Met.THROUGH),
                        new Crossmember("rear cab crossmember", new FrameParts.CabCrossmember(),
                                from - 0.78 * length, 9.9, 7.8, 3.9, 5, 18, List.of(), Crossmember.Met.THROUGH)),
                from - 0.42 * length);
    }

    /** The rail's front piece: what it carries and is joined by where the drawings have it, its holes chosen. */
    public EndPiece front() {
        final MiddlePiece middle = middle();
        return new EndPiece(77.6, middle.from() - middle.lapped(), middle.from(), 4,
                List.of(new Hole(60, 0, 3), new Hole(-28, 0.5, 5.6), new Hole(-82, 0, 3.6),
                        new Hole(-112, -7, 3, 1.2)),
                List.of(new Hole(60, 0, 2), new Hole(-82, 0, 2)),
                mounted(Stream.concat(Stream.of(new Mount(frontBodyMount().name(), frontBodyMount().along(), true),
                        new Mount("front cab mount", -60.1, true),
                        new Mount(EngineShelf.NAME, engineShelf().along(), false)),
                        suspension().mounts().stream()).toList(),
                        frontCrossmembers()));
    }

    /** The rail's rear piece: likewise. */
    public EndPiece rear() {
        final MiddlePiece middle = middle();
        final double r = -wheelbase;
        return new EndPiece(r - 89, middle.to() + middle.lapped(), middle.to(), 4,
                List.of(new Hole(r + 122, 0, 3.6), new Hole(r + 104, -7, 3, 1.2), new Hole(r + 18, 0, 5, 3),
                        new Hole(r - 22, 0, 3), new Hole(r - 60, -2.5, 3, 1.2)),
                List.of(new Hole(r + 122, 0, 2), new Hole(r - 22, 0, 2)),
                mounted(Stream.concat(Stream.of(new Mount("front bed mount", r + 135.6, true),
                        new Mount("middle bed mount", r + 88.6, true), new Mount("rear bed mount", r - 77.1, true)),
                        rearSuspension().mounts().stream()).toList(), rearCrossmembers()));
    }

    /** What carries the radiator's support, and later the front of the body. */
    public BodyMount frontBodyMount() {
        return new BodyMount("front body mount", 51, 53, ground + 25, 9, 6.5, 1.4);
    }

    /** What the engine's mounts stand on: where the light pickup's six cylinders come to. */
    public EngineShelf engineShelf() {
        return new EngineShelf(-5.3, 28, ground + 26, 9, 23, 6, 2.5);
    }

    /** What a front differential is hung by, all on the engine's crossmember: two ahead of it and one behind. */
    public List<MountEye> differentialEyes() {
        return List.of(new MountEye("left", -12, ground + 15, -10.4), new MountEye("right", 14, ground + 15, -10.4),
                new MountEye("rear", -20.5, ground + 16.5, -26));
    }

    /** What the front anti-roll bar turns in, ahead of the front crossmember and under the rails. */
    public BarBracket antiRollBar() {
        return new BarBracket("front anti-roll bar brackets", "front crossmember", 26, ground + 10.1, 42.5, 3, 4);
    }

    /** What the front suspension is carried by. */
    public FrontMounts suspension() {
        return new FrontMounts(ground);
    }

    /** What the rear suspension is carried by, of the kind it is made for. */
    public RearMounts rearSuspension() {
        return switch (kind) {
            case INDEPENDENT -> new IndependentMounts(-wheelbase, ground);
            case LEAF -> new LeafMounts(-wheelbase, ground);
        };
    }

    /**
     * The crossmembers between the front rails, from the front: where they are and how wide, as the drawings have them;
     * how high, how far they dip under the engine and the gearbox, and their holes, chosen.
     */
    public List<Crossmember> frontCrossmembers() {
        return List.of(new Crossmember("front crossmember", new FrameParts.FrontCrossmember(), 28.6, 16.7, 8, 1.5, 6, 14,
                        List.of(new Hole(-12, 0, 3), new Hole(0, 0, 5, 3), new Hole(12, 0, 3)),
                        Crossmember.Met.WELDED),
                new Crossmember("engine crossmember", new FrameParts.EngineCrossmember(), -18.2, 8.3, 6, 1.2, 9, 20,
                        List.of(new Hole(-9, 0, 2), new Hole(0, 0, 2.5), new Hole(9, 0, 2)), Crossmember.Met.WELDED),
                new Crossmember("gearbox crossmember", new FrameParts.GearboxCrossmember(), -104.9, 8, 5, 1, 6, 12,
                        List.of(new Hole(-26, 0, 5, 2), new Hole(-6, 0, 5, 2), new Hole(6, 0, 5, 2),
                                new Hole(26, 0, 5, 2)), Crossmember.Met.BOLTED));
    }

    /** The crossmembers between the rear rails, from the front: likewise. */
    public List<Crossmember> rearCrossmembers() {
        final double r = -wheelbase;
        final List<Hole> few = List.of(new Hole(-22, 0, 2), new Hole(22, 0, 2));
        return List.of(new Crossmember("axle crossmember", new FrameParts.AxleCrossmember(), r + 43.3, 8.6, 8, 1.2, 0,
                        0, List.of(new Hole(-28, 0, 2.5), new Hole(-10, 0, 2.5), new Hole(10, 0, 2.5),
                        new Hole(28, 0, 2.5)), Crossmember.Met.WELDED),
                new Crossmember("front spare wheel crossmember", new FrameParts.SpareWheelCrossmember(), r - 37.5, 6.3,
                        6, 1, 0, 0, few, Crossmember.Met.WELDED),
                new Crossmember("rear spare wheel crossmember", new FrameParts.SpareWheelCrossmember(), r - 77.1, 6.7,
                        6, 1, 0, 0, few, Crossmember.Met.WELDED));
    }

    /** All eight, from the front. */
    public List<Crossmember> crossmembers() {
        return Stream.of(frontCrossmembers(), middle().crossmembers(), rearCrossmembers()).flatMap(List::stream)
                .toList();
    }

    /** {@code mounts}, and where {@code crossmembers} meet a rail's inner side. */
    private List<Mount> mounted(final List<Mount> mounts, final List<Crossmember> crossmembers) {
        return Stream.concat(mounts.stream(), crossmembers.stream().map(c -> new Mount(c.name(), c.along(), false)))
                .toList();
    }

    private Station over(final double along, final double bottom, final double top) {
        return new Station(along, ground + bottom, ground + top);
    }
}
