package com.example.fxsuite.texture.touch;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.touch.Line;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Contacts;

import java.util.ArrayList;
import java.util.List;

/** How tracks hold, and what only slides, each as a share of what a road tyre holds on dry asphalt. */
record OnTheRest() {

    private static final String EYE = "by eye";

    List<Line> lines() {
        final List<Line> lines = new ArrayList<>(tracks());
        lines.addAll(steel());
        lines.addAll(sliders());
        lines.addAll(skis());
        return lines;
    }

    private List<Line> tracks() {
        return new Written(new Contacts.Track()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.85, 0.05, 0.85, 0.05, 0.040, 0)
                .on(new Materials.Ice(), 0.12, 0.04, 0.70, 0.02, 0.040, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Ground(), 0.95, 0.10, 0.90, 0.02, 0.050, 0.02)
                .on(new Materials.Sand(), 0.70, 0.20, 0.95, 0.02, 0.080, 0.25)
                .on(new Materials.Mud(), 0.55, 0.20, 0.90, 0.05, 0.100, 0.90)
                .on(new Materials.Snow(), 0.55, 0.15, 0.90, 0.03, 0.060, 0.10)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.60, 0.05, 0.80, 0.05, 0.040, 0)
                .on(new Materials.Ice(), 0.07, 0.04, 0.70, 0.02, 0.040, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Ground(), 0.70, 0.13, 0.88, 0.04, 0.070, 0.15)
                .on(new Materials.Mud(), 0.45, 0.22, 0.90, 0.06, 0.120, 1.10)
                .on(new Materials.Snow(), 0.45, 0.15, 0.90, 0.03, 0.070, 0.25)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.12, 0.04, 0.70, 0.02, 0.040, 0)
                .on(new Materials.Liquid(), 0.05, 0.04, 0.70, 0.02, 0.040, 0)
                .in(new Conditions.Covered(), EYE)
                .on(new Materials.Matter(), 0.55, 0.12, 0.85, 0.03, 0.060, 0.05)
                .on(new Materials.Ice(), 0.07, 0.04, 0.70, 0.02, 0.040, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Mud(), 0.35, 0.22, 0.90, 0.06, 0.140, 1.20)
                .on(new Materials.Snow(), 0.40, 0.18, 0.92, 0.03, 0.090, 0.40).lines();
    }

    /** A steel track where it differs: its bars slide on what is hard, and bite into ice. */
    private List<Line> steel() {
        return new Written(new Contacts.SteelTrack()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.55, 0.04, 0.80, 0.02, 0.050, 0)
                .on(new Materials.Ice(), 0.25, 0.05, 0.80, 0.02, 0.050, 0)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.45, 0.04, 0.80, 0.02, 0.050, 0)
                .on(new Materials.Ice(), 0.15, 0.05, 0.80, 0.02, 0.050, 0)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.25, 0.05, 0.80, 0.02, 0.050, 0).lines();
    }

    private List<Line> sliders() {
        return new Written(new Contacts.Slider()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.55, 0.85, 0)
                .on(new Materials.Ice(), 0.10, 0.80, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Ground(), 0.65, 0.90, 0.10)
                .on(new Materials.Mud(), 0.35, 0.90, 1.00)
                .on(new Materials.Snow(), 0.20, 0.85, 0.50)
                .in(new Conditions.Slick(), EYE)
                .on(new Materials.Matter(), 0.40, 0.85, 0)
                .on(new Materials.Ice(), 0.06, 0.80, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Mud(), 0.30, 0.90, 1.20)
                .on(new Materials.Snow(), 0.15, 0.85, 0.70)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.10, 0.80, 0)
                .on(new Materials.Liquid(), 0.05, 0.80, 0)
                .in(new Conditions.Covered(), EYE)
                .on(new Materials.Matter(), 0.45, 0.90, 0.10)
                .on(new Materials.Ice(), 0.06, 0.80, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Mud(), 0.30, 0.90, 1.20)
                .on(new Materials.Snow(), 0.20, 0.90, 0.80).lines();
    }

    private List<Line> skis() {
        return new Written(new Contacts.Ski()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Snow(), 0.05, 0.90, 0.10)
                .on(new Materials.Ice(), 0.03, 0.90, 0)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Ice(), 0.02, 0.90, 0)
                .on(new Materials.Snow(), 0.05, 0.90, 0.15)
                .in(new Conditions.Loose(), EYE)
                .on(new Materials.Ice(), 0.03, 0.90, 0)
                .on(new Materials.Snow(), 0.05, 0.90, 0.40)
                .in(new Conditions.Flooded(), EYE)
                .on(new Materials.Ice(), 0.02, 0.90, 0)
                .on(new Materials.Snow(), 0.05, 0.90, 0.60)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.03, 0.90, 0).lines();
    }
}
