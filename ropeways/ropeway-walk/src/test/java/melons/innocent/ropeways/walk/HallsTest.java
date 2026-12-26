package melons.innocent.ropeways.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.machine.Lifts;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.scene.RopewayInScene;
import melons.innocent.ropeways.station.HallMade;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ropeway's halls, proved by geometry: nothing that goes round on the rope touches anything of either hall. */
@Tag("slow")
class HallsTest {

    private RopewayInScene on(final Lift lift) {
        // level ground at each station, as the land is once its pits are cut, and a slope between
        return new RopewayInScene("the lift", new Ropeway(lift, new Spot(0, 0, 0), new Spot(0, 9_000, 40_000),
                (across, along) -> Math.max(0, Math.min(9_000, (along - 3_500) * 0.2486))));
    }

    @Test
    void noCarrierTouchesEitherHallAllTheWayRound() {
        for (final Lift lift : List.of(new Lifts().gondola(), new Lifts().detachableChair(), new Lifts()
                .fixedChair())) {
            final RopewayInScene in = on(lift);
            final Halls halls = new Halls(in);
            for (final boolean lower : new boolean[] {true, false}) {
                final List<Panel> panels = new HallMade(halls.hall(lower)).faces().panels();
                final List<Umbrella> solids = new HallMade(halls.hall(lower)).solid().solids();
                assertEquals(panels.size() + 32, solids.size(), "its boxes, and sixteen wedges each side");
                assertTrue(panels.size() > 20, "a hall of many pieces: " + panels.size());
                for (final Panel panel : panels) {
                    final Spot size = panel.box().most().minus(panel.box().least());
                    assertTrue(size.across() > 0.5 && size.up() > 0.5 && size.along() > 0.5, "every piece has some"
                            + " size each way: " + panel.box());
                }
                final Frame station = halls.frame(lower);
                final double round = in.ropeway().timetable().round();
                int passed = 0;
                for (double seconds = 0; seconds < round; seconds += round / 4_000) {
                    final Frame carrier = in.frames(seconds)[0];
                    if (carrier.at().minus(station.at()).length() > lift.station() + 1_500) {
                        continue;
                    }
                    passed++;
                    for (final Vec3[] box : lift.carrier().solids()) {
                        for (int corner = 0; corner < 27; corner++) {
                            final Spot own = new Spot(mixed(box, 0, corner % 3), mixed(box, 1, corner / 3 % 3), mixed(
                                    box, 2, corner / 9));
                            final Spot there = station.inward(carrier.outward(own));
                            for (final Umbrella solid : solids) {
                                // a wedge by its own shape, a centimetre in and more; a box by its bounds
                                final boolean inside = solid.form().map(form -> within(solid.bounds(), there) && form
                                        .off(there).far() < -1).orElseGet(() -> within(solid.bounds(), there));
                                assertTrue(!inside, lift.kind().getClass().getSimpleName() + (lower ? " lower" : " upper")
                                        + ": a carrier in " + solid.bounds() + " at " + there);
                            }
                        }
                    }
                }
                assertTrue(passed > 100, "the carrier went through the hall: " + passed);
            }
        }
    }

    @Test
    void aHallStandsOnAPlinthAsDeepAsTheLandFallsAwayUnderIt() {
        final RopewayInScene in = on(new Lifts().gondola());
        assertEquals(0, new Halls(in).hall(true).under(), 1e-6);
        final double under = new Halls(in).hall(false).under();
        assertTrue(under > 50 && under < 1_200, "the upper hall's front stands over the slope: " + under);
        assertTrue(new Halls(in).hall(true).drives() && !new Halls(in).hall(false).drives());
    }

    @Test
    void aHallsFloorIsTheGroundsLevelItsBayIsDugUnderItAndItBearsOnItsPosts() {
        final Halls halls = new Halls(on(new Lifts().gondola()));
        final HallMade made = new HallMade(halls.hall(true));
        final var room = made.hollow().room();
        assertEquals(0, room.most().up(), 1e-9);
        assertTrue(room.least().up() <= -100, "a metre deep and more: " + room);
        // the wheel's hub is over the bay, and a carrier's floor passes level with the platform
        final Frame frame = halls.frame(true);
        final Spot hub = frame.inward(halls.in().station(true).at());
        assertTrue(hub.along() > room.least().along() && hub.along() < room.most().along() && Math.abs(hub.across())
                < 1e-6 && Math.abs(hub.up()) < 1e-6, "the hub over the bay: " + hub);
        assertEquals(0, halls.in().ropeway().lift().rope() + halls.in().ropeway().lift().carrier().floor().y(), 1e-9);
        assertTrue(made.bears().feet().size() >= 6);
        assertEquals(made.skeleton().wide(), halls.hall(true).half(), 1e-9);
        // sited at its wheel's ground, facing as its line leaves, on piers
        final var asked = halls.asked(true);
        assertEquals(0, asked.level().orElseThrow(), 1e-9);
        assertEquals(1, asked.facing().along(), 1e-9);
        assertTrue(asked.filled().isPresent());
    }

    @Test
    void theBaysRoundEndIsACurveASpotJustInsideItIsInTheBayAndOneJustOutsideIsInThePlatform() {
        final Halls halls = new Halls(on(new Lifts().gondola()));
        final HallMade made = new HallMade(halls.hall(true));
        final List<Umbrella> solids = made.solid().solids();
        final double bay = halls.hall(true).bay();
        final double hub = halls.hall(true).hub() - halls.hall(true).turn();
        for (int degrees = 5; degrees < 180; degrees += 7) {
            final double turned = Math.toRadians(degrees);
            for (final double out : new double[] {-6, 6}) {
                final Spot spot = new Spot((bay + out) * Math.cos(turned), -20, hub - (bay + out) * Math.sin(turned));
                final boolean solid = solids.stream().anyMatch(one -> one.form().map(form -> form.off(spot).far()
                        < 0).orElseGet(() -> within(one.bounds(), spot)));
                assertEquals(out > 0, solid, degrees + " degrees round, " + out + " cm from the curve");
            }
        }
        // and it is seen as one curve: its wall faces the hub all the way round
        assertEquals(64, made.faces().sheets().getFirst().patches().size());
    }

    private double mixed(final Vec3[] box, final int axis, final int share) {
        final double low = axis == 0 ? box[0].x() : axis == 1 ? box[0].y() : box[0].z();
        final double high = axis == 0 ? box[1].x() : axis == 1 ? box[1].y() : box[1].z();
        return low + (high - low) * share / 2;
    }

    private boolean within(final Bounds box, final Spot spot) {
        return spot.across() > box.least().across() + 1 && spot.across() < box.most().across() - 1 && spot.up() > box
                .least().up() + 1 && spot.up() < box.most().up() - 1 && spot.along() > box.least().along() + 1 && spot
                        .along() < box.most().along() - 1;
    }
}
