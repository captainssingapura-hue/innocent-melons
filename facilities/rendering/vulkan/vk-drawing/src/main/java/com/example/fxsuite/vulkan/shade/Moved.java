package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.term.Slid;
import com.example.fxsuite.vulkan.term.Writing;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where a shader for each point takes a mesh's point to be: where the mesh has it; or, by a rule, slid between that and
 * the height it has on a plainer form, by where it is from the eye at the height that is its own. Written once, so that
 * whatever places the points of one thing, in a frame or in the sun's own picture of it, places them alike.
 */
record Moved(Optional<Sliding> by) {

    private static final String PREFIX = "s";

    /** What the point goes by, once {@link #lines} are done. */
    String point() {
        return by.isPresent() ? "slid" : "point";
    }

    /** The lines that work it out: none, for a point that is where the mesh has it. */
    List<String> lines() {
        if (by.isEmpty()) {
            return List.of();
        }
        final Slid given = new Slid();
        final Writing writing = new Writing(PREFIX);
        final String mixed = writing.named(by.get().mixed(given).held(0, 1).node().folded());
        final List<String> lines = new ArrayList<>();
        lines.add("    vec3 " + given.fromName() + " = (draw.placed * (copied * vec4(point, 1.0))).xyz + "
                + given.movedName() + ";");
        writing.lines().forEach(line -> lines.add("    " + line));
        // each end times nothing or one, so a point that has slid the whole way is exactly where it was to come to
        lines.add("    vec3 slid = vec3(point.x, lies * (1.0 - " + mixed + ") + point.y * " + mixed + ", point.z);");
        return lines;
    }
}
