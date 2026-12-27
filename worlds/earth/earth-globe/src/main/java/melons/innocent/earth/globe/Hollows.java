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
            new Hollow("Lake Eyre", -30, 136, -27, 138.6, Hollow.DRY),
            new Hollow("Black Sea and Sea of Marmara, behind their straits", 40.2, 26.6, 47.4, 42, 0),
            new Hollow("Dead Sea", 30.8, 35.2, 31.85, 35.7, -430),
            new Hollow("Jordan valley", 31.85, 35.3, 33.1, 35.8, Hollow.DRY),
            new Hollow("Qattara and Siwa", 28.4, 25, 30.6, 29.6, Hollow.DRY),
            new Hollow("Faiyum", 29, 30.2, 29.7, 31.1, -44),
            new Hollow("Danakil", 12.9, 39.8, 14.7, 41.3, Hollow.DRY),
            new Hollow("Assal", 11.55, 42.3, 11.8, 42.5, -155),
            new Hollow("Chotts of the Sahara", 33.5, 5.8, 34.9, 8.4, Hollow.DRY),
            new Hollow("Tah", 27.4, -13.1, 28.2, -12.2, Hollow.DRY),
            new Hollow("Polders of Holland, in the south", 51.75, 4.45, 52.35, 5.3, Hollow.DRY),
            new Hollow("Polders of Holland, in the north", 52.35, 4.75, 52.95, 5.05, Hollow.DRY),
            new Hollow("Polders of Flevoland", 52.25, 5.15, 52.75, 5.85, Hollow.DRY),
            new Hollow("Death Valley", 35.5, -117.3, 37, -116.4, Hollow.DRY),
            new Hollow("Salton Sea", 32.6, -116.4, 33.8, -115.2, -70),
            new Hollow("Laguna Salada", 32, -116, 32.6, -115.4, Hollow.DRY),
            new Hollow("Lake Enriquillo", 18.3, -72.1, 18.7, -71.2, -43),
            new Hollow("Gualicho", -40.7, -65.7, -40.2, -64.8, Hollow.DRY),
            new Hollow("Salinas of Valdes", -42.75, -64.25, -42.4, -63.85, Hollow.DRY),
            new Hollow("Great hollow of San Julian", -49.8, -69, -49.2, -68, Hollow.DRY));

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
