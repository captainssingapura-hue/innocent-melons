package melons.innocent.grounds.views;

import java.util.List;
import java.util.Optional;

/**
 * An address of a web map read for the view it is of: after its {@code @}, so far north, so far east, and a zoom
 * ending in {@code z}. An address that says how far off the eye is and not a zoom is of no view here.
 *
 * @param address the address
 */
public record Addressed(String address) {

    /** The view, if the address says one. */
    public Optional<MapView> view() {
        final int from = address.indexOf('@');
        if (from < 0) {
            return Optional.empty();
        }
        final int slash = address.indexOf('/', from);
        final List<String> parts = new Commas(address.substring(from + 1, slash < 0 ? address.length() : slash))
                .parts();
        if (parts.size() < 3 || !parts.get(2).endsWith("z")) {
            return Optional.empty();
        }
        try {
            return Optional.of(new MapView(Double.parseDouble(parts.get(0)), Double.parseDouble(parts.get(1)),
                    (int) Math.round(Double.parseDouble(parts.get(2).substring(0, parts.get(2).length() - 1)))));
        } catch (final IllegalArgumentException unread) {
            return Optional.empty();
        }
    }
}
