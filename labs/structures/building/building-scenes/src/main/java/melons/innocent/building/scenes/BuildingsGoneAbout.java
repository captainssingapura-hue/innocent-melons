package melons.innocent.building.scenes;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.building.bench.BuildingsCatalogued;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.List;

/**
 * The buildings of the catalogue as they are gone about: to what each is put together of, what is run into and stood on
 * in it, and its doors, where any are hung; and one more way to build a house, of containers.
 */
public record BuildingsGoneAbout() {

    /** Each of them. */
    public List<Entry> entries() {
        final List<Entry> all = new ArrayList<>();
        new BuildingsCatalogued().entries().forEach(entry -> all.add(goneAbout(entry)));
        all.add(solid(new Entry("container house", new Buildings.House(),
                "A home of shipping containers, raised over the ground on its legs.").giving(Gives.PARTS,
                        Structure.class, () -> new BuildingScenes().containers())));
        return all;
    }

    /** {@code entry} and what of it is met with; as it is, where it is built by nothing. */
    private Entry goneAbout(final Entry entry) {
        if (!entry.gives().containsKey(Gives.PARTS)) {
            return entry;
        }
        return doored(entry) ? solid(entry).giving(Gives.STATES, Umbrella.class, () -> umbrella(entry)) : solid(entry);
    }

    private Entry solid(final Entry entry) {
        return entry.giving(Gives.SOLID, Umbrella.class, () -> umbrella(entry));
    }

    /** Whether doors are hung in it: a Song building's doorways stand open. */
    private boolean doored(final Entry entry) {
        return entry.design() instanceof Buildings.House || entry.design() instanceof Buildings.SlabBlock
                || entry.design() instanceof Buildings.PointBlock;
    }

    private Umbrella umbrella(final Entry entry) {
        return new Explored().subject(entry.name(), entry.design(), entry.given(Gives.PARTS, Structure.class)
                .orElseThrow(), List.of()).umbrella();
    }
}
