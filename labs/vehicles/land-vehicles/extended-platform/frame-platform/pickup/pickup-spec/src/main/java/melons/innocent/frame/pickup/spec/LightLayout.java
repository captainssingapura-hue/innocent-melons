package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Edges;
import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.Mount;
import melons.innocent.frame.spec.Station;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The light pickup's ladder frame, said as figures: four doors and a short bed. Its rails' lines are read off published
 * drawings of a light pickup's bare frame, to about a centimetre; the front ones placed from the front axle, the back
 * ones from the rear axle, so only the straight piece between them is longer or shorter with the wheelbase.
 *
 * <p>What is not published is chosen here: the laps; every hole; and where the cab's crossmembers and middle mount are
 * under a cab of four doors. The crossmembers are where the drawings have them and as wide; how high, how far they dip
 * under the engine and the gearbox, and under the cab for the propeller shaft to go over them, is chosen.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 */
record LightLayout(double wheelbase, double ground) implements FrameLayout {

    @Override
    public Edges across() {
        final double r = -wheelbase;
        return new Edges(List.of(new Station(77.6, 37.9, 47.9), new Station(23, 38.5, 47.9),
                new Station(-35.6, 41, 48.4), new Station(-98, 50.3, 59.6), new Station(-125, 50.4, 60.6),
                new Station(r + 98, 50.4, 60.6), new Station(r + 82, 49.5, 59), new Station(r + 46.5, 41.7, 52.5),
                new Station(r + 27, 41.7, 48.6), new Station(r, 41.4, 48.6), new Station(r - 89, 41.4, 48.6)));
    }

    @Override
    public Edges upright() {
        final double r = -wheelbase;
        return new Edges(List.of(over(77.6, 14.7, 23.9), over(40, 13, 29.2), over(0, 20.4, 35.8),
                over(-43, 7.5, 26.5), over(-64.1, 2.2, 20.9), over(-95.7, 0, 20.2), over(r + 146.8, 0, 20.2),
                over(r + 109.2, 0.6, 21.5), over(r + 81, 11, 30.1), over(r + 58.2, 19.1, 36.3),
                over(r + 35.3, 23.8, 36.3), over(r, 26.1, 36.4), over(r - 89, 26.1, 36.4)));
    }

    @Override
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

    @Override
    public EndPiece front(final List<Mount> carried) {
        final MiddlePiece middle = middle();
        return new EndPiece(77.6, middle.from() - middle.lapped(), middle.from(), 4,
                List.of(new Hole(60, 0, 3), new Hole(-28, 0.5, 5.6), new Hole(-82, 0, 3.6),
                        new Hole(-112, -7, 3, 1.2)),
                List.of(new Hole(60, 0, 2), new Hole(-82, 0, 2)),
                Stream.concat(Stream.of(new Mount(frontBodyMount().name(), frontBodyMount().along(), true),
                        new Mount("front cab mount", -60.1, true)), carried.stream()).toList());
    }

    @Override
    public EndPiece rear(final List<Mount> carried) {
        final MiddlePiece middle = middle();
        final double r = -wheelbase;
        return new EndPiece(r - 89, middle.to() + middle.lapped(), middle.to(), 4,
                List.of(new Hole(r + 122, 0, 3.6), new Hole(r + 104, -7, 3, 1.2), new Hole(r + 18, 0, 5, 3),
                        new Hole(r - 22, 0, 3), new Hole(r - 60, -2.5, 3, 1.2)),
                List.of(new Hole(r + 122, 0, 2), new Hole(r - 22, 0, 2)),
                Stream.concat(Stream.of(new Mount("front bed mount", r + 135.6, true),
                        new Mount("middle bed mount", r + 88.6, true), new Mount("rear bed mount", r - 77.1, true)),
                        carried.stream()).toList());
    }

    @Override
    public BodyMount frontBodyMount() {
        return new BodyMount("front body mount", 51, 53, ground + 25, 9, 6.5, 1.4);
    }

    @Override
    public FrontMounts suspension() {
        return new FrontMounts(ground);
    }

    @Override
    public RearMounts rearMounts(final RearKind kind) {
        return switch (kind) {
            case INDEPENDENT -> new IndependentMounts(-wheelbase, ground);
            case LEAF -> new LeafMounts(-wheelbase, ground);
        };
    }

    /**
     * The engine's mounts are where the light pickup's six cylinders come to; the differential's eyes all on the
     * engine's crossmember, two ahead of it and one behind; the bar ahead of the front one and under the rails.
     */
    @Override
    public Fittings fittings() {
        return new Fittings(new EngineShelf(-5.3, 28, ground + 26, 9, 23, 6, 2.5),
                List.of(new MountEye("left", -12, ground + 15, -10.4), new MountEye("right", 14, ground + 15, -10.4),
                        new MountEye("rear", -20.5, ground + 16.5, -26)),
                Optional.of(new BarBracket("front anti-roll bar brackets", "front crossmember", 26, ground + 10.1, 42.5,
                        3, 4)), new LightSlung(wheelbase, ground).all());
    }

    @Override
    public List<Crossmember> frontCrossmembers() {
        return List.of(new Crossmember("front crossmember", new FrameParts.FrontCrossmember(), 28.6, 16.7, 8, 1.5, 6,
                        14, List.of(new Hole(-12, 0, 3), new Hole(0, 0, 5, 3), new Hole(12, 0, 3)),
                        Crossmember.Met.WELDED),
                new Crossmember("engine crossmember", new FrameParts.EngineCrossmember(), -18.2, 8.3, 6, 1.2, 9, 20,
                        List.of(new Hole(-9, 0, 2), new Hole(0, 0, 2.5), new Hole(9, 0, 2)), Crossmember.Met.WELDED),
                new Crossmember("gearbox crossmember", new FrameParts.GearboxCrossmember(), -104.9, 8, 5, 1, 6, 12,
                        List.of(new Hole(-26, 0, 5, 2), new Hole(-6, 0, 5, 2), new Hole(6, 0, 5, 2),
                                new Hole(26, 0, 5, 2)), Crossmember.Met.BOLTED));
    }

    @Override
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

    private Station over(final double along, final double bottom, final double top) {
        return new Station(along, ground + bottom, ground + top);
    }
}
