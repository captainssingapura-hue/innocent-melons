package melons.innocent.demos.town;

import melons.innocent.building.bench.Offered;
import melons.innocent.demos.buildings.AllBuildings;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Every building there is, each once, as the buildings bench offers it: the towers of Marina Bay, the first engine's
 * buildings, the campus's huts, and one each of those built from specifications; and blocks of flats wherever there is
 * land left. The sands' hotel and the park that lies across it are not here yet.
 *
 * @param designs the buildings, and after them the flats
 * @param once    how many are to stand once
 */
record Everything(List<Design> designs, int once) implements Estate {

    /** The two that are not here yet. */
    private static final String TOWER = "Wall tower";
    private static final String PARK = "Sky park";
    private static final long SEED = 1_965;

    Everything() {
        this(new Standing().designs());
    }

    /** Those that are to stand once, each built, and each tower in colours of its own. */
    private record Standing() {

        List<Design> designs() {
            final List<Offered> offered = new AllBuildings().offered().offered().stream().filter(one ->
                    !List.of(TOWER, PARK).contains(one.name())).toList();
            final Liveries liveries = new Liveries();
            return IntStream.range(0, offered.size()).mapToObj(at -> liveries.worn(new Design(offered.get(at).name(),
                    offered.get(at).thing(), offered.get(at).built(offered.get(at).sample())), at)).toList();
        }
    }

    private Everything(final List<Design> once) {
        this(Stream.concat(once.stream(), new Flats().designs().stream()).toList(), once.size());
    }

    @Override
    public List<Housing.Block> blocks(final double cell, final Roads roads) {
        return new Quarters(cell, roads, designs, once, SEED).blocks();
    }
}
