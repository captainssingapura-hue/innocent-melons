package melons.innocent.grounds.works.under;

/** A groundwork of any kind as it is written down: which kind is the first thing said of it. */
public record SupportingText() {

    public Supporting read(final String text) {
        final String first = text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nothing is written")).trim();
        return first.startsWith("bridge ") ? new BridgeText().read(text) : new EarthworkText().read(text);
    }

    /** {@code work} as it is written, {@code said} of it first. */
    public String text(final Supporting work, final String said) {
        return switch (work) {
            case Earthwork earthwork -> new EarthworkText().text(earthwork, said);
            case Bridge bridge -> new BridgeText().text(bridge, said);
        };
    }
}
