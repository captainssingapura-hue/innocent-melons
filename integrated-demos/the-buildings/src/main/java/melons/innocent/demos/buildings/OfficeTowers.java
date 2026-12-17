package melons.innocent.demos.buildings;

import com.example.fxsuite.avatar.buildings.OfficeTower;
import com.example.fxsuite.bay.buildings.Refined;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.building.bench.Offered;

import melons.innocent.lifts.spec.Lining;
import melons.innocent.lifts.spec.Linings;
import melons.innocent.lifts.spec.Use;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The towers with a lobby and lifts: one from a few figures, and every refined tower of Marina Bay, each as its own
 * description has it, put by what its storeys are for. Each is turned so that its way in is at its front, and has
 * lifts in its shafts. One that there is only one of, and that has a place of its own in the tree, is put there.
 */
record OfficeTowers() {

    /**
     * A tower there is only one of.
     *
     * @param thing  what it is in the tree: itself
     * @param lining what its lifts are lined with
     */
    private record Iconic(Leaf<?> thing, Lining lining) {
    }

    /** Those, by their names. One more is a line more here, and a leaf in the tree. */
    private Optional<Iconic> iconic(final String name) {
        return Optional.ofNullable(switch (name) {
            case "Republic Plaza" -> new Iconic(new Buildings.RepublicPlaza(), new Linings().luxury());
            default -> null;
        });
    }

    /** How far beside the middle of a lobby's way in one goes in, since a column may stand behind the middle of it. */
    private static final double ASIDE = 120;

    List<Offered> offered() {
        final List<Offered> offered = new ArrayList<>(List.of(new Offered(new Older<>(new Buildings.OfficeTower(),
                (Set.OfOffices set) -> solids(OfficeTower.generic(set.wide(), set.deep(), set.cut(), set.notch(),
                        set.lobby(), set.floors(), set.storey(), set.zones(), set.cars(), set.fastest()),
                        Optional.empty())),
                new Set.OfOffices(5_200, 5_200, 800, 600, 950, 12, 465, 1, 4, 400), "Office tower, from figures")));
        for (final Refined.Tower tower : Refined.TOWERS) {
            final Optional<Iconic> iconic = iconic(tower.name());
            offered.add(new OlderBuildings().made(iconic.<Leaf<?>>map(Iconic::thing).orElseGet(
                    () -> thing(tower.model().get())), tower.name(),
                    () -> solids(tower.model().get(), iconic.map(Iconic::lining))));
        }
        return offered;
    }

    /** What {@code tower} is, by what most of its storeys are for. */
    private Leaf<?> thing(final OfficeTower tower) {
        if (most(tower, "homes")) {
            return new Buildings.HomesTower();
        }
        if (most(tower, "hotel rooms")) {
            return new Buildings.HotelTower();
        }
        return most(tower, "courts") ? new Buildings.Courthouse() : new Buildings.OfficeTower();
    }

    /** What its lifts are for, by the same. */
    private Use use(final OfficeTower tower) {
        return most(tower, "homes") ? Use.HOMES : most(tower, "hotel rooms") ? Use.HOTEL : Use.OFFICES;
    }

    private boolean most(final OfficeTower tower, final String use) {
        return tower.uses().stream().filter(use::equals).count() * 2 > tower.storeys();
    }

    private Solids solids(final OfficeTower tower, final Optional<Lining> lining) {
        final double[] from = tower.outline().get(tower.front());
        final double[] to = tower.outline().get((tower.front() + 1) % tower.outline().size());
        final double most = tower.outline().stream().mapToDouble(at -> at[1]).max().orElseThrow();
        final double least = tower.outline().stream().mapToDouble(at -> at[1]).min().orElseThrow();
        final Solids solids = new Solids(tower.solids(tower.storeys(), true),
                OptionalDouble.of((from[0] + to[0]) / 2 + ASIDE), new Wells(tower, use(tower), lining).offered());
        return from[1] < (most + least) / 2 ? solids.turned() : solids;
    }
}
