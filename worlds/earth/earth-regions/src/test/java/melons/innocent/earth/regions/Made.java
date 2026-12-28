package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Relief;
import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.studies.Border;
import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Follows;
import melons.innocent.earth.studies.Region;
import melons.innocent.earth.studies.Study;

import java.util.List;
import java.util.stream.IntStream;

/**
 * Land made up to be fitted to, with nothing on it but what is asked for: rough mountains west of a foot that winds
 * about 10 degrees east, as high as they get within some 9 km, a plain that falls to the east of it, and a river that
 * winds down the plain about 1 degree north.
 */
public record Made() implements Relief {

    /** How far east the foot of the mountains is, so far north. */
    double foot(final double north) {
        return 10 + 0.12 * Math.sin(3 * north);
    }

    /** How far north the river is, so far east. */
    double river(final double east) {
        return 1 + 0.12 * Math.sin(4 * east);
    }

    @Override
    public double metres(final double north, final double east, final double apart) {
        final double in = foot(north) - east;
        final double plain = 200 - 40 * (east - 10) + 60 * Math.min(1, Math.abs(north - river(east)));
        return plain + (in > 0 ? Math.min(1, 12 * in) * (900 + 700 * Math.sin(60 * north) * Math.sin(60 * east)) : 0);
    }

    @Override
    public boolean known() {
        return true;
    }

    @Override
    public int finest() {
        return 5;
    }

    /** A region of that name with its seed there. */
    public Region region(final String name, final double north, final double east) {
        return new Region(name, "own", List.of(new Spot(north, east)), "none", new Climate(0, 0, 0, 0), "none", List.of(
                "hills"), List.of(), 0x806040);
    }

    /** A border through spots, each its degrees north and then its degrees east. */
    public Border border(final String name, final Follows follows, final double... northEast) {
        return new Border(name, follows, follows == Follows.GRADUAL ? 50 : 0, IntStream.range(0, northEast.length / 2)
                .mapToObj(one -> new Spot(northEast[2 * one], northEast[2 * one + 1])).toList());
    }

    /**
     * Mountains, and the plain in two by the river, all shut in by an edge: the foot and the river drawn straight and
     * some way off.
     */
    public Study study() {
        return new Study("made up", "nothing", new Spot(1, 10), 500, List.of(border("edge", Follows.EDGE, 2.5, 10.2,
                2.5, 8, -0.5, 8, -0.5, 10.2, -0.5, 12, 0.8, 12, 2.5, 12, 2.5, 10.2), border("foot", Follows.FOOT, 2.5,
                10.2, 1.2, 10.2, -0.5, 10.2), border("river", Follows.RIVER, 1.2, 10.2, 0.8, 12)), List.of(
                region("mountains", 1, 9), region("north plain", 2, 11), region("south plain", 0, 11)), List.of(),
                List.of());
    }
}
