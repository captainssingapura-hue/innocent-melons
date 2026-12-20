package melons.innocent.driving.map;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import javafx.scene.paint.Color;

/** The colours of the map. */
record Inks() implements StatelessFunctionalObject {

    Color paper() {
        return Color.web("#eef0ea");
    }

    Color ink() {
        return Color.web("#22303c");
    }

    Color car() {
        return Color.web("#d7263d");
    }

    /** The way one is led. */
    Color way() {
        return Color.web("#7b3fe4", 0.85);
    }

    /** The lines between a road's lanes; and between its two ways. */
    Color line() {
        return Color.WHITE;
    }

    Color middle() {
        return Color.web("#ffe14d");
    }

    Color edge() {
        return Color.web("#4a5661");
    }

    /** A road's own surface, or an intersection's; {@code here} if it is of the section one is on. */
    Color surface(final boolean road, final boolean here) {
        return Color.web(here ? "#3f86d8" : road ? "#e3a04a" : "#efcb8d");
    }
}
