package melons.innocent.driving.navigator;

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

    /** The lines between a road's lanes. */
    Color line() {
        return Color.web("#ffffff");
    }

    /** A road's edges. */
    Color edge(final Length length) {
        return Color.web(length.lies() == Length.Lies.TUNNEL ? "#a9b1ba" : length.lies() == Length.Lies.FLYOVER
                ? "#22303c" : "#66717c");
    }

    /** A junction's ground, {@code here} if it is the one the car is on. */
    Color junction(final boolean here) {
        return Color.web(here ? "#3f86d8" : "#e3a04a");
    }

    /** A road's surface, {@code here} if it is the one the car is on. */
    Color road(final Length length, final boolean here) {
        final boolean under = length.lies() == Length.Lies.TUNNEL;
        if (here) {
            return Color.web(under ? "#8fb8ea" : "#3f86d8");
        }
        return Color.web(length.main() ? under ? "#dcd2bf" : "#e3a04a" : under ? "#e6e2d6" : "#efcb8d");
    }
}
