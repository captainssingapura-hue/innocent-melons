package melons.innocent.tenancies.brands;

/** The style a brand's main sign is built in: by the words an override file says it in. */
public enum Style {

    /** A plain painted board, its name in stroke capitals. */
    PLAIN("plain"),
    /** A lit box. */
    LIT_BOX("lit box"),
    /** Letters standing off a plain fascia. */
    STAND_OFF("stand off"),
    /** Letters standing off a slatted fascia. */
    SLATTED("slatted");

    private final String said;

    Style(final String said) {
        this.said = said;
    }

    /** How it is said in a file. */
    public String said() {
        return said;
    }
}
