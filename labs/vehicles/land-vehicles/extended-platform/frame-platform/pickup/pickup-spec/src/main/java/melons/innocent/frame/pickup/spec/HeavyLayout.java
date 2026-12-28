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
 * The heavy pickup's ladder frame, said as figures: three quarters of a ton, four doors and a short bed. Its rails'
 * lines, its crossmembers' places and widths, its coil towers and what its springs are held by are read off published
 * drawings of one with a longer bed, to a centimetre or two; what is under the cab is placed from the front axle, for
 * the cab is the same on both, and the rest from the rear one.
 *
 * <p>Chosen: the laps, the holes, and how high the crossmembers are and how far they dip. The big one between the
 * coil towers carries the engine, as such a truck's does, its mounts bolted down to it by the rails; between them it
 * dips a little under the engine's oil pan, no further than leaves a live front axle room to go up and down under it.
 * The one behind the cab arches over the propeller shaft, and the one ahead of it dips under.
 *
 * <p>Its front axle is a live one on coils, held by a radius arm each side and a Panhard rod.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 */
record HeavyLayout(double wheelbase, double ground) implements FrameLayout {

    /** Where the crossmember under the cab and the cab's middle mount are, whatever the wheelbase. */
    private static final double UNDER_CAB = -241.3;
    private static final double CAB_MOUNT = -168;

    @Override
    public Edges across() {
        final double r = -wheelbase;
        return new Edges(List.of(new Station(86.5, 38.2, 50.2), new Station(42, 39, 50), new Station(0, 40.6, 48),
                new Station(-51.6, 42.3, 50.3), new Station(-78.8, 45.4, 53.2), new Station(-142.2, 50.3, 59.8),
                new Station(r + 90.8, 50.3, 59.8), new Station(r + 65.9, 41.9, 48), new Station(r, 41.8, 47.9),
                new Station(r - 105.5, 41.8, 47.9)));
    }

    @Override
    public Edges upright() {
        final double r = -wheelbase;
        return new Edges(List.of(over(86.5, 6, 17), over(59, 6, 17.5), over(33, 19, 39.7), over(0, 22.1, 39.7),
                over(-30, 19, 37), over(-62, 9, 29), over(-84, 7.5, 23.5), over(-125, 0, 23.5),
                over(r + 127, 0, 23.5), over(r + 108.3, 6, 35.8), over(r + 77.6, 17.2, 35.8), over(r + 25, 23.5, 36),
                over(r, 25, 38), over(r - 30, 23.5, 35.8), over(r - 94, 21.8, 35.5), over(r - 105.5, 21.8, 35.5)));
    }

    @Override
    public MiddlePiece middle() {
        final double from = -142.2;
        final double to = -wheelbase + 140;
        final double length = from - to;
        return new MiddlePiece(from, to, 10,
                List.of(new Hole(from - 0.35 * length, 0, 3.6), new Hole(from - 0.52 * length, 2.5, 7, 5),
                        new Hole(from - 0.65 * length, -8, 3, 1.2)),
                List.of(new Hole(from - 0.35 * length, 0, 2), new Hole(from - 0.60 * length, 0, 2)),
                List.of(new Crossmember("front cab crossmember", new FrameParts.CabCrossmember(), UNDER_CAB, 14.6, 8,
                        4, 7.5, 18, List.of(), Crossmember.Met.THROUGH)),
                CAB_MOUNT);
    }

    @Override
    public EndPiece front(final List<Mount> carried) {
        final MiddlePiece middle = middle();
        return new EndPiece(86.5, middle.from() - middle.lapped(), middle.from(), 4,
                List.of(new Hole(72, 0, 3), new Hole(-32, 0.5, 5.6), new Hole(-100, 0, 3.6),
                        new Hole(-128, -8, 3, 1.2)),
                List.of(new Hole(72, 0, 2), new Hole(-100, 0, 2)),
                Stream.concat(Stream.of(new Mount(frontBodyMount().name(), frontBodyMount().along(), true),
                        new Mount("front cab mount", -62.2, true)), carried.stream()).toList());
    }

    @Override
    public EndPiece rear(final List<Mount> carried) {
        final MiddlePiece middle = middle();
        final double r = -wheelbase;
        return new EndPiece(r - 105.5, middle.to() + middle.lapped(), middle.to(), 4,
                List.of(new Hole(r + 97, 0, 3.6), new Hole(r + 30, 0, 5, 3), new Hole(r - 22, 0, 3),
                        new Hole(r - 66, -2.5, 3, 1.2)),
                List.of(new Hole(r + 30, 0, 2), new Hole(r - 66, 0, 2)),
                Stream.concat(Stream.of(new Mount("front bed mount", r + 137.7, true),
                        new Mount("middle bed mount", r + 45.8, true), new Mount("rear bed mount", r - 101.9, true)),
                        carried.stream()).toList());
    }

    @Override
    public BodyMount frontBodyMount() {
        return new BodyMount("front body mount", 54.4, 58.2, ground + 24, 10, 7, 1.6);
    }

