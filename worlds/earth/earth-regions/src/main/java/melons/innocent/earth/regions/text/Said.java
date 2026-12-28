package melons.innocent.earth.regions.text;

/** What a line says, taken apart from its beginning on. */
final class Said {

    private String rest;

    Said(final String line) {
        rest = line;
    }

    /** What stands before {@code mark}, which has to be there and is passed. */
    String until(final String mark) {
        final int at = rest.indexOf(mark);
        if (at < 0) {
            throw new IllegalArgumentException("no \"" + mark.strip() + "\" in \"" + rest + '"');
        }
        final String before = rest.substring(0, at);
        rest = rest.substring(at + mark.length());
        return before;
    }

    /** The same, passed {@code first}, which has to begin what is left. */
    String between(final String first, final String mark) {
        if (!rest.startsWith(first)) {
            throw new IllegalArgumentException("no \"" + first.strip() + "\" before \"" + rest + '"');
        }
        rest = rest.substring(first.length());
        return until(mark);
    }

    /** All that is left. */
    String rest() {
        return rest;
    }
}
