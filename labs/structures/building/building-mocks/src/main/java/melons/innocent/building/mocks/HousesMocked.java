package melons.innocent.building.mocks;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.catalogue.Usual;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.core.scene.Umbrella;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * The houses for the catalogue: every one that may stand where only houses are known of, and what is usual of a low
 * building; each its sheet, the mock made to it and what is run into. And the same three of any other house, given its
 * own sheet.
 */
public record HousesMocked() {

    /** Each house there is. */
    public List<Entry> entries() {
        return Arrays.stream(Housing.values()).map(house -> mocked(new Entry(house.title().toLowerCase(Locale.ROOT),
                new Named<>(house.kind(), house.title()), house.said()), house::sheet)).toList();
    }

    /** What is usual of the kind they are. Of the other kinds of building nothing is, yet. */
    public List<Entry> usual() {
        return List.of(mocked(new Entry("usual low building", new Usual<>(new Buildings.LowBuilding()), "No design:"
                + " what stands for any of its kind that brings no sheet of its own."), Housing.COTTAGE::sheet));
    }

    /** {@code design} giving that sheet for its own, the mock made to it, and its solid. */
    public Entry mocked(final Entry design, final Supplier<HouseSheet> sheet) {
        return design.giving(Gives.SHEET, HouseSheet.class, sheet).giving(Gives.MOCK, HouseMock.class,
                () -> new HouseMock(sheet.get())).giving(Gives.SOLID, Umbrella.class,
                        () -> new HouseMock(sheet.get()).solid());
    }
}
