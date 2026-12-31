package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Source;

import java.util.List;
import java.util.Optional;

/**
 * What a walk moves, made for each run: told its steps by {@code source}, kept by {@code keeping} where there is
 * one, its steps moving {@code skies}' clock on; and the keys it answers to, as the walk's JavaFX window says them.
 */
public interface Roamer {

    /** What moves, for a run told by {@code source}. */
    Roaming roaming(Source source, Optional<Keeping> keeping, Skies skies);

    /**
     * The same for a run of its own to be played again while another stands still, with its own choices to begin with.
     * Itself, of most, who keep nothing from run to run.
     */
    default Roamer again() {
        return this;
    }

    /**
     * All that one run and another have in common, and either changes, set aside and put as it is when the first
     * begins: another can be gone through from its beginning. What this gives puts it back as it was, that one over.
     */
    default Runnable aside() {
        return () -> { };
    }

    /** The keys and the mouse, line by line, as the window beside the card's says them. */
    List<String> keys();

    /** What it offers of itself to be read and set in the walk's console: nothing, of most. */
    default Panel panel() {
        return new Panel();
    }
}
