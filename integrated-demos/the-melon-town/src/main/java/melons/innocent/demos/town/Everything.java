package melons.innocent.demos.town;

import melons.innocent.building.bench.Offered;
import melons.innocent.demos.buildings.AllBuildings;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Every building there is, each once, as the buildings bench offers it: the towers of Marina Bay, the first engine's
 * buildings, the campus's huts, and one each of those built from specifications; and blocks of flats wherever there
 * is land left. The sands' hotel and the park that lies across it are not here yet, and one slab block is longer than
 * a block.
 *
 * @param designs the buildings, and after them the flats
 * @param once    how many are to stand once
 */
record Everything(List<Design> designs, int once) implements Estate {

    /** The two of the sands, which are not here yet. */
    private static final String TOWER = "Wall tower";
    private static final String PARK = "Sky park";
    /** One that is longer than a block of the town: there are flats of its kind that are not. */
    private static final String LONG = "Generic Slab Block";
    private static final long SEED = 1_965;
    /** How many blocks the town is across. */
    private static final int BLOCKS = 10;

    Everything() {
        this(new Standing().designs());
    }

    /** Those that are to stand once, each built, and each tower in colours of its own. */
    private record Standing() {

        List<Design> designs() {
            final List<Offered> offered = new AllBuildings().offered().offered().stream().filter(one ->
                    !List.of(TOWER, PARK, LONG).contains(one.name())).toList();
            final Liveries liveries = new Liveries();
            return IntStream.range(0, offered.size()).mapToObj(at -> liveries.worn(new Design(offered.get(at).name(),
                    offered.get(at).thing(), offered.get(at).built(offered.get(at).sample())), at)).toList();
        }
    }

    private Everything(final List<Design> once) {
        this(Stream.concat(once.stream(), new Flats().designs().stream()).toList(), once.size());
    }

    /** On city blocks, as the buildings bench stands a tower. */
    @Override
    public Town town() {
        final Grid grid = new Grid(BLOCKS);
        final List<Housing.Block> housing = new CityBlocks(grid, designs, once, SEED).blocks();
        return new Town(grid, designs, housing, new Paving(grid, designs).laid(housing));
    }
}
