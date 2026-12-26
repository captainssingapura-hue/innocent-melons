package melons.innocent.demos.buildings;

import com.example.fxsuite.avatar.buildings.OfficeTower;
import com.example.fxsuite.avatar.buildings.Placed;
import com.example.fxsuite.avatar.lifts.HighRiseBank;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lining;
import melons.innocent.lifts.spec.Opening;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import melons.innocent.lifts.spec.Use;
import melons.innocent.lifts.spec.Well;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The room that a tower made for the first engine has for lifts, said as any building says it. Its shafts, the holes in
 * its floors and the doorways before them are there as they were built; what is read of its own lifts is how many there
 * were, where they stopped and how fast they went.
 *
 * @param tower  the tower
 * @param use    what its lifts are for
 * @param lining what they are lined with, if that is said
 */
record Wells(OfficeTower tower, Use use, Optional<Lining> lining) {

    /** How much over a car's own doors the hole for a landing's is. */
    private static final double OVER = 10;
    /** How thick its floors are. */
    private static final double SLAB = 30;

    /** How much room there is over the floor numbered {@code floor}, under the slab of the next. */
    private double over(final int floor) {
        return tower.levels().get(floor + 1) - SLAB - tower.levels().get(floor);
    }

    List<Well> offered() {
        final List<Well> wells = new ArrayList<>();
        for (final Placed placed : tower.banks()) {
            final HighRiseBank bank = placed.bank();
            final List<Landing> landings = bank.served().stream().map(floor -> new Landing(String.valueOf(floor + 1),
                    bank.levels().get(floor))).toList();
            final double[] middle = placed.at(bank.x(), bank.z());
            wells.add(new Well("bank " + (wells.size() + 1) + ", floors " + (bank.zoneFrom() + 1) + " to "
                    + (bank.zoneTo() + 1), middle[0], middle[1], placed.yaw(), HighRiseBank.SHAFT_WALL, new Bank(
                    new Shaft(bank.cars() * bank.pitch() - HighRiseBank.SHAFT_WALL,
                            bank.deep() + 2 * HighRiseBank.GAP, over(bank.zoneTo())), landings, bank.cars(),
                    new Stated(Optional.empty(), Optional.of(bank.profile().speed()), Optional.of(use), lining,
                            Optional.of(new Opening(bank.landing(), bank.doorHigh() + OVER))))));
        }
        return wells;
    }
}
