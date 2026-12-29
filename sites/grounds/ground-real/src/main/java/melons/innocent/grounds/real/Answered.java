package melons.innocent.grounds.real;

import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/**
 * What OpenStreetMap answered a question with, read by its own words and not as a whole: each way and relation it
 * holds, a thing's points, and what a thing's tags say. Shared by whatever reads such an answer.
 *
 * @param answered the answer, as text
 */
record Answered(String answered) {

    private static final String TYPE = "\"type\"";
    private static final String GEOMETRY = "\"geometry\"";
    private static final String LAT = "\"lat\"";
    /** How a letter said by its number begins, and how many figures the number has. */
    private static final String NUMBERED = "\\u";
    private static final int FIGURES = 4;

    /** What is said of each way and each relation, from its number on to where the next one's begins. */
    List<String> things() {
        final List<String> things = new ArrayList<>();
        int began = -1;
        for (int at = answered.indexOf(TYPE); at >= 0; at = answered.indexOf(TYPE, at + 1)) {
            final Reading here = new Reading(answered, at);
            final String sort = here.passes(TYPE, ":") ? here.quoted().orElse("") : "";
            if (("way".equals(sort) || "relation".equals(sort)) && here.passes(",", "\"id\"")) {
                if (began >= 0) {
                    things.add(answered.substring(began, at));
                }
                began = here.at();
            }
        }
        if (began >= 0) {
            things.add(answered.substring(began));
        }
        return things;
    }

    /** The points of a thing's first run of them: a way's own, or a relation's first member's. */
    List<MappedWaters.At> points(final String thing) {
        final int from = thing.indexOf(GEOMETRY);
        return from < 0 ? List.of() : points(thing, from);
    }

    /** The outlines a thing has: a way's own, or those a relation's outer members make, joined end to end. */
    List<List<MappedWaters.At>> outlines(final String thing) {
        final List<List<MappedWaters.At>> runs = new ArrayList<>();
        int before = 0;
        for (int at = thing.indexOf(GEOMETRY); at >= 0; at = thing.indexOf(GEOMETRY, at + 1)) {
            // what is said of a member is said before its points
            if (said(thing.substring(before, at), "role").filter("inner"::equals).isEmpty()) {
                runs.add(points(thing, at));
            }
            before = at;
        }
        return new Joined(runs).all();
    }

    private List<MappedWaters.At> points(final String thing, final int from) {
        final int to = thing.indexOf(']', from);
        final String run = thing.substring(from, to < 0 ? thing.length() : to);
        final List<MappedWaters.At> points = new ArrayList<>();
        for (int at = run.indexOf(LAT); at >= 0; at = run.indexOf(LAT, at + 1)) {
            final Reading here = new Reading(run, at);
            final Optional<String> north = here.passes(LAT, ":") ? here.number() : Optional.empty();
            final Optional<String> east = north.isPresent() && here.passes(",", "\"lon\"", ":") ? here.number()
                    : Optional.empty();
            if (east.isPresent()) {
                points.add(new MappedWaters.At(Double.parseDouble(north.get()), Double.parseDouble(east.get())));
            }
        }
        return points;
    }

    /** What a thing's tags say under {@code key}, between quotes. */
    Optional<String> said(final String thing, final String key) {
        final String quoted = "\"" + key + "\"";
        for (int at = thing.indexOf(quoted); at >= 0; at = thing.indexOf(quoted, at + 1)) {
            final Reading here = new Reading(thing, at);
            final Optional<String> said = here.passes(quoted, ":") ? here.quoted() : Optional.empty();
            if (said.isPresent()) {
                return said;
            }
        }
        return Optional.empty();
    }

    /** What is written with the escapes of a quoted text taken out: a letter said by its number, as the letter. */
    String unescaped(final String quoted) {
        final StringBuilder plain = new StringBuilder();
        int at = 0;
        while (at < quoted.length()) {
            final int figures = at + NUMBERED.length();
            if (quoted.startsWith(NUMBERED, at) && numbered(quoted, figures)) {
                plain.append((char) HexFormat.fromHexDigits(quoted, figures, figures + FIGURES));
                at = figures + FIGURES;
            } else {
                plain.append(quoted.charAt(at));
                at++;
            }
        }
        return plain.toString();
    }

    /** Whether the whole number of a letter is at {@code from}. */
    private boolean numbered(final String quoted, final int from) {
        return from + FIGURES <= quoted.length() && quoted.substring(from, from + FIGURES).chars().allMatch(
                HexFormat::isHexDigit);
    }
}
