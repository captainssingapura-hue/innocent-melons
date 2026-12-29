package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Course;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The park's rally loop: it comes back to where it began, close to the land all the way, and is all of gravel. */
class RallyLoopTest {

    private final ParkLand land = new ParkLand();
    private final Relief relief = land.relief();
    private final RallyLoop loop = new RallyLoop(relief, land.datum());
    private final Lengthwise works = (Lengthwise) loop.trace().whole().works();

    /** The middle of it every so many metres, over the field: across, up and along, in metres. */
    private List<double[]> middle(final double apart) {
        final List<List<Pose>> lines = works.lines(apart * 100, 0, works.length());
        final List<Pose> left = lines.getFirst();
        final List<Pose> right = lines.getLast();
        return Stream.iterate(0, k -> k < left.size(), k -> k + 1).map(k -> new double[] {(left.get(k).x()
                + right.get(k).x()) / 200, (left.get(k).up() + right.get(k).up()) / 200, (left.get(k).z() + right.get(k)
                        .z()) / 200}).toList();
    }

    @Test
    void itComesBackToWhereItBeganGoingTheSameWay() {
        final Pose begins = works.in(Way.MAIN).at();
        final Pose ends = works.out(Way.MAIN).at();
        assertEquals(begins.x(), ends.x(), 0.1);
        assertEquals(begins.z(), ends.z(), 0.1);
        assertEquals(begins.up(), ends.up(), 0.1);
        assertEquals(0, Math.IEEEremainder(begins.heading() - ends.heading(), 360), 1e-3);
        assertTrue(works.length() > 200_000 && works.length() < 300_000, "two or three kilometres");
    }

    @Test
    void itIsNeverFarOverTheLandNorUnderIt() {
        for (final double[] at : middle(5)) {
            final double over = at[1] - (land.high(at[0] * 100, at[2] * 100) + land.datum()) / 100;
            assertTrue(over < 4 && over > -4, "at " + at[0] + ", " + at[2] + ": " + over);
        }
    }

    @Test
    void itKeepsOffEverythingOnTheField() {
        for (final double[] at : middle(5)) {
            for (final Piece piece : land.pieces().all()) {
                final Piece.Plot plot = piece.plot();
                assertTrue(piece instanceof Marked || at[0] < plot.west() - 5 || at[0] > plot.east() + 5 || at[2] < plot
                        .south() - 5 || at[2] > plot.north() + 5, piece.called());
            }
        }
    }

    @Test
    void allOfItLiesOnSomethingAndIsOfGravel() {
        assertEquals(List.of(), loop.track().laid().problems());
        for (final Laying laying : loop.track().laid().laid()) {
            for (final Stretch.Laid laid : laying.on(relief).laid()) {
                assertEquals(Set.of(new Materials.Gravel()), laid.body().faces().sheets().stream().map(sheet ->
                        sheet.cover().material()).collect(Collectors.toSet()));
            }
        }
    }

    @Test
    void whoeverGoesRoundItGoesThroughEachOfItsGatesOnceInTheirOrder() {
        final List<Course.Gate> gates = land.courses().getFirst().gates();
        final List<Spot> way = middle(3).stream().map(at -> new Spot(at[0] * 100, 0, at[2] * 100)).toList();
        final List<Integer> through = new ArrayList<>();
        for (int k = 0; k < way.size(); k++) {
            for (int gate = 0; gate < gates.size(); gate++) {
                if (gates.get(gate).crossed(way.get(k), way.get((k + 1) % way.size())).isPresent()) {
                    through.add(gate);
                }
            }
        }
        assertEquals(IntStream.range(0, gates.size()).boxed().toList(), through);
    }

    @Test
    void theHighestVehicleGoesUnderTheBannerWhereALapBegins() {
        final Stretch.Body banner = loop.banner().on(relief).banked();
        final Course.Gate line = land.courses().getFirst().gates().getFirst();
        final Spot middle = line.left().plus(line.right()).times(0.5).minus(banner.at());
        final List<Spot> over = banner.faces().sheets().stream().flatMap(sheet -> sheet.patches().stream()).flatMap(
                patch -> patch.corners().stream()).filter(corner -> Math.abs(corner.across() - middle.across()) < 200)
                .toList();
        assertFalse(over.isEmpty());
        assertTrue(over.stream().allMatch(corner -> corner.up() > 450));
    }

    @Test
    @Tag("slow")
    void itsGroundworksAreWrittenDownAsTheyAreFound() {
        assertEquals(loop.track().found(), loop.track().laid().works());
    }
}
