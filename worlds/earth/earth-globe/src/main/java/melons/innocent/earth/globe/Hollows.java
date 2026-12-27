package melons.innocent.earth.globe;

import java.util.List;
import java.util.Optional;

/**
 * The hollows of the Earth that are lower than the sea and are not it. In them what is under nothing is dry land all
 * the same, but for what is under the level of their own water. Where two have a spot the first of them has it.
 */
public record Hollows() {

    private static final List<Hollow> ALL = List.of(
            new Hollow("Karagiye", 43.2, 51.5, 43.8, 52.1, Hollow.DRY),
            new Hollow("Hollows of Mangyshlak and Ustyurt", 42.1, 52.6, 43.9, 55.5, Hollow.DRY),
            new Hollow("Akchakaya and Unguz", 39.9, 54.9, 41.5, 57.3, Hollow.DRY),
            new Hollow("Caspian Sea and its lowland", 36, 45, 50, 55.6, -27),
            new Hollow("Turpan", 42.3, 88.5, 43.1, 90.1, -154),
            new Hollow("Lake Eyre", -30, 136, -27, 138.6, Hollow.DRY));

    /** How high a spot is over the water nearest to it, a metre less than nothing at the least where it is under it. */
    public double over(final double north, final double east, final double metres) {
        return metres >= 0 ? metres : of(north, east).map(hollow -> metres < hollow.level() ? Math.min(-1, metres
                - hollow.level()) : 0.0).orElse(metres);
    }

    /** Whether a spot so high is under the water of one of them. */
    public boolean water(final double north, final double east, final double metres) {
        return metres < 0 && of(north, east).filter(hollow -> metres < hollow.level()).isPresent();
    }

    private Optional<Hollow> of(final double north, final double east) {
        return ALL.stream().filter(hollow -> hollow.covers(north, east)).findFirst();
    }
}
