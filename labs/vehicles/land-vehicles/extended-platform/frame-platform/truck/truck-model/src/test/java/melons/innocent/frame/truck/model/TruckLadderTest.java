package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.frame.truck.spec.BumperBar;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
import melons.innocent.frame.truck.spec.TandemMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.checks.Closed;
import melons.innocent.parts.checks.Overlap;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A truck's frame as it is made: every form of it closed; all put together and meeting; no steel of one part where
 * another's is, however thick, at any wheelbase; its rails as heavy a metre as is published; and the same on its left
 * as on its right.
 */
@Tag("slow")
class TruckLadderTest {

    private static final double STEEL = 7.85e-3;
    private final TruckFrame frame = new TruckFrame();

    @ParameterizedTest
    @ValueSource(doubles = {0.3, 0.8, 1.2})
    void everyFormOfItClosed(final double thick) {
        everyFormOfItClosed(all(frame, thick));
    }

    private void everyFormOfItClosed(final TruckFrame made) {
        final List<Mesh> forms = new ArrayList<>(List.of(new TruckRail(made).channel().mesh()));
        forms.addAll(new FrontHorn(made).meshes());
        forms.addAll(new FrontBar(made).meshes());
        forms.addAll(new SlungBar(made).meshes());
        made.dipped().forEach(bar -> forms.addAll(new DippedBar(made, bar).meshes()));
        made.mounts().forEach(by -> forms.addAll(new MountStand(made, by).meshes()));
        forms.addAll(new ClosingBar(made).meshes());
        forms.addAll(new ShelfHanger(made, made.steer().front()).meshes());
        forms.addAll(new ShelfHanger(made, made.steer().back()).meshes());
        forms.addAll(new RailStud(made, made.steer().damper()).meshes());
        for (final TandemMounts by : made.rear()) {
            forms.addAll(new ShelfHanger(made, by.hanger()).meshes());
            forms.addAll(new ShelfPlate(made, by.shelf()).meshes());
            forms.addAll(new RailStud(made, by.damper()).meshes());
            forms.addAll(new RodEars(made, by.rod()).meshes());
        }
        made.exhaust().arms().forEach(by -> forms.addAll(new ExhaustArm(made, by).meshes()));
        made.exhaust().pipes().forEach(by -> forms.addAll(new RingHanger(made, by).meshes()));
        made.hung().cradles().forEach(by -> forms.addAll(new TankCradle(made, by).meshes()));
        made.hung().rings().forEach(by -> forms.addAll(new RingHanger(made, by).meshes()));
        made.hung().trays().forEach(by -> forms.addAll(new HungTray(made, by).meshes()));
        made.coupling().ifPresent(by -> {
            forms.addAll(new CouplingAngle(made, by).meshes());
            forms.addAll(new CouplingPlate(made, by).meshes());
        });
        forms.addAll(new CabHolder(made).frontMeshes());
        forms.addAll(new CabHolder(made).rearMeshes());
        made.body().ifPresent(by -> {
            by.brackets().forEach(b -> forms.addAll(new BodyHolder(made).meshes(b)));
            by.plates().forEach(p -> forms.addAll(new BodyHolder(made).meshes(p)));
        });
        for (final GussetedCrossmember c : made.crossmembers()) {
            forms.addAll(new BeamBar(made, c).meshes());
            forms.addAll(new Gusset(made, c, true).meshes());
            forms.addAll(new Gusset(made, c, false).meshes());
        }
        forms.forEach(m -> new Closed(m).checked());
        forms.forEach(m -> assertTrue(new Weighing().volume(m) > 0, "facing out"));
    }

    @Test
    void putTogetherEveryPartReachedAndMeetingWhereItIsJoined() {
        final Assembled made = new TruckLadder(frame).assembled();
        assertEquals(List.of(), new TruckLadder(frame).platform().problems());
        assertEquals(List.of(), made.problems(1e-9));
        assertEquals(68, made.placed().size(), "two rails, two horns, nine across, twelve plates, 43 brackets");
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
        made.placed().forEach((part, at) -> part.shape().form().points().forEach(p -> assertTrue(
                p.z() + at.z() < frame.bumper().front() + 1e-6 && p.z() + at.z() > frame.back() - 1e-6,
                part.said() + " within its ends")));
    }

