package com.example.fxsuite.vulkan.bench.film;

/** Where a film is seen from, all through it. */
public interface Aim {

    /** Its pieces, in a film {@code seconds} long. */
    Cuts cuts(double seconds);
}
