package melons.innocent.maps.offroad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.texture.materials.Materials;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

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
    @Tag("slow")
    void itsGroundworksAreWrittenDownAsTheyAreFound() {
        assertEquals(loop.track().found(), loop.track().laid().works());
    }
}
