package com.example.fxsuite.vulkan.shade;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The fragment shader's lines that work out what the lights near a point give it, for a look built to draw with them:
 * the point's cell found where the lights are laid out ({@link Lamping}), and each light of its list asked. As the
 * frame says, either each is worked out whole by what {@link Lamp#gives} says, and the strongest asked by one ray
 * whether anything stands between, where rays are asked; or, by chance, a spot on a light or two, the brighter and
 * nearer the likelier, each asked by a ray, the chance a number worked out from the picture's number, which time of
 * so many it is being made, and the pixel, and never from a clock. What they give is left in two names, a white
 * surface's light and what comes toward the eye as a mirror would send it, as {@link Lit#lamped} reads them.
 *
 * @param laid      the layouts the look is laid out by: whether it may ask rays
 * @param tightness how tight the surface's shine is, as {@link com.example.fxsuite.vulkan.term.Surface} says
 * @param lit       the lighting, for the names it reads
 * @param faces     what the shader calls the way the surface faces at the point ({@link Lit#faces})
 */
public record Lamplit(Laid laid, double tightness, Lit lit, String faces) {

    /** Where the lights are, as the shader declares them. */
    static final String LAMPS = "lamps";
    /** How many times a spot is picked on a light, for each time a picture is made, where lights are found by rays. */
    private static final int PICKED = 2;

    /** The lines, which leave the light in {@link Lit#lamped} and {@link Lit#lampShine}. */
    public List<String> lines() {
        final int kept = new Lamping(List.of()).kept();
        final List<String> lines = new ArrayList<>(List.of(
                "vec3 " + lit.lamped() + " = vec3(0.0);",
                "vec3 " + lit.lampShine() + " = vec3(0.0);",
                "vec4 lampGrid = " + LAMPS + "[0];",
                "vec4 lampSizes = " + LAMPS + "[1];",
                "vec3 lampAt = from + frame.eye;",
                "vec3 lampNormal = normalize(" + faces + ");",
                "vec3 lampEye = normalize(-from);",
                "ivec2 lampCell = ivec2(floor((lampAt.xz - lampGrid.xy) / max(lampGrid.z, 1.0)));",
                "if (frame.lamps.x > 0.5 && lampSizes.y > 0.5 && lampCell.x >= 0 && lampCell.y >= 0"
                        + " && lampCell.x < int(lampGrid.w) && lampCell.y < int(lampSizes.x)) {",
                "    int lampList = int(lampSizes.z) + (lampCell.y * int(lampGrid.w) + lampCell.x) * "
                        + kept / 4 + ";",
                "    float lampGives[" + kept + "];",
                "    vec3 lampWay[" + kept + "];",
                "    vec3 lampColour[" + kept + "];",
                "    float lampWeight = 0.0;",
                "    int lampStrongest = -1;",
                "    float lampMost = 0.0;"));
        lines.addAll(weighed(kept));
        lines.addAll(nearest(kept));
        lines.addAll(chanced(kept));
        lines.add("}");
        return lines;
    }

    /**
     * The lines that work out how much of a point's view an oblong light fills, by its cosine: the oblong cut where it
     * goes behind the surface, and the vector its edges sweep, as {@link Lamp#gives} does.
     */
    private List<String> oblong() {
        return List.of(
                "            vec3 corner[4] = vec3[4](lampM.xyz - lampA.xyz - lampB - lampAt, lampM.xyz + lampA.xyz"
                        + " - lampB - lampAt, lampM.xyz + lampA.xyz + lampB - lampAt, lampM.xyz - lampA.xyz + lampB"
                        + " - lampAt);",
                "            vec3 cut[5];",
                "            int cuts = 0;",
                "            for (int e = 0; e < 4; e++) {",
                "                float high = dot(corner[e], lampNormal);",
                "                float next = dot(corner[(e + 1) % 4], lampNormal);",
                "                if (high > 0.0) {",
                "                    cut[cuts++] = corner[e];",
                "                }",
                "                if ((high > 0.0) != (next > 0.0)) {",
                "                    cut[cuts++] = mix(corner[e], corner[(e + 1) % 4], high / (high - next));",
                "                }",
                "            }",
                "            vec3 swept = vec3(0.0);",
                "            for (int e = 0; e < cuts; e++) {",
                "                vec3 p0 = normalize(cut[e]);",
                "                vec3 p1 = normalize(cut[(e + 1) % cuts]);",
                "                float turned = acos(clamp(dot(p0, p1), -0.9999, 0.9999));",
                "                swept += cross(p0, p1) * (turned / sin(turned));",
                "            }",
                "            filled = cuts < 3 ? 0.0 : abs(dot(swept, lampNormal)) / 6.28318531;");
    }

    /**
     * Each light of the point's list worked out whole, as {@link Lamp#gives} does: what it gives, its way, its
     * colour; and which gives the most, and how much they give in all, as an eye takes it.
     */
    private List<String> weighed(final int kept) {
        final List<String> lines = new ArrayList<>(List.of(
                "    for (int k = 0; k < " + kept + "; k++) {",
                "        lampGives[k] = 0.0;",
                "        lampWay[k] = vec3(0.0, 1.0, 0.0);",
                "        lampColour[k] = vec3(0.0);",
                "        int one = int(" + LAMPS + "[lampList + k / 4][k % 4]);",
                "        if (one < 0) {",
                "            continue;",
                "        }",
                "        vec4 lampM = " + LAMPS + "[2 + 4 * one];",
                "        vec4 lampA = " + LAMPS + "[3 + 4 * one];",
                "        vec3 lampB = " + LAMPS + "[4 + 4 * one].xyz;",
                "        lampColour[k] = " + LAMPS + "[5 + 4 * one].rgb;",
                "        vec3 toward = lampM.xyz - lampAt;",
                "        float far = max(length(toward), 0.01);",
                "        lampWay[k] = toward / far;",
                "        float kept = clamp(1.0 - pow(far / lampA.w, 4.0), 0.0, 1.0);",
                "        float filled = 0.0;",
                "        if (lampM.w > 0.5) {",
                "            filled = max(dot(lampNormal, lampWay[k]), 0.0) * 10000.0 / (far * far) / 3.14159265;",
                "        } else if (dot(toward, normalize(cross(lampA.xyz, lampB))) < 0.0) {"));
        lines.addAll(oblong());
        lines.addAll(List.of(
                "        }",
                "        lampGives[k] = filled * kept * kept;",
                "        float lampSays = lampGives[k] * dot(lampColour[k], vec3(0.2126, 0.7152, 0.0722));",
                "        lampWeight += lampSays;",
                "        if (lampSays > lampMost) {",
                "            lampMost = lampSays;",
                "            lampStrongest = k;",
                "        }",
                "    }"));
        return lines;
    }

    /** What the nearest lights give, each whole, the strongest asked whether anything stands between. */
    private List<String> nearest(final int kept) {
        final List<String> lines = new ArrayList<>(List.of(
                "    if (frame.lamps.x < 1.5) {",
                "        for (int k = 0; k < " + kept + "; k++) {",
                "            vec3 given = lampColour[k] * lampGives[k];",
                "            " + lit.lamped() + " += given;",
                "            " + lit.lampShine() + " += given * " + shine("lampWay[k]") + ";",
                "        }"));
        if (laid.rays()) {
            lines.addAll(List.of(
                    "        if (lampStrongest >= 0 && frame.rays.y > 0.0) {",
                    "            int one = int(" + LAMPS + "[lampList + lampStrongest / 4][lampStrongest % 4]);",
                    "            vec3 toward = " + LAMPS + "[2 + 4 * one].xyz - lampAt;",
                    "            float far = length(toward);",
                    "            rayQueryEXT lampHidden;",
                    "            rayQueryInitializeEXT(lampHidden, standing, gl_RayFlagsTerminateOnFirstHitEXT"
                            + " | gl_RayFlagsOpaqueEXT, 0xFF, from + lampNormal * frame.rays.x, 0.0,"
                            + " toward / far, max(far * 0.98 - 10.0, 0.0));",
                    "            while (rayQueryProceedEXT(lampHidden)) {",
                    "            }",
                    "            if (rayQueryGetIntersectionTypeEXT(lampHidden, true)"
                            + " != gl_RayQueryCommittedIntersectionNoneEXT) {",
                    "                vec3 given = lampColour[lampStrongest] * lampGives[lampStrongest];",
                    "                " + lit.lamped() + " -= given;",
                    "                " + lit.lampShine() + " -= given * " + shine("lampWay[lampStrongest]") + ";",
                    "            }",
                    "        }"));
        }
        lines.add("    }");
        return lines;
    }

    /**
     * What lights give found by chance, for a film: a light picked by how much it gives as worked out whole, a spot on
     * it picked evenly, and what reaches the point from there, as it would be on the whole over every pick.
     */
    private List<String> chanced(final int kept) {
        final List<String> lines = new ArrayList<>(List.of(
                "    else if (lampWeight > 0.0) {",
                "        uint lampChance = uint(gl_FragCoord.x) * 1973u + uint(gl_FragCoord.y) * 9277u"
                        + " + uint(frame.lamps.z) * 26699u + uint(frame.lamps.y) * 7919u;",
                "        for (int picked = 0; picked < " + PICKED + "; picked++) {",
                "            float chances[3];",
                "            for (int c = 0; c < 3; c++) {",
                "                lampChance = lampChance * 747796405u + 2891336453u;",
                "                uint word = ((lampChance >> ((lampChance >> 28u) + 4u)) ^ lampChance) * 277803737u;",
                "                chances[c] = float((word >> 22u) ^ word) / 4294967296.0;",
                "            }",
                "            float sought = chances[0] * lampWeight;",
                "            int k = 0;",
                "            float share = 0.0;",
                "            for (int j = 0; j < " + kept + "; j++) {",
                "                float says = lampGives[j] * dot(lampColour[j], vec3(0.2126, 0.7152, 0.0722));",
                "                if (says > 0.0) {",
                "                    k = j;",
                "                    share = says;",
                "                    if (sought < says) {",
                "                        break;",
                "                    }",
                "                    sought -= says;",
                "                }",
                "            }"));
        lines.addAll(reaching());
        return lines;
    }

    /** What reaches the point from a spot picked on the light picked, as it would be over every pick. */
    private List<String> reaching() {
        final List<String> lines = new ArrayList<>(List.of(
                "            int one = int(" + LAMPS + "[lampList + k / 4][k % 4]);",
                "            vec4 lampM = " + LAMPS + "[2 + 4 * one];",
                "            vec3 lampA = " + LAMPS + "[3 + 4 * one].xyz;",
                "            vec3 lampB = " + LAMPS + "[4 + 4 * one].xyz;",
                "            float lampReach = " + LAMPS + "[3 + 4 * one].w;",
                "            vec3 spot = lampM.w > 0.5 ? lampM.xyz : lampM.xyz + lampA * (2.0 * chances[1] - 1.0)"
                        + " + lampB * (2.0 * chances[2] - 1.0);",
                "            vec3 toward = spot - lampAt;",
                "            float far = max(length(toward), 0.01);",
                "            vec3 way = toward / far;",
                "            float square = max(dot(lampNormal, way), 0.0);",
                "            float facing = lampM.w > 0.5 ? 1.0 : max(-dot(normalize(cross(lampA, lampB)), way), 0.0);",
                "            float big = lampM.w > 0.5 ? 10000.0 : 4.0 * length(cross(lampA, lampB));",
                "            float middle = length(lampM.xyz - lampAt);",
                "            float eased = clamp(1.0 - pow(middle / lampReach, 4.0), 0.0, 1.0);",
                "            float reaches = square * facing;"));
        if (laid.rays()) {
            lines.addAll(List.of(
                    "            if (reaches > 0.0 && frame.rays.y > 0.0) {",
                    "                rayQueryEXT lampHidden;",
                    "                rayQueryInitializeEXT(lampHidden, standing, gl_RayFlagsTerminateOnFirstHitEXT"
                            + " | gl_RayFlagsOpaqueEXT, 0xFF, from + lampNormal * frame.rays.x, 0.0,"
                            + " way, max(far * 0.98 - 10.0, 0.0));",
                    "                while (rayQueryProceedEXT(lampHidden)) {",
                    "                }",
                    "                reaches = rayQueryGetIntersectionTypeEXT(lampHidden, true)"
                            + " == gl_RayQueryCommittedIntersectionNoneEXT ? reaches : 0.0;",
                    "            }"));
        }
        lines.addAll(List.of(
                "            vec3 given = lampColour[k] * (big * reaches * eased * eased / (3.14159265 * far * far))"
                        + " * lampWeight / max(share, 1e-30) / " + PICKED + ".0;",
                "            " + lit.lamped() + " += given;",
                "            " + lit.lampShine() + " += given * " + shine("way") + ";",
                "        }",
                "    }"));
        return lines;
    }

    /** How much of a light from {@code way} the surface's shine sends toward the eye, as its sun's glint does. */
    private String shine(final String way) {
        return "pow(max(dot(reflect(-" + way + ", lampNormal), lampEye), 0.0), "
                + String.format(Locale.ROOT, "%.6f", tightness) + ")";
    }
}
