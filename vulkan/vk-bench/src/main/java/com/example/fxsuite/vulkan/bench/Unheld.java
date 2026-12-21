package com.example.fxsuite.vulkan.bench;

/** A run whose steps are taken on the picture's own thread, between pictures, or in a film: never stepped while read. */
record Unheld() implements Held {

    @Override
    public void held() {
        // nothing steps it while it is read
    }

    @Override
    public void let() {
        // nothing waits for it
    }
}
