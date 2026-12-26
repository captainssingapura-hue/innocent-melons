package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;

/**
 * What a run puts on the card of its own, for as long as the card is open: put on as this is made, and taken off as
 * it is closed, which is before the card is, since it is opened after it.
 */
record Carded(Roaming roaming) implements AutoCloseable {

    Carded(final Roaming roaming, final Card card, final Laid laid) {
        this(roaming);
        roaming.carded(card, laid);
    }

    @Override
    public void close() {
        roaming.uncarded();
    }
}
