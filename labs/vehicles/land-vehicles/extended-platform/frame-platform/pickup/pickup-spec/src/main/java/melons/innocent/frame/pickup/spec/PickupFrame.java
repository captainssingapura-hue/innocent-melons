package melons.innocent.frame.pickup.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.Edges;
import melons.innocent.frame.spec.LadderFrame;
import melons.innocent.frame.spec.Mount;
import melons.innocent.frame.spec.Thicknesses;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * A pickup's ladder frame, said as figures: how long and how high it is, how its rails are pressed and how thick each
 * kind of part is, which rear axle it is made for; and its size, whose own figures ({@link FrameLayout}) say where the
 * rest is.
 *
 * <p>What is not published is chosen here: how thick each kind of part is, the bends and the laps, and how high it
 * stands.
 *
 * @param wheelbase how far behind the front axle the rear one is, in centimetres
 * @param ground    how high the bottom of the rails' straight middle stands over the ground
 * @param pressed   how the rails are pressed and closed
 * @param thick     how thick each kind of part's steel is
 * @param kind      which rear axle it is made for
 * @param size      which size it is of
 */
public record PickupFrame(double wheelbase, double ground, Pressed pressed, Thicknesses thick, RearKind kind,
                          FrameSize size) implements LadderFrame {

    /** One of {@code size}, as that has it. */
    public PickupFrame(final FrameSize size) {
        this(size, size.kind());
    }

    /** One of {@code size}, for {@code kind}. */
    public PickupFrame(final FrameSize size, final RearKind kind) {
        this(size.wheelbase(), size.ground(), new Pressed(0.5, 1.8), new Thicknesses(size.sheet()), kind, size);
    }

    /** As the light pickup has it: on tyres 87 cm high, every part as thick until it is given its own. */
    public PickupFrame(final RearKind kind) {
        this(FrameSize.LIGHT, kind);
    }

    /** A light one. */
    public PickupFrame(final double wheelbase, final double ground, final Pressed pressed, final Thicknesses thick,
                       final RearKind kind) {
        this(wheelbase, ground, pressed, thick, kind, FrameSize.LIGHT);
    }

    /** A light one for an independent rear axle. */
    public PickupFrame(final double wheelbase, final double ground, final Pressed pressed, final Thicknesses thick) {
        this(wheelbase, ground, pressed, thick, RearKind.INDEPENDENT);
    }

    /** The light pickup's, for an independent rear axle. */
    public PickupFrame() {
        this(RearKind.INDEPENDENT);
    }

    /** The same, {@code part} {@code centimetres} thick: as wide and as deep outside, so only its walls change. */
    @Override
    public PickupFrame thickened(final Leaf<?> part, final double centimetres) {
        return new PickupFrame(wheelbase, ground, pressed, thick.with(part, centimetres), kind, size);
    }

    /** The same, made for {@code other} kind of rear axle. */
    public PickupFrame on(final RearKind other) {
        return new PickupFrame(wheelbase, ground, pressed, thick, other, size);
    }

    /** The rail's inner and outer sides, out from the frame's middle. */
    public Edges across() {
        return layout().across();
    }

    /** The rail's bottom and top, over the ground. */
    public Edges upright() {
        return layout().upright();
    }

    /** The rail's middle piece: all of the rail that is straight and level, whatever the wheelbase. */
    public MiddlePiece middle() {
        return layout().middle();
    }

    /** The rail's front piece: what it carries and is joined by where the drawings have it, its holes chosen. */
    public EndPiece front() {
        return layout().front(mounted(Stream.concat(shelf(), suspension().mounts().stream()),
                frontCrossmembers()));
    }

    /** The rail's rear piece: likewise. */
    public EndPiece rear() {
        return layout().rear(mounted(rearSuspension().mounts().stream(), rearCrossmembers()));
    }

    /** What carries the radiator's support, and later the front of the body. */
    public BodyMount frontBodyMount() {
        return layout().frontBodyMount();
    }

    /** What its engine and what goes with it are held by. */
    public Fittings fittings() {
        return layout().fittings();
    }

    /** What the engine's mounts stand on. */
    public EngineRest engineRest() {
        return fittings().engine();
    }

    /** What a front differential is hung by; nothing where it is in a live axle. */
    public List<MountEye> differentialEyes() {
        return fittings().differential();
    }

    /** What the front anti-roll bar turns in, where that is the frame. */
    public Optional<BarBracket> antiRollBar() {
        return fittings().bar();
    }

    /** What its tank and its exhaust hang from. */
    public Underslung underslung() {
        return fittings().under();
    }

    /** What the front suspension is carried by. */
    public FrontMounts suspension() {
        return layout().suspension();
    }

    /** What the rear suspension is carried by, of the kind it is made for. */
    public RearMounts rearSuspension() {
        return layout().rearMounts(kind);
    }

    /** The crossmembers between the front rails, from the front. */
    public List<Crossmember> frontCrossmembers() {
        return layout().frontCrossmembers();
    }

    /** The crossmembers between the rear rails, from the front. */
    public List<Crossmember> rearCrossmembers() {
        return layout().rearCrossmembers();
    }

    /** All of them, from the front. */
    public List<Crossmember> crossmembers() {
        return Stream.of(frontCrossmembers(), middle().crossmembers(), rearCrossmembers()).flatMap(List::stream)
                .toList();
    }

    /** Where the engine's mounts' bracket meets a rail, if they stand on one. */
    private Stream<Mount> shelf() {
        return engineRest() instanceof EngineShelf ? Stream.of(new Mount(EngineShelf.NAME, engineRest().along(), false))
                : Stream.empty();
    }

    private FrameLayout layout() {
        return size.layout(wheelbase, ground);
    }

    /** {@code mounts}, and where {@code crossmembers} meet a rail's inner side. */
    private List<Mount> mounted(final Stream<Mount> mounts, final List<Crossmember> crossmembers) {
        return Stream.concat(mounts, crossmembers.stream().map(c -> new Mount(c.name(), c.along(), false))).toList();
    }
}
