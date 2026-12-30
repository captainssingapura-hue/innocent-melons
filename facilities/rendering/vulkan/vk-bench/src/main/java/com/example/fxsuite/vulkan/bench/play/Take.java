package com.example.fxsuite.vulkan.bench.play;

import java.nio.file.Path;

/**
 * A stretch of a run, kept in a file of its own with all of the run before it: a run is played again only from its
 * beginning, so what is before the stretch is gone through first.
 *
 * @param file  where it is kept
 * @param about what the run was of, as whoever kept it says: a take is played again only in the same
 * @param from  the step after which it begins
 * @param to    its last step
 */
public record Take(Path file, String about, long from, long to) {

    public Take {
        if (from < 0 || to <= from) {
            throw new IllegalArgumentException("a take ends after it begins: " + from + ", " + to);
        }
    }

    /** What it is called: its file's name, without its ending. */
    public String name() {
        final String name = file.getFileName().toString();
        final int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    /** Where how a film is cut of it is kept: beside it, called as it is. */
    public Path edit() {
        return file.resolveSibling(name() + ".edit");
    }

    /** How many steps long it is. */
    public long steps() {
        return to - from;
    }
}
