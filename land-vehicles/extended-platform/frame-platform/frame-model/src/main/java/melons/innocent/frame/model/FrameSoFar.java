package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.EngineShelf;
import melons.innocent.frame.spec.IndependentMounts;
import melons.innocent.frame.spec.LeafMounts;
import melons.innocent.frame.spec.LiveMounts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.core.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * A pickup's frame as far as it is made: its rails, both sides, the crossmembers between them, what the front and the
 * rear suspension are carried by, the front body mounts, and what the engine stands on and the differential, the tank
 * and the exhaust hang from, where it has them, put together from the front crossmember under the cab by how each is
 * joined to the next.
 *
 * @param frame the frame's figures
 */
public record FrameSoFar(PickupFrame frame) {

    /** The light pickup's. */
    public FrameSoFar() {
        this(new PickupFrame());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Part middle = new MiddleRail(frame).part();
        final Part front = new FrontRail(frame).part();
        final Part rear = new RearRail(frame).part();
        final Part root = new Crossbar(frame, root()).part();
        final List<Connection> joined = new ArrayList<>();
        joined.add(new Connection(root.name() + " in the rail", root, Crossbar.RAIL, middle, root.name(),
                Joining.WELDED));
        joined.add(new Connection("front lap", middle, "front lap", front, EndRail.LAP, Joining.WELDED));
        joined.add(new Connection("rear lap", middle, "rear lap", rear, EndRail.LAP, Joining.WELDED));
        frame.frontCrossmembers().forEach(c -> joined.add(across(front, c)));
        if (!frame.differentialEyes().isEmpty()) {
            joined.add(differential(joined));
        }
        frame.middle().crossmembers().stream().skip(1).forEach(c -> joined.add(across(middle, c)));
        frame.rearCrossmembers().forEach(c -> joined.add(across(rear, c)));
        joined.add(on(front, new CoilTower(frame).part()));
        frame.suspension().brackets().forEach(b -> joined.add(on(front, new Clevis(frame, b).part())));
        frame.suspension().live().ifPresent(l -> joined.addAll(live(front, l)));
        if (frame.engineRest() instanceof final EngineShelf shelf) {
            joined.add(on(front, new EnginePerch(frame, shelf).part()));
        }
        joined.add(on(front, new CabArm(frame, frame.frontBodyMount()).part()));
        rearMounts().forEach(m -> joined.add(on(rear, m)));
        joined.addAll(new Slung(frame).on(joined));
        return new Platform("The pickup's frame, so far", root, joined);
    }

    /** What a live front axle is held by, on the {@code front} rails. */
    private List<Connection> live(final Part front, final LiveMounts mounts) {
        final Part rod = new RodHanger(frame, mounts.rod()).part();
        return List.of(on(front, new Hanger(frame, mounts.arm()).part()),
                on(front, new Clevis(frame, mounts.damper()).part()),
                on(front, new Hanger(frame, mounts.link()).part()),
                new Connection(rod.name() + " on the rail", front, rod.name(), rod, RodHanger.RAIL, Joining.WELDED));
    }

    /** How what a front differential hangs from is joined to its crossmember, one of those {@code joined} already. */
    private Connection differential(final List<Connection> joined) {
        final DifferentialBrackets brackets = new DifferentialBrackets(frame);
        return new Connection(DifferentialBrackets.NAME + " on the crossmember", joined.stream()
                .map(Connection::carried).filter(p -> p.name().equals(brackets.member().name())).findFirst()
                .orElseThrow(),
                Crossbar.FRONT, brackets.part(), DifferentialBrackets.MEMBER, Joining.WELDED);
    }

    /** What its rear suspension is carried by, one side's. */
    private List<Part> rearMounts() {
        return switch (frame.rearSuspension()) {
            case final IndependentMounts mounts -> {
                final List<Part> made = new ArrayList<>(mounts.subframe().stream().map(m -> new Boss(frame, m).part())
                        .toList());
                made.add(new Shelf(frame, mounts.shelf()).part());
                made.add(new Clevis(frame, mounts.damper()).part());
                yield made;
            }
            case final LeafMounts mounts -> List.of(new Hanger(frame, mounts.front()).part(),
                    new Hanger(frame, mounts.back()).part(), new Hanger(frame, mounts.damper()).part());
        };
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return stood(platform());
    }

    /**
     * {@code built} with this frame's parts in place of those of the same names in it, all else where it was: for a
     * frame whose steel alone is thicker or thinner, as big outside as it was.
     */
    public Assembled in(final Assembled built) {
        final Map<PartAt, Vec3> own = assembled().placed();
        final Set<String> named = own.keySet().stream().map(PartAt::said).collect(Collectors.toSet());
        final Map<PartAt, Vec3> placed = new HashMap<>(own);
        built.placed().forEach((part, where) -> {
            if (!named.contains(part.said())) {
                placed.put(part, where);
            }
        });
        return new Assembled(placed, built.gaps(), built.unreached());
    }

    /** {@code platform}, this frame the root of it, put together so. */
    public Assembled stood(final Platform platform) {
        final Assembled made = new Assembly(platform).assembled();
        final Vec3 at = new Crossbar(frame, root()).at();
        final Map<PartAt, Vec3> placed = new HashMap<>();
        made.placed().forEach((part, where) -> placed.put(part, where.plus(at)));
        return new Assembled(placed, made.gaps(), made.unreached());
    }

    private Crossmember root() {
        return frame.middle().crossmembers().getFirst();
    }

    /** How {@code bracket} is joined to {@code rail}, at the rail's point of its name. */
    private Connection on(final Part rail, final Part bracket) {
        return new Connection(bracket.name() + " on the rail", rail, bracket.name(), bracket, Clevis.RAIL,
                Joining.WELDED);
    }

    /** How {@code crossmember} is joined to {@code rail}, at the rail's point of its name. */
    private Connection across(final Part rail, final Crossmember crossmember) {
        return new Connection(crossmember.name() + " on the rail", rail, crossmember.name(),
                new Crossbar(frame, crossmember).part(), Crossbar.RAIL,
                crossmember.met() == Crossmember.Met.BOLTED ? Joining.BOLTED : Joining.WELDED);
    }
}
