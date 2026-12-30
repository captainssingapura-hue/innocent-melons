package com.example.fxsuite.vulkan.bench.film;

import java.util.Locale;

/** Ready-made lists of shots, for a film of a take to be made without writing one. */
public enum Angles {

    /** As whoever played it saw it. */
    PLAYED("As it was played"),
    /** Slowly round it. */
    ROUND("Slowly round it"),
    /** Level with it, to its right. */
    BESIDE("Beside it"),
    /** Looked back at from ahead of it. */
    AHEAD("From ahead, looking back"),
    /** One after another of these, some seconds of each. */
    CHANGING("Changing every few seconds");

    /** How long one lasts where they change, cut from one to the next, at most and at least, in seconds. */
    private static final double LONGEST = 8;
    private static final double SHORTEST = 2.5;

    private final String called;

    Angles(final String called) {
        this.called = called;
    }

    /** What it is called. */
    @Override
    public String toString() {
        return called;
    }

    /** The shots of a film {@code seconds} long, from about {@code away} metres off, seeing {@code field} degrees. */
    Shots shots(final double seconds, final double away, final double field) {
        final StringBuilder said = new StringBuilder("shots 1\n");
        if (this != CHANGING) {
            return new Shots(said.append(line(0, away, field)).toString());
        }
        final Angles[] each = {PLAYED, BESIDE, ROUND, AHEAD};
        // a short film has some of each
        final double lasts = Math.clamp(seconds / each.length, SHORTEST, LONGEST);
        for (int shot = 0; shot == 0 || shot * lasts < seconds - lasts / 2; shot++) {
            said.append(each[shot % each.length].line(shot * lasts, away, field)).append('\n');
        }
        return new Shots(said.toString());
    }

    private String line(final double from, final double away, final double field) {
        final String seen = this == PLAYED ? "" : String.format(Locale.ROOT, " fov=%.4f", field);
        return String.format(Locale.ROOT, "%.1f ", from) + switch (this) {
            case PLAYED, CHANGING -> "as played";
            case ROUND -> String.format(Locale.ROOT, "orbit distance=%.1f height=%.1f speed=12", away, away / 4);
            case BESIDE -> String.format(Locale.ROOT, "beside offset=%.1f,%.1f,%.1f", away, away / 8, away / 5);
            case AHEAD -> String.format(Locale.ROOT, "beside offset=%.1f,%.1f,%.1f", away / 3, away / 5, away);
        } + seen;
    }
}
