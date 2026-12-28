package melons.innocent.bodyshop.model;

import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.extended.controls.OnTheLeft;
import melons.innocent.extended.seats.TruckSeatMade;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Piece;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What is inside a truck's cab, as pieces and how they are joined: two seats, one on each side; and on the left what
 * the driver steers and drives by; and in a sleeper its bed.
 *
 * @param inside its figures
 */
record InsideMade(CabInside inside) {

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>(seats().pieces());
        Stream.concat(new TruckSteering(inside).pieces().stream(), new PedalsMade(inside).pieces().stream())
                .map(new OnTheLeft()::of).forEach(all::add);
        if (sleeps()) {
            all.addAll(new BunkMade(inside).pieces());
        }
        return all;
    }

    List<Joint> joints() {
        final List<Joint> all = new ArrayList<>(seats()
                .joints(SafetyCell.ROOT, SkinMade.FLOOR));
        Stream.concat(new TruckSteering(inside).joints().stream(), new PedalsMade(inside).joints().stream())
                .map(new OnTheLeft()::of).forEach(all::add);
        if (sleeps()) {
            all.addAll(new BunkMade(inside).joints());
        }
        return all;
    }

    private TruckSeatMade seats() {
        return new TruckSeatMade(inside.seat(), inside.room(), inside::thick);
    }

    private boolean sleeps() {
        return inside.cell().sleeper().isPresent();
    }
}
