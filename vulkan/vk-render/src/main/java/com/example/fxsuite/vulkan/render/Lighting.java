package com.example.fxsuite.vulkan.render;

/**
 * The ways lights said by things light what is near them, where brightness is true; with it as it always was, what
 * glows only glows. Each gives a point what the lights near it give it, added to what the sun, the moon and the sky
 * give; so the way may be changed from one frame to the next with nothing built anew. More ways may be added here.
 */
public enum Lighting {

    /** None: what glows only glows, and lights nothing. As it always was. */
    GLOW("Glow alone"),

    /**
     * Each point by the lights nearest it, each worked out whole, with nothing left to chance: nothing flickers and
     * nothing needs smoothing. Where rays are asked, the strongest asked whether anything stands between. The way
     * for a picture made live.
     */
    NEAREST("The nearest"),

    /**
     * By rays, a spot on a light or two picked by chance at each point and asked whether anything stands between:
     * speckled made once, right made many times over and gathered, so shadows fall softly from a light as wide as
     * a sign. The way for a film; only for a card that answers rays.
     */
    RAYS("By rays");

    private final String said;

    Lighting(final String said) {
        this.said = said;
    }

    /** The way, in a few words, for whoever chooses between them. */
    public String said() {
        return said;
    }
}
