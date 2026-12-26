package melons.innocent.tenancies.lettings;

import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.Flat;
import melons.innocent.tenancies.core.Shop;
import melons.innocent.tenancies.core.Standard;

import java.util.ArrayList;
import java.util.List;

/**
 * A row let as rows of shop houses most often are, unit by unit: a plain shop in each bay of its ground storey, by
 * the boards said from the street's left, glazed but every third shuttered, and a flat in each bay of each storey over,
 * windowed or with a balcony. Units already taken by others are passed over, so a few larger tenancies may be let first
 * and the rest of the row filled round them.
 *
 * @param host      the row's name
 * @param bays      how many bays it has
 * @param storeys   how many storeys
 * @param boards    the shops' signage, from the street's left; a shop past the last has a plain blank board
 * @param balconies whether its flats have balconies
 */
public record Throughout(String host, int bays, int storeys, List<Signage> boards, boolean balconies) {

    public Throughout {
        boards = List.copyOf(boards);
    }

    /** Every unit of it not taken by {@code taken}, let as it is said, after those. */
    public List<Letting> around(final List<Letting> taken) {
        final List<Letting> all = new ArrayList<>(taken);
        int shop = 0;
        for (int storey = 0; storey < storeys; storey++) {
            for (int bay = 0; bay < bays; bay++) {
                final int at = bay;
                final int on = storey;
                if (taken.stream().noneMatch(one -> one.host().equals(host) && one.takes(at, on))) {
                    final Standard standard = storey > 0 ? new Flat(balconies) : new Shop(shop < boards.size()
                            ? boards.get(shop) : new Signage(new Signs.Board("", 0.9, 0.9, 0.86)), bay % 3 == 2);
                    shop += storey == 0 ? 1 : 0;
                    all.add(new Letting(host, bay, storey, host + ": bay " + (bay + 1) + " of storey " + (storey + 1),
                            standard));
                }
            }
        }
        return all;
    }

    /** Every unit of it let. */
    public List<Letting> all() {
        return around(List.of());
    }
}