    /**
     * The tower round the coil alone, and the damper's own bracket close behind it; the radius arms' rear eyes just
     * inside the rails, and the steering gear's bolts: all read off the drawing, to a few centimetres. That the gear
     * is inside the rail, and where the brackets of the Panhard rod and of the anti-roll bar's links are, is chosen.
     */
    @Override
    public FrontMounts suspension() {
        return new FrontMounts(new SpringTower(2, 56, ground + 57, 24, 6, 44, 63, 12, 7, 5.2), List.of(), List.of(),
                Optional.of(new LiveMounts(new BoltHanger("front radius arm hanger",
                        new FrameParts.TrailingArmBracket(), -93, 41.4, ground + 1, 6.8, 10.5, 3.2, 9, false, 9, 1.9,
                        BoltHanger.On.INSIDE),
                        new ArmBracket("front damper bracket", new FrameParts.DamperBracket(), -15, 54, ground + 49, 7,
                                46, 3, 8, 1.7),
                        new RodBracket("front Panhard bracket", 19.5, 45.5, ground + 13, 4.4, 2.9, 7, 1.7), 30,
                        new BoltHanger("front anti-roll bar link bracket", new FrameParts.AntiRollBarBracket(), -46,
                                52.8, ground + 16, 3, 2.8, 2.1, 5, false, 5, 1.4, BoltHanger.On.OUTSIDE))));
    }

    /**
     * Its springs' front eyes are under the rails, which are still wide there; their shackles hang from outside them.
     * The dampers are inside the rails and lean ahead, clear of the spare wheel's crossmember behind.
     */
    @Override
    public RearMounts rearMounts(final RearKind kind) {
        if (kind != RearKind.LEAF) {
            throw new IllegalArgumentException("the heavy pickup's frame is made for leaf springs, not " + kind);
        }
        final double r = -wheelbase;
        return new LeafMounts(r, new BoltHanger("front spring hanger", new FrameParts.SpringHanger(), r + 80.8, 56.6,
                        ground + 10.2, 7.8, 3.3, 3, 8.4, true, 6, 1.9, BoltHanger.On.UNDER),
                new BoltHanger("rear spring hanger", new FrameParts.SpringHanger(), r - 82.6, 56.6, ground + 22, 9.8,
                        3.7, 2.9, 8.4, true, 6, 1.9, BoltHanger.On.OUTSIDE),
                new BoltHanger("rear damper bracket", new FrameParts.DamperBracket(), r + 48, 37, ground + 34, 5.4,
                        3.3, 2.6, 7, true, 10, 1.7, BoltHanger.On.INSIDE));
    }

    /** The front one of its mounts' bolts behind the axle's line, so the gearbox rests over its crossmember. */
    @Override
    public Fittings fittings() {
        return new Fittings(new EngineFoot("front crossmember", -7.5, 28), List.of(), Optional.empty(),
                new HeavySlung(wheelbase, ground).all());
    }

    @Override
    public List<Crossmember> frontCrossmembers() {
        return List.of(new Crossmember("front crossmember", new FrameParts.FrontCrossmember(), 0.6, 26.8, 9, 2, 5, 12,
                        17, List.of(new Hole(-18, 0, 4), new Hole(0, 0, 6), new Hole(18, 0, 4)),
                        Crossmember.Met.WELDED),
                new Crossmember("gearbox crossmember", new FrameParts.GearboxCrossmember(), -120.4, 14.6, 6, 1.2, 5,
                        14, List.of(new Hole(-26, 0, 5, 2), new Hole(-6, 0, 5, 2), new Hole(6, 0, 5, 2),
                        new Hole(26, 0, 5, 2)), Crossmember.Met.BOLTED));
    }

    @Override
    public List<Crossmember> rearCrossmembers() {
        final double r = -wheelbase;
        final List<Hole> few = List.of(new Hole(-22, 0, 2), new Hole(22, 0, 2));
        final List<Hole> four = List.of(new Hole(-28, 0, 3), new Hole(-10, 0, 3), new Hole(10, 0, 3),
                new Hole(28, 0, 3));
        return List.of(new Crossmember("rear cab crossmember", new FrameParts.CabCrossmember(), r + 113.3, 14.1, 8,
                        1.6, -10, 14, four, Crossmember.Met.WELDED),
                new Crossmember("axle crossmember", new FrameParts.AxleCrossmember(), r + 74.3, 13.5, 8, 1.6, 0, 0,
                        four, Crossmember.Met.WELDED),
                new Crossmember("front spare wheel crossmember", new FrameParts.SpareWheelCrossmember(), r - 48.4,
                        6.2, 6, 1, 0, 0, few, Crossmember.Met.WELDED),
                new Crossmember("rear spare wheel crossmember", new FrameParts.SpareWheelCrossmember(), r - 93.1, 6.2,
                        6, 1, 0, 0, few, Crossmember.Met.WELDED));
    }

    private Station over(final double along, final double bottom, final double top) {
        return new Station(along, ground + bottom, ground + top);
    }
}
