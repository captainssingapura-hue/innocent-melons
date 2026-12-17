package melons.innocent.beijing.making;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.mapping.Mapped;
import melons.innocent.road.mapping.MappedRoads;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.survey.Crossroads;
import melons.innocent.road.tracing.Trace;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Makes the old city's streets end at junctions where they meet, all of them, and writes them: whichever goes on
 * through another, or ends on it, on the level.
 *
 * <pre>mvn -pl beijing-making exec:java -Dexec.mainClass=melons.innocent.beijing.making.Streets
 *     -Dexec.args="old-city.txt"</pre>
 */
public final class Streets {

    private final Standards standards = new BeijingDefaults().standards();
    private final Rings rings = new Rings();

    private Streets() {
    }

    public static void main(final String[] args) throws IOException {
        new Streets().made(Path.of(args[0]));
    }

    private void made(final Path kept) throws IOException {
        final MappedRoads was = rings.second();
        final OldCity city = new OldCity(was);
        final Layout layout = city.layout();
        final Crossroads crossroads = city.crossroads(city.streets());
        final Network network = crossroads.network();
        final MappedRoads made = new MappedRoads(was.governed(), crossroads.pieces().stream().map(piece -> new Mapped(
                network.road(piece.road().name()).orElseThrow(), real(was, layout, piece))).toList(), network.forks(),
                network.separations(), network.junctions(), new SectionValues<>());
        Files.write(kept, rings.written(made));
        System.out.println(network.junctions().size() + " junctions, by how many ways: " + network.junctions().stream()
                .collect(Collectors.groupingBy(junction -> junction.arms().size(), TreeMap::new,
                        Collectors.counting())));
        crossroads.said().forEach(System.out::println);
        new Soundness(standards).faults(network).stream().filter(fault -> fault.kind() != Fault.Kind.CLOSE).map(
                Fault::said).forEach(System.out::println);
    }

    /** As much of the real line as {@code piece} is of its road: from its one end, by what is between, to its other. */
    private Trace real(final MappedRoads was, final Layout layout, final Crossroads.Piece piece) {
        final Mapped mapped = was.roads().stream().filter(one -> one.road().name().equals(piece.was())).findFirst()
                .orElseThrow();
        final Alignment line = layout.lines().get(piece.was());
        if (piece.to() - piece.from() >= line.road().length()) {
            return mapped.real();
        }
        final double[] stations = mapped.real().stations();
        final double scale = line.road().length() / stations[stations.length - 1];
        final List<Trace.Place> places = new ArrayList<>(List.of(at(mapped.real(), stations, piece.from() / scale)));
        for (int k = 0; k < stations.length; k++) {
            if (stations[k] * scale > piece.from() + 1 && stations[k] * scale < piece.to() - 1) {
                places.add(mapped.real().places().get(k));
            }
        }
        places.add(at(mapped.real(), stations, piece.to() / scale));
        return new Trace(places);
    }

    private Trace.Place at(final Trace real, final double[] stations, final double s) {
        int k = 1;
        while (k < stations.length - 1 && stations[k] < s) {
            k++;
        }
        final double on = Math.clamp((s - stations[k - 1]) / (stations[k] - stations[k - 1]), 0, 1);
        final Trace.Place one = real.places().get(k - 1);
        final Trace.Place other = real.places().get(k);
        return new Trace.Place(one.x() + on * (other.x() - one.x()), one.z() + on * (other.z() - one.z()));
    }
}
