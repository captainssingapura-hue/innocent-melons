package melons.innocent.powertrain.petrol;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck's petrol V8, its camshaft in its block: put together with nothing out of place; as big, as tightly pressed
 * and as wide over its covers as is published for it, firing in the order it is said to; each valve lifted as far as
 * its figures say by a lobe its roller stays on, through a rocker as long one way to the other as it should be; and no
 * valve meeting its piston.
 */
class PushrodV8Test {
    private final EngineFigures v8 = new TruckEngines().v8();
    private final PushrodFigures pushrod = v8.pushrod().orElseThrow();
    private final PushrodHead head = new PushrodHead(v8, pushrod);
    private final PushrodGear gear = new PushrodGear(head);

    @Test
    void putTogetherOpenAndCoveredEachPartMadeWhereItGoes() {
        for (final boolean covered : List.of(false, true)) {
            final Assembled built = new Assembly(new EngineInternals(v8).platform(covered)).assembled();
            assertEquals(List.of(), built.problems(1e-6));
            built.placed().keySet().forEach(p -> assertEquals(0, built.at(p).length(), 1e-9, p.part().name()));
            final List<Part> parts = built.placed().keySet().stream().map(p -> p.part()).toList();
            assertTrue(parts.stream().allMatch(p -> p.kind().isPresent()), "each of a kind");
            assertEquals(1, count(parts, new EngineParts.BlockCamshaft()));
            assertEquals(1, count(parts, new EngineParts.CamPhaser()));
            assertEquals(1, count(parts, new EngineParts.TimingChain()));
            assertEquals(2, count(parts, new EngineParts.WedgeHead()));
            for (final var kind : List.of(new EngineParts.Valve(), new EngineParts.ValveSpring(),
                    new EngineParts.RollerLifter(), new EngineParts.Pushrod(), new EngineParts.RockerArm())) {
                assertEquals(16, count(parts, kind), kind.title());
            }
            assertEquals(covered ? 1 : 0, count(parts, new EngineParts.InletManifold()));
            assertEquals(covered ? 2 : 0, count(parts, new EngineParts.HeadCover()));
        }
    }

    @Test
    void asBigAsPublished() {
        assertEquals(7_293, v8.displacement(), 5, "7.3 litres");
        assertEquals(24.511, v8.deck(), 1e-3, "its deck 9.65 in over its crank");
        final double chamber = volume(new Chamber(head).filled());
        assertEquals(62.4, chamber, 1, "its chambers");
        final double swept = v8.displacement() / v8.cylinders();
        assertEquals(10.5, 1 + swept / (chamber + pushrod.dish(swept)), 0.15, "its compression");
        final double wide = new RockerCover(head, 1).part().form().points().stream().mapToDouble(Vec3::x).max()
                .orElseThrow() - new RockerCover(head, 0).part().form().points().stream().mapToDouble(Vec3::x).min()
                .orElseThrow();
        assertEquals(23.5 * 2.54, wide, 0.6, "over its rocker covers");
    }

    @Test
    void firesInItsOwnOrderEvenly() {
        final Firing firing = new Firing(v8);
        assertEquals("1-5-4-8-6-3-7-2", firing.written());
        assertTrue(firing.even());
    }

    @Test
    void eachValveLiftedAsFarAsItsFiguresSayThroughItsRocker() {
        for (final PushrodValve valve : gear.valves().subList(0, 2)) {
            final double most = pushrod.most(valve.inlet());
            final double raised = valve.line().raised(most);
            assertEquals(pushrod.valves().rocker(), most / raised, 0.05, valve.called("rocker") + "'s ratio");
            for (double lift = 0; lift <= most; lift += most / 8) {
                final Spot foot = valve.line().foot(lift);
                final Spot top = valve.line().top(lift);
                assertEquals(valve.line().length(), Math.hypot(top.u() - foot.u(), top.v() - foot.v()), 1e-9);
                final Spot shut = valve.line().nose(0);
                final Spot nose = valve.line().nose(lift);
                final double down = (shut.u() - nose.u()) * head.axis().x() + (shut.v() - nose.v()) * head.axis().y();
                assertEquals(lift, down, 1e-9, "the rocker's nose down as far as the valve");
                final double aside = (shut.u() - nose.u()) * head.axis().y() - (shut.v() - nose.v()) * head.axis().x();
                assertTrue(Math.abs(aside) < 0.12, "and hardly aside: " + aside);
            }
            assertEquals(19, valve.line().length(), 1.5, "a pushrod about as long as they are");
        }
    }

    @Test
    void eachRollerOnItsLobeAllTheWayRoundAndEveryLobeInsideTheJournals() {
        final BlockCamshaft camshaft = new BlockCamshaft(head);
        for (final PushrodValve valve : gear.valves()) {
            final List<Spot> lobe = camshaft.lobe(valve);
            assertTrue(lobe.stream().allMatch(s -> Math.hypot(s.u(), s.v()) < pushrod.journals().camshaft() - 0.02));
            for (double turned = 0; turned < 720; turned += 15) {
                final double body = Math.toRadians(v8.lean(valve.bank()) - turned / 2);
                final double r = camshaft.follows(valve, turned);
                final Spot roller = new Spot(r * Math.sin(body), r * Math.cos(body));
                double near = Double.MAX_VALUE;
                for (int i = 0; i < lobe.size(); i++) {
                    near = Math.min(near, from(roller, lobe.get(i), lobe.get((i + 1) % lobe.size())));
                }
                assertEquals(RockerLine.ROLLER, near, 0.01, valve.called("lifter") + " at " + turned);
            }
        }
    }

    @Test
    void everyValveShutAsItsCylinderFiresAndNoneMeetingItsPiston() {
        final Firing firing = new Firing(v8);
        for (final PushrodValve valve : gear.valves()) {
            final double fires = firing.fires(valve.bank(), valve.k());
            for (double since = -90; since <= 100; since += 5) {
                assertEquals(0, gear.lift(valve, fires + since), 1e-12, valve.called("valve") + " " + since);
            }
            final double rim = head.seat(valve.bank(), valve.inlet()).y() - pushrod.valve(valve.inlet()) / 2
                    * head.axis().x();
            final Cylinder cylinder = new Cylinder(v8, valve.bank(), valve.k());
            for (double turned = 0; turned < 720; turned += 2) {
                final double foot = rim - gear.lift(valve, turned) * head.axis().y();
                final double crown = cylinder.smallEnd(turned).dot(cylinder.up()) + v8.crown() - v8.deck()
                        - cylinder.dish();
                assertTrue(foot - crown > 0.1, valve.called("valve") + " at " + turned + ": " + (foot - crown));
            }
        }
    }

    /** How far {@code p} is from the line from {@code a} to {@code b}. */
    private double from(final Spot p, final Spot a, final Spot b) {
        final double du = b.u() - a.u();
        final double dv = b.v() - a.v();
        final double t = Math.clamp(((p.u() - a.u()) * du + (p.v() - a.v()) * dv) / (du * du + dv * dv), 0, 1);
        return Math.hypot(p.u() - a.u() - t * du, p.v() - a.v() - t * dv);
    }

    /** How much {@code mesh}, closed, holds. */
    private double volume(final Mesh mesh) {
        double all = 0;
        for (int t = 0; t < mesh.triangles(); t++) {
            all += mesh.corner(t, 0).dot(mesh.corner(t, 1).cross(mesh.corner(t, 2))) / 6;
        }
        return Math.abs(all);
    }

    private long count(final List<Part> parts, final Node kind) {
        return parts.stream().filter(p -> p.is(kind)).count();
    }
}
