package melons.innocent.grounds.works;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Laid;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixtures of made ground, a pitch or a garden, each set down on a land where that is nearly level: a bed is levelled
 * for it, at the mean of the land under it, dug where the land is higher, with banks up to where they come out of it,
 * and made up with earth held by a stone wall where it is lower; and the fixture stands on the bed in whatever holds
 * it. A fixture knows nothing of the land, and the land nothing of a fixture.
 *
 * @param fixtures them, worked out, each where its middle is to be across and along; how high is not theirs to say
 * @param which    which of them this is
 */
public record Levelled(Laid fixtures, int which) implements Laying {

    /** How far beyond the fixture the bed reaches, how far apart the land is looked at, and how thick the wall is. */
    private static final double ROUND = 150;
    private static final double LOOKED = 200;
    private static final double WALL = 40;
    /** How much its banks go up for as much out, how far they may go, and how far under the land the bed is founded. */
    private static final double RISE = 0.7;
    private static final double OUT = 600;
    private static final double DOWN = 100;

    /** What it is of, in its own frame, each piece a solid by its own shape. */
    private record Pieces(List<Umbrella> solids) implements Massed {
    }

    private Laid.Stood fixture() {
        return fixtures.stood().get(which);
    }

    /** How high the bed's top is on {@code natural}: the mean of the land under it. */
    double level(final Relief natural) {
        final Bounds bed = bed();
        double sum = 0;
        int count = 0;
        for (double x = bed.least().across(); x <= bed.most().across(); x += LOOKED) {
            for (double z = bed.least().along(); z <= bed.most().along(); z += LOOKED) {
                sum += natural.natural(x, z);
                count++;
            }
        }
        return Math.rint(sum / count);
    }

    /** What the bed takes of the ground: the fixture's box where it stands, and so far beyond it every way. */
    public Bounds bed() {
        final Spot at = fixture().at();
        final Bounds box = fixtures.box(fixture());
        final Spot more = new Spot(ROUND, 0, ROUND);
        return new Bounds(box.least().minus(more).plus(new Spot(at.across(), -box.least().up(), at.along())), box.most()
                .plus(more).plus(new Spot(at.across(), -box.least().up(), at.along())));
    }

    @Override
    public Stretch on(final Relief natural) {
        final Bounds bed = bed();
        final Bounds box = fixtures.box(fixture());
        final double level = level(natural);
        final Spot middle = new Spot(fixture().at().across(), level, fixture().at().along());
        final Spot half = bed.most().minus(bed.least()).times(0.5);
        double least = level;
        for (double x = bed.least().across(); x <= bed.most().across(); x += LOOKED) {
            for (double z = bed.least().along(); z <= bed.most().along(); z += LOOKED) {
                least = Math.min(least, natural.natural(x, z));
            }
        }
        final Spot centre = bed.least().plus(bed.most()).times(0.5);
        final Spot off = new Spot(centre.across() - middle.across(), 0, centre.along() - middle.along());
        final Bounds block = new Bounds(off.minus(new Spot(half.across(), level + DOWN - least, half.along())), off.plus(
                new Spot(half.across(), 0, half.along())));
        final String name = fixture().existence().id().address();
        return new Stretch(name + ": its bed", List.of(new Pad(centre.across(), centre.along(), half.across(), half
                .along(), level, RISE, OUT)), new Stretch.Body(middle, new Blocks(List.of(block)), walled(block)),
                List.of(new Stretch.Laid(name, new Stretch.Body(middle.plus(new Spot(0, -box.least().up(), 0)),
                        pieces(), fixtures.faces(fixture())))));
    }

    /** Everything the fixture is and has fitted to it, each a solid in the fixture's own frame. */
    private Massed pieces() {
        final Umbrella whole = fixtures.umbrella(fixture());
        return new Pieces(whole.parts(whole.bounds()).stream().map(name -> whole.part(name).umbrella()).toList());
    }

    /** The bed as it is seen: earth, between walls of stone. */
    private Faces walled(final Bounds block) {
        final Cover stone = new Cover(new Materials.Rubble());
        final Spot least = block.least();
        final Spot most = block.most();
        final List<Panel> panels = new ArrayList<>();
        panels.add(new Panel(new Bounds(least, new Spot(most.across(), most.up(), least.along() + WALL)), stone));
        panels.add(new Panel(new Bounds(new Spot(least.across(), least.up(), most.along() - WALL), most), stone));
        panels.add(new Panel(new Bounds(new Spot(least.across(), least.up(), least.along() + WALL), new Spot(least
                .across() + WALL, most.up(), most.along() - WALL)), stone));
        panels.add(new Panel(new Bounds(new Spot(most.across() - WALL, least.up(), least.along() + WALL), new Spot(most
                .across(), most.up(), most.along() - WALL)), stone));
        panels.add(new Panel(new Bounds(new Spot(least.across() + WALL, least.up(), least.along() + WALL), new Spot(most
                .across() - WALL, most.up() - 1, most.along() - WALL)), new Cover(new Materials.Topsoil())));
        return new Faces(panels, List.of());
    }
}
