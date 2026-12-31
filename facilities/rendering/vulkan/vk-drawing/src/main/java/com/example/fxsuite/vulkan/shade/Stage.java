package com.example.fxsuite.vulkan.shade;

/** Which of a look's two shaders: the one run for each point of a mesh, or the one run for each pixel it covers. */
public enum Stage {
    VERTEX,
    FRAGMENT,
    /** Run for each of a mesh's points, to work them out: no picture is drawn by it. */
    COMPUTE
}
