package melons.innocent.grounds.real;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.NamedPeak;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The named peaks of a place, as OpenStreetMap has them: read from a file kept outside the repository, in
 * {@code ~/.innocent-melons/names/osm-peaks} unless {@code -Dnames.cache=} says another folder, which
 * {@link NamesFetch} fills. Each is where the map has it, a name written in Latin capitals where the map has one
 * that can be, and its height where the map says one. The map's data is its contributors', under the Open Database
 * Licence; nothing of it is in the repository.
 */
public final class Names {

    private static final String ASKED = "name:en int_name name:pinyin name:zh_pinyin name alt_name";

    private final Place place;
    private final Path cache = Path.of(System.getProperty("names.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "names", "osm-peaks").toString()));

    public Names(final Place place) {
        this.place = place;
    }

    /** The file this place's peaks are kept in: named by its corners, to a thousandth of a degree. */
    public Path file() {
        return cache.resolve(String.format(Locale.ROOT, "peaks_%.3f_%.3f_%.3f_%.3f.json", south(), west(), north(),
                east()));
    }

    double south() {
        return place.north(-place.deep() / 2);
    }

    double north() {
        return place.north(place.deep() / 2);
    }

    double west() {
        return place.east(-place.wide() / 2);
    }

    double east() {
        return place.east(place.wide() / 2);
    }

    /** Whether the file is there. */
    public boolean had() {
        return Files.isRegularFile(file());
    }

    /** Every peak the file holds; none, where there is no file. */
    public List<NamedPeak> peaks() {
        if (!had()) {
            return List.of();
        }
        try {
            return read(Files.readString(file(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("the peaks' file could not be read: " + file(), failed);
        }
    }

    /** The peaks in what the map answered: one to each node, read by its own words and not as a whole. */
    List<NamedPeak> read(final String answered) {
        final List<NamedPeak> all = new ArrayList<>();
        final String[] nodes = answered.split("\"type\"\\s*:\\s*\"node\"");
        for (int node = 1; node < nodes.length; node++) {
            final Optional<String> north = said(nodes[node], "lat", true);
            final Optional<String> east = said(nodes[node], "lon", true);
            if (north.isPresent() && east.isPresent()) {
                all.add(new NamedPeak(new Location(Double.parseDouble(north.get()), Double.parseDouble(east.get())),
                        named(nodes[node]), said(nodes[node], "name", false).map(this::unescaped).orElse("").strip(),
                        metres(said(nodes[node], "ele", false))));
            }
        }
        return all;
    }

    /** What a node says under {@code key}: a number where {@code number}, else what is written between quotes. */
    private Optional<String> said(final String node, final String key, final boolean number) {
        final Matcher found = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*" + (number ? "(-?[0-9.]+)"
                : "\"((?:[^\"\\\\]|\\\\.)*)\"")).matcher(node);
        return found.find() ? Optional.of(found.group(1)) : Optional.empty();
    }

    /** A height as the map writes one: a number, perhaps with a comma for its point or "m" after it. */
    private OptionalDouble metres(final Optional<String> said) {
        final Matcher found = Pattern.compile("^\\s*(-?[0-9]+(?:[.,][0-9]+)?)").matcher(said.orElse(""));
        return found.find() ? OptionalDouble.of(Double.parseDouble(found.group(1).replace(',', '.')))
                : OptionalDouble.empty();
    }

    /** The first of a node's names that can be written in Latin capitals and digits; nothing, where none can. */
    private String named(final String node) {
        for (final String key : ASKED.split(" ")) {
            final String plain = latin(said(node, key, false).map(this::unescaped).orElse(""));
            if (!plain.isEmpty()) {
                return plain;
            }
        }
        return "";
    }

    /** What is written with the escapes of a quoted text taken out: a letter said by its number, as the letter. */
    private String unescaped(final String quoted) {
        final Matcher numbered = Pattern.compile("\\\\u([0-9a-fA-F]{4})").matcher(quoted);
        final StringBuilder plain = new StringBuilder();
        while (numbered.find()) {
            numbered.appendReplacement(plain, Matcher.quoteReplacement(String.valueOf((char) Integer.parseInt(
                    numbered.group(1), 16))));
        }
        numbered.appendTail(plain);
        return plain.toString().replace("\\\"", "\"").replace("\\\\", "\\");
    }

    /**
     * A name in Latin capitals, digits and spaces, its accents dropped; nothing, where any letter of it is of
     * another script, since half a name is worse than none.
     */
    String latin(final String name) {
        final String bare = Normalizer.normalize(name, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT).replaceAll("[-'’./,()]", " ").replaceAll("\\s+", " ").trim();
        return bare.matches("[A-Z0-9 ]+") ? bare : "";
    }
}
