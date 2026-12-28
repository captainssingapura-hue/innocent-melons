package melons.innocent.earth.regions.text;

import java.util.Locale;

/**
 * Degrees as they are written: a letter, whole degrees, a colon and minutes, as N44:50 for 44 degrees and 50 minutes
 * north, and with hundredths of a minute, some 20 metres, as N44:50.25.
 */
record Degrees() {

    private static final int MINUTES = 60;
    private static final int PARTS = 100;

    /** So many whole minutes north. */
    String north(final int minutes) {
        return whole(minutes, 'N', 'S');
    }

    /** So many whole minutes east. */
    String east(final int minutes) {
        return whole(minutes, 'E', 'W');
    }

    /** So many degrees north, to a hundredth of a minute. */
    String fineNorth(final double degrees) {
        return fine(degrees, 'N', 'S');
    }

    /** So many degrees east, to a hundredth of a minute. */
    String fineEast(final double degrees) {
        return fine(degrees, 'E', 'W');
    }

    /** How many whole minutes north or east a word says. */
    int minutes(final String word) {
        final int colon = word.indexOf(':');
        if (colon < 2) {
            throw new IllegalArgumentException("not degrees and minutes: " + word);
        }
        final int minutes = Integer.parseUnsignedInt(word, 1, colon, 10) * MINUTES + Integer.parseUnsignedInt(word,
                colon + 1, word.length(), 10);
        return sign(word) * minutes;
    }

    /** How many degrees north or east a word with hundredths of a minute says. */
    double degrees(final String word) {
        final int point = word.indexOf('.');
        if (point != word.length() - 3) {
            throw new IllegalArgumentException("not degrees, minutes and hundredths: " + word);
        }
        final int whole = Math.abs(minutes(word.substring(0, point)));
        return sign(word) * (whole * PARTS + Integer.parseUnsignedInt(word, point + 1, word.length(), 10))
                / (double) (MINUTES * PARTS);
    }

    private int sign(final String word) {
        return switch (word.charAt(0)) {
            case 'N', 'E' -> 1;
            case 'S', 'W' -> -1;
            default -> throw new IllegalArgumentException("neither north, south, east nor west: " + word);
        };
    }

    private String whole(final int minutes, final char more, final char less) {
        final int all = Math.abs(minutes);
        return (minutes < 0 ? less : more) + String.format(Locale.ROOT, "%d:%02d", all / MINUTES, all % MINUTES);
    }

    private String fine(final double degrees, final char more, final char less) {
        final int all = (int) Math.round(Math.abs(degrees) * MINUTES * PARTS);
        final char letter = degrees < 0 && all > 0 ? less : more;
        return letter + String.format(Locale.ROOT, "%d:%02d.%02d", all / (MINUTES * PARTS), all / PARTS % MINUTES, all
                % PARTS);
    }
}
