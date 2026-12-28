package melons.innocent.earth.cities;

import java.util.Map;
import java.util.Set;

/**
 * Where the published map is wrong of how many live in a place, by the map's own numbers for its places. Most of them
 * have the people of a larger one of the same name somewhere else.
 */
final class Miscounts {

    /** Small places, how many live in which is not known: the map has their namesakes' people for them. */
    private static final Set<String> NAMESAKES = Set.of(
            // Natal and Crato, both in Amazonas, and Vila Velha in Amapá
            "1159148743", "1159148747", "1159148899",
            // Al Hillah in Arabia, Niamey in Maradi, Santa Ana in El Beni
            "1159128275", "1159149391", "1159131711",
            // Escuintla in Chiapas, Mazatlán in Sonora
            "1159129425", "1159138371",
            // Noginsk in Evenkia, Nakhodka in the Yamal, Palatka in Magadan
            "1159146611", "1159137533", "1159146771");

    /** Places it has twice, a few kilometres apart: Bandar Lampung. */
    private static final Set<String> TWICE = Set.of("1159139819");

    /** Amaravati has the people of all the country round it, Vijayawada's too, which is there by itself. */
    private static final Map<String, Integer> OTHERWISE = Map.of("1730025037", 103_000);

    /** Whether a place is there already, by another number. */
    boolean twice(final String number) {
        return TWICE.contains(number);
    }

    /** How many live in a place, where the map says {@code said}; nothing, where that is not known. */
    int people(final String number, final int said) {
        return NAMESAKES.contains(number) ? 0 : OTHERWISE.getOrDefault(number, Math.max(0, said));
    }
}
