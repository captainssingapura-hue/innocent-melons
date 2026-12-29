package com.example.fxsuite.texture.touch;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.touch.Line;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Contacts;

import java.util.ArrayList;
import java.util.List;

/**
 * How tyres hold. Five of them in the dry are worked out from the demo the off-road engine is begun from: asphalt,
 * topsoil, turf, gravel and mud. The others are set by eye, about the usual figures; none is checked against a source.
 */
record OnTyres() {

    private static final String DEMO = "the demo the off-road engine is begun from";
    private static final String EYE = "by eye, about the usual figures";

    List<Line> lines() {
        final List<Line> lines = new ArrayList<>();
        lines.addAll(dry());
        lines.addAll(wet());
        lines.addAll(covered());
        lines.addAll(offRoad());
        lines.addAll(winter());
        return lines;
    }

    private Written any() {
        return new Written(new Contacts.Tyre());
    }

    private List<Line> dry() {
        return any().in(new Conditions.Bare(), DEMO)
                .on(new Materials.Matter(), 1.00, 0.08, 0.71, 0.12, 0.012, 0)
                .on(new Materials.Ground(), 0.91, 0.12, 0.71, 0.06, 0.015, 0.02)
                .on(new Materials.Turf(), 0.83, 0.12, 0.71, 0.08, 0.015, 0.02)
                .on(new Materials.FadedTurf(), 0.83, 0.12, 0.71, 0.08, 0.015, 0.02)
                .on(new Materials.DryTurf(), 0.83, 0.12, 0.71, 0.08, 0.015, 0.02)
                .on(new Materials.Gravel(), 0.67, 0.20, 0.71, 0.01, 0.035, 0.05)
                .on(new Materials.DolomiteScree(), 0.67, 0.20, 0.71, 0.01, 0.035, 0.05)
                .on(new Materials.Mud(), 0.25, 0.22, 0.71, 0.20, 0.080, 0.90)
                .in(new Conditions.Bare(), EYE)
                .on(new Materials.Metal(), 0.70, 0.08, 0.75, 0.10, 0.012, 0)
                .on(new Materials.Ice(), 0.10, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Synthetic(), 0.90, 0.08, 0.71, 0.12, 0.012, 0)
                .on(new Materials.Grown(), 0.75, 0.09, 0.75, 0.10, 0.013, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Bedrock(), 0.90, 0.09, 0.75, 0.10, 0.015, 0)
                .on(new Materials.Dolomite(), 0.90, 0.09, 0.75, 0.10, 0.015, 0)
                .on(new Materials.ForestFloor(), 0.65, 0.15, 0.80, 0.06, 0.030, 0.10)
                .on(new Materials.LeafLitter(), 0.65, 0.15, 0.80, 0.06, 0.030, 0.10)
                .on(new Materials.Sand(), 0.55, 0.25, 0.90, 0.03, 0.100, 0.25)
                .on(new Materials.Snow(), 0.30, 0.15, 0.85, 0.05, 0.030, 0.10).lines();
    }

