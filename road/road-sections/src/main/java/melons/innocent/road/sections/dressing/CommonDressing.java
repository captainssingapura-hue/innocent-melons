package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.standard.defaults.Common;

import java.util.Optional;

/**
 * What any road at all is dressed with where nobody says anything nearer, and what every other dressing may begin from:
 * a rail along either edge on the ground, concrete where there is concrete to stand on, no kerb, and white lines.
 */
public record CommonDressing() implements StatelessFunctionalObject {

    public Dressing dressing() {
        final Guard concrete = new Guard.Concrete(90, 30);
        final Edging edge = new Edging(Optional.empty(), new Common<>(new Guard.Rail(75, 31, 400), concrete, concrete,
                concrete));
        final Mark unbroken = new Mark(15, Mark.Paint.WHITE);
        return new Dressing(edge, edge, new Marks(Optional.of(unbroken), Optional.of(new Mark(10, 300, 600,
                Mark.Paint.WHITE)), Optional.of(unbroken)));
    }
}