    @ParameterizedTest
    @CsvSource({"0.3,587.5,129.5", "0.8,587.5,129.5", "1.2,587.5,129.5", "0.8,442.5,129.5", "0.8,370,0"})
    void noSteelOfOneWhereAnothersIs(final double thick, final double wheelbase, final double spread) {
        final Map<PartAt, Vec3> placed = new TruckLadder(all(new TruckFrame(wheelbase, spread), thick)).assembled()
                .placed();
        assertEquals(List.of(), inEachOther(placed));
    }

    private List<String> inEachOther(final Map<PartAt, Vec3> placed) {
        final List<PartAt> parts = new ArrayList<>(placed.keySet());
        parts.removeIf(p -> p.side() == Side.LEFT);
        return IntStream.range(0, parts.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, parts.size()).mapToObj(j -> {
                    final PartAt a = parts.get(i);
                    final PartAt b = parts.get(j);
                    final int both = new Overlap(a, placed.get(a), b, placed.get(b)).places();
                    return both == 0 ? null : a.said() + " in " + b.said() + ": " + both;
                }).filter(Objects::nonNull)).toList();
    }

    /** The brackets of a longer cab's springs, inside its rails. */
    @Test
    void oneForASleeperReachedMeetingAndNoneInAnother() {
        for (final double thick : new double[] {0.3, 0.8, 1.2}) {
            final TruckFrame sleeper = all(new TruckFrame().carrying(CabKind.SLEEPER), thick);
            everyFormOfItClosed(sleeper);
            final Assembled made = new TruckLadder(sleeper).assembled();
            assertEquals(List.of(), made.problems(1e-9));
            assertEquals(List.of(), inEachOther(made.placed()));
        }
    }

    @Test
    void aRigidTrucksReachedMeetingAndNoneInAnother() {
        for (final double thick : new double[] {0.3, 0.8, 1.2}) {
            final TruckFrame rigid = all(new TruckFrame(TruckKind.RIGID), thick);
            everyFormOfItClosed(rigid);
            assertEquals(List.of(), new TruckLadder(rigid).platform().problems());
            final Assembled made = new TruckLadder(rigid).assembled();
            assertEquals(List.of(), made.problems(1e-9));
            assertEquals(List.of(), inEachOther(made.placed()));
        }
    }

    /** 36.2 kg a metre at 11 mm, less what its holes leave out. */
    @Test
    void itsRailsAsHeavyAsIsPublished() {
        final double metres = (frame.front() - frame.back()) / 100;
        final double kilograms = new Weighing().volume(new TruckRail(frame).channel().mesh()) * STEEL;
        assertEquals(36.2, kilograms / metres, 0.5);
    }

    @Test
    void theSameOnItsLeftAsOnItsRight() {
        for (final PartAt part : new TruckLadder(frame).assembled().placed().keySet()) {
            if (part.side() == Side.MIDDLE && !part.part().name().endsWith("rod bracket")
                    && !part.part().is(new FrameParts.ExhaustBracket())
                    && !part.part().is(new FrameParts.AirTankBracket())
                    && !part.part().is(new FrameParts.ExhaustFluidTankBracket())) {
                final double left = part.shape().form().points().stream().mapToDouble(Vec3::x).min().orElseThrow();
                final double right = part.shape().form().points().stream().mapToDouble(Vec3::x).max().orElseThrow();
                assertEquals(0, left + right, 1e-9, part.said());
            }
        }
    }

    @Test
    void madeThickerWithinWhatIsBuiltAllElseWhereItWas() {
        final Assembled built = new TruckLadder(frame).assembled();
        final Assembled thicker = new TruckLadder(frame.thickened(new FrameParts.BumperCrossmember(), 1)).in(built);
        assertEquals(built.placed().size(), thicker.placed().size());
        assertTrue(volume(thicker) > volume(built) * 1.15);
    }

    private double volume(final Assembled made) {
        return new Weighing().volume(made.placed().keySet().stream().map(PartAt::part)
                .filter(p -> p.name().equals(BumperBar.NAME)).map(Part::form).findFirst().orElseThrow());
    }

    /** {@code of}, every part of it {@code thick}. */
    private TruckFrame all(final TruckFrame of, final double thick) {
        return new TruckFrame(of.wheelbase(), of.spread(), of.tail(), of.ground(), of.rail(), new Thicknesses(thick),
                of.carries());
    }
}
