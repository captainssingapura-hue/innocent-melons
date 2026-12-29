package com.example.fxsuite.texture.touch;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.touch.Line;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Contacts;

import java.util.ArrayList;
import java.util.List;

/** How feet hold, each as a share of what a shoe holds on dry asphalt. */
record OnFeet() {

    private static final String EYE = "by eye";

    List<Line> lines() {
        final List<Line> lines = new ArrayList<>(any());
        lines.addAll(paw());
        lines.addAll(metal());
        return lines;
    }

    private List<Line> any() {
        return new Written(new Contacts.Foot()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 1.00, 0.80, 0)
                .on(new Materials.Metal(), 0.80, 0.80, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Ground(), 0.90, 0.85, 0.10)
                .on(new Materials.Gravel(), 0.75, 0.90, 0.20)
                .on(new Materials.DolomiteScree(), 0.75, 0.90, 0.20)
                .on(new Materials.Sand(), 0.70, 0.95, 0.80)
                .on(new Materials.Mud(), 0.40, 0.80, 2.00)
                .on(new Materials.Snow(), 0.45, 0.85, 2.00)
                .on(new Materials.Ice(), 0.12, 0.60, 0)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.70, 0.75, 0)
                .on(new Materials.Ice(), 0.07, 0.60, 0)
                .on(new Materials.Metal(), 0.45, 0.70, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Ground(), 0.60, 0.80, 0.30)
                .on(new Materials.Mud(), 0.30, 0.80, 2.50)
                .on(new Materials.Snow(), 0.40, 0.85, 3.00)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.12, 0.60, 0)
                .on(new Materials.Liquid(), 0.05, 0.60, 0)
                .in(new Conditions.Loose(), EYE)
                .on(new Materials.Matter(), 0.65, 0.85, 0.10)
                .on(new Materials.Ice(), 0.12, 0.60, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Mud(), 0.38, 0.80, 2.00)
                .on(new Materials.Snow(), 0.40, 0.85, 3.00)
                .in(new Conditions.Flooded(), EYE)
                .on(new Materials.Matter(), 0.45, 0.75, 0)
                .on(new Materials.Ice(), 0.06, 0.60, 0)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .on(new Materials.Ground(), 0.40, 0.80, 0.80)
                .on(new Materials.Mud(), 0.25, 0.80, 3.00)
                .on(new Materials.Snow(), 0.30, 0.85, 4.00).lines();
    }

    private List<Line> paw() {
        return new Written(new Contacts.Paw()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Ice(), 0.18, 0.65, 0)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.18, 0.65, 0).lines();
    }

    private List<Line> metal() {
        return new Written(new Contacts.MetalFoot()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.70, 0.80, 0)
                .on(new Materials.Metal(), 0.45, 0.75, 0)
                .on(new Materials.Ice(), 0.08, 0.60, 0)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.50, 0.75, 0)
                .on(new Materials.Ice(), 0.05, 0.60, 0)
                .on(new Materials.Metal(), 0.25, 0.70, 0)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.08, 0.60, 0)
                .in(new Conditions.Loose(), EYE)
                .on(new Materials.Matter(), 0.55, 0.85, 0.10)
                .on(new Materials.Ice(), 0.08, 0.60, 0)
                .on(new Materials.Metal(), 0.40, 0.80, 0.10)
                .on(new Materials.Mud(), 0.38, 0.80, 2.00)
                .on(new Materials.Snow(), 0.40, 0.85, 3.00)
                .on(new Materials.Liquid(), 0.05, 1.00, 100)
                .in(new Conditions.Flooded(), EYE)
                .on(new Materials.Ice(), 0.04, 0.60, 0)
                .on(new Materials.Metal(), 0.25, 0.70, 0).lines();
    }
}
