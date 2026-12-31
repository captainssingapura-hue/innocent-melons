package com.example.fxsuite.vulkan.shade;

import com.example.fxsuite.vulkan.layout.Layout;

import java.util.List;

/**
 * The rule a card bends a mesh by, as a shader: what {@link com.example.fxsuite.vulkan.form.Bending} does in Java,
 * done for each point on the card. A point is moved, and its facing turned, by each bone it follows as much as it
 * follows it; all else a point says is as it was sent. It reads the mesh as sent, each point's bones and shares
 * ({@code Bending.followed}), and a pose as rows ({@code Bending.rows}), and writes the points drawn.
 *
 * @param points how a point of the meshes it bends is laid out
 */
public record Posing(Layout points) {

    private static final String POINT = "point";
    private static final String FACING = "facing";
    /** How many points it is run for at once: what whoever runs it shares them out by. */
    private static final int TOGETHER = 64;

    /** The shader. */
    public Shader rule() {
        final int each = points.packedBytes() / Float.BYTES;
        final int point = points.packedAt(POINT) / Float.BYTES;
        final int facing = points.packedAt(FACING) / Float.BYTES;
        return new Shader(Stage.COMPUTE, String.join("\n", List.of(
                "#version 450",
                "layout(local_size_x = " + TOGETHER + ") in;",
                "layout(std430, set = 0, binding = 0) readonly buffer Sent { float sent[]; };",
                "layout(std430, set = 0, binding = 1) readonly buffer Followed { float followed[]; };",
                "layout(std430, set = 0, binding = 2) readonly buffer Pose { float rows[]; };",
                "layout(std430, set = 0, binding = 3) writeonly buffer Bent { float bent[]; };",
                "layout(push_constant) uniform Pushed { uint many; } pushed;",
                "void main() {",
                "    uint which = gl_GlobalInvocationID.x;",
                "    if (which >= pushed.many) {",
                "        return;",
                "    }",
                "    uint at = which * " + each + "u;",
                "    vec3 was = vec3(sent[at + " + point + "u], sent[at + " + (point + 1) + "u], sent[at + "
                        + (point + 2) + "u]);",
                "    vec3 faced = vec3(sent[at + " + facing + "u], sent[at + " + (facing + 1) + "u], sent[at + "
                        + (facing + 2) + "u]);",
                "    vec3 moved = vec3(0.0);",
                "    vec3 turned = vec3(0.0);",
                "    for (uint one = 0u; one < 4u; one++) {",
                "        float much = followed[which * 8u + 4u + one];",
                "        if (much == 0.0) {",
                "            continue;",
                "        }",
                "        uint bone = uint(followed[which * 8u + one]) * 12u;",
                "        for (uint way = 0u; way < 3u; way++) {",
                "            uint row = bone + way * 4u;",
                "            vec3 across = vec3(rows[row], rows[row + 1u], rows[row + 2u]);",
                "            moved[way] += much * (dot(across, was) + rows[row + 3u]);",
                "            turned[way] += much * dot(across, faced);",
                "        }",
                "    }",
                "    for (uint number = 0u; number < " + each + "u; number++) {",
                "        bent[at + number] = sent[at + number];",
                "    }",
                "    float long_ = length(turned);",
                "    vec3 faces = long_ > 0.0 ? turned / long_ : vec3(0.0);",
                "    for (uint way = 0u; way < 3u; way++) {",
                "        bent[at + " + point + "u + way] = moved[way];",
                "        bent[at + " + facing + "u + way] = faces[way];",
                "    }",
                "}")) + "\n");
    }
}
