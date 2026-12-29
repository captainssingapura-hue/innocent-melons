package melons.innocent.vehicles.mocks;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.catalogue.Usual;
import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * What is usual of every kind of vehicle, for the catalogue: its sheet, the mock made to it and what of that is run
 * into; and the same three of a design, given its own sheet.
 */
public record UsualVehicles() {

    /** One of every kind there is. */
    public List<Entry> entries() {
        return Vehicles.TREE.leaves().stream().map(this::usual).toList();
    }

    private Entry usual(final Leaf<?> kind) {
        final Entry entry = new Entry("usual " + kind.name().replace('-', ' '), new Usual<>(kind),
                "No design: what is usual of its kind, and what an engine goes by till a design says otherwise.");
        final Supplier<Sheet> sheet = () -> new Sheets().of(kind);
        return mocked(entry, sheet).giving(Gives.SOLID, Umbrella.class, () -> new Mock(kind, sheet.get()).solid());
    }

    /** Those that are not the usual of their kind, and have no model yet. */
    public List<Entry> designs() {
        return Stream.concat(driven(), drawn()).toList();
    }

    private Stream<Entry> drawn() {
        return Stream.of(Drawn.values()).map(one -> new Entry(one.title().toLowerCase(Locale.ROOT), new Named<>(one
                .kind(), one.title()), one.about()).giving(Gives.SHEET, Sheet.class, one::sheet).giving(Gives.MOCK, Mock
                        .class, one::mock).giving(Gives.SOLID, Umbrella.class, () -> one.mock().solid()));
    }

    private Stream<Entry> driven() {
        return Stream.of(Design.values()).map(design -> new Entry(design.title().toLowerCase(Locale.ROOT), new Named<>(
                design.proxy().kind(), design.title()), design.about()).giving(Gives.SHEET, Sheet.class, () -> design
                        .proxy().sheet()).giving(Gives.MOCK, Mock.class, () ->
                                design.proxy().mock()).giving(Gives.SOLID, Umbrella.class, () ->
                                        design.proxy().mock().solid()));
    }

    /** {@code design} giving that sheet for its own, and the mock made to it. */
    public Entry mocked(final Entry design, final Supplier<Sheet> sheet) {
        return design.giving(Gives.SHEET, Sheet.class, sheet).giving(Gives.MOCK, Mock.class,
                () -> new Mock(design.design().kind(), sheet.get()));
    }
}
