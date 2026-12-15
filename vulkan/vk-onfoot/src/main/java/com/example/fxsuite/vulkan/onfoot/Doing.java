package com.example.fxsuite.vulkan.onfoot;

/** How a figure a walk engine has charge of is going. */
public enum Doing {
    /** On its jets: the flight moves it, and no walk engine. */
    ON_ITS_JETS,
    /** On its feet, on some surface. */
    ON_ITS_FEET,
    /** In the air with its jets off. */
    FALLING,
    /** Getting up onto something too high to step onto. */
    CLIMBING
}
