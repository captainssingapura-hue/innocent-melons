package com.example.fxsuite.vulkan.device;

import java.util.Optional;

/**
 * What the looks of a frame read besides what the frame tells them: the picture of depths they look things up in;
 * what stands in the frame, for a look that asks rays; and the lights they are lit by, where they are lit by any
 * ({@code lit}), which are read only by a look built to be lit by them. The pictures things wear are one list for every
 * frame ({@link Prints}), and nothing a frame says. And what was drawn of the frame before, for a look that reads what
 * is behind it ({@code past}).
 */
record Read(Depths depths, Optional<Standing> standing, Lamps lamps, boolean lit, Past past) {

    Read looking(final Depths looked) {
        return new Read(looked, standing, lamps, lit, past);
    }

    Read asking(final Standing stood) {
        return new Read(depths, Optional.of(stood), lamps, lit, past);
    }

    /** The same, lit by {@code by} where there are any; else by none. */
    Read lit(final Optional<Lamps> by) {
        return by.map(those -> new Read(depths, standing, those, true, past)).orElse(this);
    }
    /** The same, what is behind read from {@code drawn}: what was drawn of the frame before. */
    Read behind(final Past drawn) {
        return new Read(depths, standing, lamps, lit, drawn);
    }
}
