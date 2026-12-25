package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Aligned;
import melons.innocent.grounds.pictures.Seen;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.road.runs.Area;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The halls of the resort's lifts as the views show them, found with nobody pointing: at each end of every gondola
 * and chairlift the map has, a building is looked for near the end of the cable, lying as the cable goes. Each found
 * is a suggestion, an area named after its lift and which end it is at, for somebody to keep or to turn down: some
 * are an annex beside the hall, and some halls are not found. Lifts of other kinds have no hall and are passed over.
 *
 * @param resort the resort's views and where it lies
 */
public record ResortStations(ResortOpen resort) {

    /** The suggestions. */
    public List<Area> suggested() throws IOException {
        final Seen seen = resort.seen();
        final List<Area> all = new ArrayList<>();
        for (final MappedPistes.Mapped lift : new MappedPistes(resort.place()).of(MappedPistes.Sort.LIFT)) {
            if (!lift.kind().equals("gondola") && !lift.kind().equals("chair_lift")) {
                continue;
            }
            final List<MappedWaters.At> points = lift.points();
            hall(seen, points.getFirst(), points.get(1)).ifPresent(corners -> all.add(new Area(lift.name()
                    + ": the hall at its first end", Optional.empty(), corners)));
            hall(seen, points.getLast(), points.get(points.size() - 2)).ifPresent(corners -> all.add(new Area(
                    lift.name() + ": the hall at its last end", Optional.empty(), corners)));
        }
        return all;
    }

    /** The hall near one end of a cable, which goes on toward {@code next}: its corners, in degrees. */
    private Optional<List<Area.Corner>> hall(final Seen seen, final MappedWaters.At end, final MappedWaters.At next) {
        final double east = resort.east(end.east());
        final double north = resort.north(end.north());
        final double goes = Math.atan2(resort.north(next.north()) - north, resort.east(next.east()) - east);
        return new Aligned(seen).near(east, north, Math.cos(goes), Math.sin(goes)).map(corners -> corners.stream()
                .map(corner -> new Area.Corner(resort.place().north(corner[1]), resort.place().east(corner[0])))
                .toList());
    }
}
