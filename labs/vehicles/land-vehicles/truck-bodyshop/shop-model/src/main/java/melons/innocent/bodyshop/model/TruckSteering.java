package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.extended.controls.BracketLines;
import melons.innocent.extended.controls.BracketMade;
import melons.innocent.extended.controls.SteeringMade;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Piece;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck is steered by, as pieces, said as if it were on the right: a vehicle's wheel and column, made to a
 * truck's figures, and what the column hangs from the cowl beam by.
 *
 * @param inside the figures of the inside it is in
 */
record TruckSteering(CabInside inside) {

    private static final String BEAM = "cowl beam";
    /** The bracket's plate on the beam: how far either way of the column, how high; its cheeks along the column. */
    private static final double PLATE = 8;
    private static final double HIGH = 7.6;
    private static final double FROM = 22;
    private static final double TO = 34;

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>(List.of(bracket().piece()));
        all.addAll(wheel().pieces());
        return all;
    }

    List<Joint> joints() {
        final List<Joint> all = new ArrayList<>(List.of(new Joint(BEAM, BracketMade.BRACKET, on(0), Joining.BOLTED),
                bracket().joint()));
        all.addAll(wheel().joints());
        return all;
    }

    private SteeringMade wheel() {
        return new SteeringMade(inside.steering(), inside::thick);
    }

    private BracketMade bracket() {
        return new BracketMade(new BracketLines(on(-PLATE), on(PLATE), HIGH, FROM, TO), inside.steering(),
                inside.thick(new ControlParts.ColumnBracket()));
    }

    /** The place on the beam's back so far out from the column's middle, halfway up it. */
    private Vec3 on(final double by) {
        final double out = inside.steering().middle().x() + by;
        final double slope = inside.beam(out) - inside.beam(out + 1);
        return new Vec3(out, inside.cell().across().cowl().up(), inside.beam(out)
                - inside.cell().sections().beam().wide() / 2 * Math.hypot(1, slope));
    }
}
