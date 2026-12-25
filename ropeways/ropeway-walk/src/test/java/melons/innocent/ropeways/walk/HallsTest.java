package melons.innocent.ropeways.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.ropeways.machine.Lift;
import melons.innocent.ropeways.machine.Lifts;
import melons.innocent.ropeways.machine.Ropeway;
import melons.innocent.ropeways.scene.RopewayInScene;
import melons.innocent.towers.walk.Stand;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A ropeway's halls, proved by geometry: nothing that goes round on the rope touches anything of either hall. */
class HallsTest {

    private RopewayInScene on(final Lift lift) {
        // level ground at each station, as the land is once its pits are cut, and a slope between
        return new RopewayInScene("the lift", new Ropeway(lift, new Spot(0, 0, 0), new Spot(0, 9_000, 40_000),
                (across, along) -> Math.max(0, Math.min(9_000, (along - 3_500) * 0.2535))));
    }

    @Test
    void noCarrierTouchesEitherHallAllTheWayRound() {
        for (final Lift lift : List.of(new Lifts().gondola(), new Lifts().detachableChair(), new Lifts()
                .fixedChair())) {
            final RopewayInScene in = on(lift);
            final Halls halls = new Halls(in);
            for (final boolean lower : new boolean[] {true, false}) {
                final Stand stand = halls.stand(lower);
                stand.fits(stand.moves());
                final List<Panel> panels = stand.faces(stand.matrix().stood().getFirst()).panels();
                assertTrue(panels.size() > 20, "a hall of many pieces: " + panels.size());
                final Frame station = in.station(lower);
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
                            for (final Panel panel : panels) {
                                assertTrue(!within(panel.box(), there), lift.kind().getClass().getSimpleName()
                                        + (lower ? " lower" : " upper") + ": a carrier in " + panel.box() + " at "
                                        + there);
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
        assertTrue(under > 300 && under < 1_200, "the upper hall's front stands over the slope: " + under);
        assertTrue(new Halls(in).hall(true).drives() && !new Halls(in).hall(false).drives());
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
