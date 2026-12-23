package com.example.fxsuite.vulkan.device;

import java.util.Optional;

/**
 * What the looks of a frame read besides what the frame tells them: the picture of depths they look things up in;
 * what stands in the frame, for a look that asks rays; and the lights they are lit by, where they are lit by any
 * ({@code lit}), which are read only by a look built to be lit by them; and the stack of pictures things wear, for a
 * look that reads pictures.
 */
record Read(Depths depths, Optional<Standing> standing, Lamps lamps, boolean lit, Pictures pictures) {

    Read looking(final Depths looked) {
        return new Read(looked, standing, lamps, lit, pictures);
    }

    Read asking(final Standing stood) {
        return new Read(depths, Optional.of(stood), lamps, lit, pictures);
    }

    /** The same, lit by {@code by} where there are any; else by none. */
    Read lit(final Optional<Lamps> by) {
        return by.map(those -> new Read(depths, standing, those, true, pictures)).orElse(this);
    }

    /** The same, its looks reading {@code worn} where there is any; else what they would have read. */
    Read pictured(final Optional<Pictures> worn) {
        return worn.map(those -> new Read(depths, standing, lamps, lit, those)).orElse(this);
    }
}
