package melons.innocent.plants.mocks;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.catalogue.Usual;
import com.example.fxsuite.existence.Plants;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.scene.Umbrella;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * The plants for the catalogue: every one a land may be planted with, and what is usual of each kind; each its sheet,
 * the mock made to it and, of a tree, what is run into. And the same three of any other plant, given its own sheet.
 */
public record PlantsCatalogued() {

    /** Each plant there is. */
    public List<Entry> entries() {
        return Arrays.stream(Growing.values()).map(plant -> mocked(new Entry(plant.title().toLowerCase(Locale.ROOT),
                new Named<>(plant.kind(), plant.title()), plant.said()), plant::sheet)).toList();
    }

    /** What is usual of each kind. */
    public List<Entry> usual() {
        return List.of(usual(Growing.BROADLEAF), usual(Growing.SHRUBS), usual(Growing.GRASS));
    }

    private Entry usual(final Growing plant) {
        final Leaf<?> kind = plant.kind();
        return mocked(new Entry("usual " + kind.name().replace('-', ' '), new Usual<>(kind), "No design: what stands"
                + " for any of its kind that brings no sheet of its own."), plant::sheet);
    }

    /** {@code design} giving that sheet for its own, and the mock made to it. */
    public Entry mocked(final Entry design, final Supplier<PlantSheet> sheet) {
        final Entry mocked = design.giving(Gives.SHEET, PlantSheet.class, sheet).giving(Gives.MOCK, PlantMock.class,
                () -> new PlantMock(sheet.get()));
        // whatever is met as a tree has something to be met; what is of any other kind has nothing
        return design.design().kind().equals(new Plants.Tree()) ? mocked.giving(Gives.SOLID, Umbrella.class,
                () -> new PlantMock(sheet.get()).solid().orElseThrow()) : mocked;
    }
}
