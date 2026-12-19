package melons.innocent.tenancies.brands;

import melons.innocent.tenancies.core.Colour;
import melons.innocent.tenancies.core.Emblem;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.Wording;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * What a map's own file says of its signs, over the design each shop has by default: the real names, or any other
 * wording, colours or style. Plain UTF-8 text, one sign a line; a line that is blank or begins with {@code #} says
 * nothing. A line is fields parted by {@code |}: first {@code brand} or {@code address}, then the brand's name (any
 * case) or the tenancy's address as the map's set-up says it, then any of these, each {@code field = value}:
 * <ul>
 *     <li>{@code main} and {@code second}: the main line and the second line, a second line of nothing for none;</li>
 *     <li>{@code style}: {@code plain}, {@code lit box}, {@code stand off} or {@code slatted};</li>
 *     <li>{@code face}, {@code letters}, {@code second colour}, {@code back}: colours as {@code #rrggbb}, a lit box's
 *     face, its main line, its second line, and a lit box's returns or the fascia letters stand off;</li>
 *     <li>{@code disc}: a projecting disc's letters, or {@code none}; {@code disc face}, {@code disc letters}: its
 *     colours;</li>
 *     <li>{@code emblem}: an emoji for its emblem, or {@code none}; {@code emblem colour}: the one colour it is drawn
 *     in.</li>
 * </ul>
 * For example {@code brand | Lucky Deer coffee | main = Any Name | second = 任何名字 | back = #a8603f}, or
 * {@code address | the camp street's north side: tea: bay 2 of storey 1 | style = lit box | face = #1d4f9a}. What a
 * brand's lines say is applied first and then what an address's say, each in the file's order, so an address wins. A
 * value may hold anything but {@code |}. A line that cannot be read is said in {@link #problems()}, in words, and the
 * rest still apply; nothing is ever thrown for a line.
 */
public record Overrides(List<Told> told, List<String> problems) {

    /** The fields a line may tell. */
    private static final String FIELDS = "main, second, style, face, letters, second colour, back, disc, disc face,"
            + " disc letters, emblem, emblem colour";

    public Overrides {
        told = List.copyOf(told);
        problems = List.copyOf(problems);
    }

    /** None: every sign as its brand has it. */
    public Overrides() {
        this(List.of(), List.of());
    }

    /** What {@code lines} of a file say. */
    public Overrides(final List<String> lines) {
        this(new Reading(lines).told(), new Reading(lines).problems());
    }

    /** The signage of the tenancy at {@code address} trading as {@code brand}, as the file says it is to be. */
    public Signage signage(final String address, final Brand brand) {
        Design design = brand.design();
        for (final Told one : told) {
            if (one.brand() && one.name().equalsIgnoreCase(brand.name().strip())) {
                design = applied(design, one);
            }
        }
        for (final Told one : told) {
            if (!one.brand() && one.name().equals(address.strip())) {
                design = applied(design, one);
            }
        }
        return design.signage();
    }

    /** The lines that name no brand among {@code brands} and no address among {@code addresses}, in words. */
    public List<String> missed(final Set<String> brands, final Set<String> addresses) {
        final Set<String> lower = Set.copyOf(brands.stream().map(one -> one.toLowerCase(Locale.ROOT)).toList());
        return told.stream().filter(one -> one.brand() ? !lower.contains(one.name().toLowerCase(Locale.ROOT))
                : !addresses.contains(one.name())).map(one -> "line " + one.number() + " names " + (one.brand()
                ? "no brand there is, " : "no address there is, ") + one.name()).toList();
    }

    private Design applied(final Design design, final Told one) {
        Design now = design;
        final Map<String, String> fields = one.fields();
        if (fields.containsKey("main") || fields.containsKey("second")) {
            now = now.worded(new Wording(fields.getOrDefault("main", now.wording().main()),
                    fields.getOrDefault("second", now.wording().second())));
        }
        if (fields.containsKey("style")) {
            now = now.styled(Arrays.stream(Style.values()).filter(style -> style.said().equals(fields.get("style")))
                    .findFirst().orElseThrow());
        }
        now = now.coloured(colour(fields, "face", now.face()), colour(fields, "letters", now.letters()),
                colour(fields, "second colour", now.second()), colour(fields, "back", now.back()));
        if (fields.containsKey("disc") || fields.containsKey("disc face") || fields.containsKey("disc letters")) {
            final String disc = fields.getOrDefault("disc", now.disc());
            now = now.disced(disc.equals("none") ? "" : disc, colour(fields, "disc face", now.discFace()),
                    colour(fields, "disc letters", now.discLetters()));
        }
        if (fields.containsKey("emblem") || fields.containsKey("emblem colour")) {
            final String emblem = fields.getOrDefault("emblem", now.emblem().glyph());
            now = now.marked(new Emblem(emblem.equals("none") ? "" : emblem, colour(fields, "emblem colour",
                    now.emblem().colour())));
        }
        return now;
    }

    private Colour colour(final Map<String, String> fields, final String name, final Colour otherwise) {
        return fields.containsKey(name) ? new Reading(List.of()).colour(fields.get(name)).orElseThrow() : otherwise;
    }

    /** The lines of a file read, keeping what can be read and saying what cannot. */
    record Reading(List<String> lines) {

        List<Told> told() {
            final List<Told> all = new ArrayList<>();
            for (int at = 0; at < lines.size(); at++) {
                if (wrong(lines.get(at)).isEmpty() && !blank(lines.get(at))) {
                    all.add(read(lines.get(at), at + 1));
                }
            }
            return all;
        }

        List<String> problems() {
            final List<String> all = new ArrayList<>();
            for (int at = 0; at < lines.size(); at++) {
                final int number = at + 1;
                wrong(lines.get(at)).forEach(one -> all.add("line " + number + ": " + one));
            }
            return all;
        }

        private boolean blank(final String line) {
            return line.isBlank() || line.strip().startsWith("#");
        }

        private Told read(final String line, final int number) {
            final String[] parts = line.split("\\|");
            final Map<String, String> fields = new LinkedHashMap<>();
            for (int at = 2; at < parts.length; at++) {
                final int equals = parts[at].indexOf('=');
                fields.put(parts[at].substring(0, equals).strip().toLowerCase(Locale.ROOT),
                        parts[at].substring(equals + 1).strip());
            }
            return new Told(parts[0].strip().equalsIgnoreCase("brand"), parts[1].strip(), fields, number);
        }

        /** What is wrong with {@code line}, in words; nothing, where it can be read or says nothing. */
        private List<String> wrong(final String line) {
            if (blank(line)) {
                return List.of();
            }
            final String[] parts = line.split("\\|");
            final List<String> wrong = new ArrayList<>();
            if (parts.length < 2 || !List.of("brand", "address").contains(parts[0].strip().toLowerCase(Locale.ROOT))
                    || parts[1].isBlank()) {
                return List.of("a line begins with brand or address and then a name, each followed by |");
            }
            for (int at = 2; at < parts.length; at++) {
                final int equals = parts[at].indexOf('=');
                if (equals < 0) {
                    wrong.add("'" + parts[at].strip() + "' is no field = value");
                    continue;
                }
                final String name = parts[at].substring(0, equals).strip().toLowerCase(Locale.ROOT);
                final String value = parts[at].substring(equals + 1).strip();
                if (!List.of(FIELDS.split(", ")).contains(name)) {
                    wrong.add("there is no field '" + name + "'; there are " + FIELDS);
                } else if (name.equals("style") && Arrays.stream(Style.values()).noneMatch(style -> style.said()
                        .equals(value))) {
                    wrong.add("there is no style '" + value + "'; there are plain, lit box, stand off and slatted");
                } else if ((name.equals("face") || name.equals("letters") || name.equals("second colour")
                        || name.equals("back") || name.equals("disc face") || name.equals("disc letters")
                        || name.equals("emblem colour"))
                        && colour(value).isEmpty()) {
                    wrong.add("'" + value + "' is no colour; a colour is #rrggbb");
                }
            }
            return wrong;
        }

        /** A colour said as {@code #rrggbb}, or nothing where it is not one. */
        Optional<Colour> colour(final String said) {
            if (!said.matches("#[0-9a-fA-F]{6}")) {
                return Optional.empty();
            }
            final int rgb = Integer.parseInt(said.substring(1), 16);
            return Optional.of(new Colour((rgb >> 16 & 0xff) / 255.0, (rgb >> 8 & 0xff) / 255.0,
                    (rgb & 0xff) / 255.0));
        }
    }
}
