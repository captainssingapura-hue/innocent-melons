package com.example.fxsuite.vulkan.bench.subject;

/**
 * A figure on its feet with each leg reaching for where its foot is: how its legs are held, how its soles are
 * laid, and how far the whole of it has come down from standing straight for its legs to reach, at its own size.
 *
 * @param legs  how each leg is held
 * @param soles how each sole is laid on its ground
 * @param sunk  how far its hips are below where they are standing straight
 */
record Reached(Legs legs, Soles soles, double sunk) {
}
