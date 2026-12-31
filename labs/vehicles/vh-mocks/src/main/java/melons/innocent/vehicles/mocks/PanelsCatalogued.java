package melons.innocent.vehicles.mocks;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Things;
import melons.innocent.parts.panels.PanelMock;
import melons.innocent.parts.panels.PanelSheet;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** The panels there are, for the catalogue: each a design of a panel, its sheet and the mock made to it. */
public record PanelsCatalogued() {

    public List<Entry> entries() {
        return Stream.of(PanelMade.values()).map(this::entry).toList();
    }

    private Entry entry(final PanelMade made) {
        final String called = made.sheet().title().toLowerCase(Locale.ROOT) + " panel";
        return new Entry(called, new Named<>(new Things.Panel(), called), made.about()).giving(Gives.SHEET, PanelSheet
                .class, made::sheet).giving(Gives.MOCK, PanelMock.class, () -> new PanelMock(made.sheet()));
    }
}