    private List<Line> wet() {
        return any().in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.70, 0.08, 0.65, 0.12, 0.012, 0)
                .on(new Materials.Ice(), 0.06, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Metal(), 0.35, 0.07, 0.65, 0.10, 0.012, 0)
                .on(new Materials.Synthetic(), 0.50, 0.07, 0.65, 0.12, 0.012, 0)
                .on(new Materials.Grown(), 0.40, 0.08, 0.65, 0.10, 0.013, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Ground(), 0.50, 0.15, 0.75, 0.10, 0.030, 0.15)
                .on(new Materials.Turf(), 0.50, 0.13, 0.70, 0.10, 0.025, 0.08)
                .on(new Materials.FadedTurf(), 0.50, 0.13, 0.70, 0.10, 0.025, 0.08)
                .on(new Materials.DryTurf(), 0.50, 0.13, 0.70, 0.10, 0.025, 0.08)
                .on(new Materials.Gravel(), 0.60, 0.20, 0.75, 0.02, 0.038, 0.06)
                .on(new Materials.DolomiteScree(), 0.60, 0.20, 0.75, 0.02, 0.038, 0.06)
                .on(new Materials.Mud(), 0.20, 0.22, 0.75, 0.20, 0.100, 1.10)
                .on(new Materials.Bedrock(), 0.60, 0.09, 0.65, 0.10, 0.015, 0)
                .on(new Materials.Dolomite(), 0.60, 0.09, 0.65, 0.10, 0.015, 0)
                .on(new Materials.ForestFloor(), 0.40, 0.16, 0.80, 0.08, 0.040, 0.20)
                .on(new Materials.LeafLitter(), 0.40, 0.16, 0.80, 0.08, 0.040, 0.20)
                // wet sand packs, and bears better than dry; it is not let hold better
                .on(new Materials.Sand(), 0.55, 0.18, 0.85, 0.05, 0.050, 0.08)
                .on(new Materials.Snow(), 0.22, 0.15, 0.85, 0.05, 0.050, 0.25)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.10, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Liquid(), 0.05, 0.05, 0.60, 0.02, 0.012, 0).lines();
    }

    private List<Line> covered() {
        return any().in(new Conditions.Loose(), EYE)
                .on(new Materials.Matter(), 0.60, 0.15, 0.80, 0.03, 0.025, 0.02)
                .on(new Materials.Ice(), 0.10, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Mud(), 0.25, 0.22, 0.75, 0.20, 0.085, 0.90)
                .on(new Materials.Sand(), 0.50, 0.25, 0.90, 0.03, 0.110, 0.30)
                .on(new Materials.Snow(), 0.28, 0.18, 0.90, 0.05, 0.050, 0.25)
                .in(new Conditions.Flooded(), EYE)
                .on(new Materials.Matter(), 0.45, 0.09, 0.65, 0.12, 0.060, 0)
                .on(new Materials.Ice(), 0.05, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Liquid(), 0.05, 0.20, 1.00, 0, 0.300, 100)
                .on(new Materials.Ground(), 0.35, 0.18, 0.80, 0.12, 0.100, 0.40)
                .on(new Materials.Mud(), 0.15, 0.22, 0.80, 0.20, 0.160, 1.40)
                .on(new Materials.Snow(), 0.15, 0.18, 0.90, 0.05, 0.120, 0.60).lines();
    }

    /** An off-road tyre where it differs: less on what is hard, more in what is soft. */
    private List<Line> offRoad() {
        return new Written(new Contacts.OffRoadTyre()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.90, 0.10, 0.75, 0.12, 0.016, 0)
                .on(new Materials.Ice(), 0.10, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Ground(), 0.95, 0.13, 0.78, 0.05, 0.018, 0.02)
                .on(new Materials.Turf(), 0.88, 0.13, 0.78, 0.06, 0.018, 0.02)
                .on(new Materials.FadedTurf(), 0.88, 0.13, 0.78, 0.06, 0.018, 0.02)
                .on(new Materials.DryTurf(), 0.88, 0.13, 0.78, 0.06, 0.018, 0.02)
                .on(new Materials.Gravel(), 0.74, 0.20, 0.80, 0.01, 0.036, 0.05)
                .on(new Materials.DolomiteScree(), 0.74, 0.20, 0.80, 0.01, 0.036, 0.05)
                .on(new Materials.Mud(), 0.40, 0.25, 0.85, 0.12, 0.085, 0.90)
                .on(new Materials.ForestFloor(), 0.75, 0.16, 0.82, 0.05, 0.030, 0.10)
                .on(new Materials.LeafLitter(), 0.75, 0.16, 0.82, 0.05, 0.030, 0.10)
                .on(new Materials.Sand(), 0.60, 0.25, 0.90, 0.03, 0.100, 0.25)
                .on(new Materials.Snow(), 0.36, 0.17, 0.88, 0.05, 0.032, 0.10)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Matter(), 0.62, 0.10, 0.70, 0.12, 0.016, 0)
                .on(new Materials.Ice(), 0.06, 0.05, 0.60, 0.02, 0.012, 0)
                .on(new Materials.Ground(), 0.65, 0.16, 0.80, 0.08, 0.032, 0.15)
                .on(new Materials.Turf(), 0.62, 0.14, 0.76, 0.08, 0.028, 0.08)
                .on(new Materials.FadedTurf(), 0.62, 0.14, 0.76, 0.08, 0.028, 0.08)
                .on(new Materials.DryTurf(), 0.62, 0.14, 0.76, 0.08, 0.028, 0.08)
                .on(new Materials.Gravel(), 0.68, 0.20, 0.80, 0.02, 0.040, 0.06)
                .on(new Materials.DolomiteScree(), 0.68, 0.20, 0.80, 0.02, 0.040, 0.06)
                .on(new Materials.Mud(), 0.33, 0.25, 0.85, 0.14, 0.105, 1.10)
                .on(new Materials.ForestFloor(), 0.55, 0.17, 0.82, 0.07, 0.040, 0.20)
                .on(new Materials.LeafLitter(), 0.55, 0.17, 0.82, 0.07, 0.040, 0.20)
                .on(new Materials.Snow(), 0.28, 0.17, 0.88, 0.05, 0.052, 0.25).lines();
    }

    /** A winter tyre where it differs: a little less on a dry road, a good deal more on snow and ice. */
    private List<Line> winter() {
        return new Written(new Contacts.WinterTyre()).in(new Conditions.Bare(), EYE)
                .on(new Materials.Matter(), 0.92, 0.10, 0.75, 0.12, 0.014, 0)
                .on(new Materials.Ice(), 0.18, 0.06, 0.65, 0.02, 0.014, 0)
                .on(new Materials.Snow(), 0.45, 0.17, 0.88, 0.05, 0.030, 0.10)
                .in(new Conditions.Wet(), EYE)
                .on(new Materials.Ice(), 0.11, 0.06, 0.65, 0.02, 0.014, 0)
                .on(new Materials.Snow(), 0.35, 0.17, 0.88, 0.05, 0.050, 0.25)
                .in(new Conditions.Loose(), EYE)
                .on(new Materials.Ice(), 0.18, 0.06, 0.65, 0.02, 0.014, 0)
                .on(new Materials.Snow(), 0.38, 0.19, 0.90, 0.05, 0.050, 0.25)
                .in(new Conditions.Icy(), EYE)
                .on(new Materials.Matter(), 0.18, 0.06, 0.65, 0.02, 0.014, 0).lines();
    }
}
