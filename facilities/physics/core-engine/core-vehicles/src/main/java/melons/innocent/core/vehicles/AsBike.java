package melons.innocent.core.vehicles;

import java.util.List;
import java.util.Optional;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.motion.Spot;

/**
 * A sheet read as the motorcycle's engine reads one.
 *
 * @param sheet the sheet
 * @param on    its wheels, and how it leans on them
 */
record AsBike(Sheet sheet, Carried.OnWheels on) {

    Bike bike() {
        final Leaning leaning = on.leaning().orElseThrow();
        final Handling handling = on.handling();
        final Axle front = on.axles().getFirst();
        return new Bike(sheet.weight().high(), leaning.quick(), leaning.halved(), leaning.damped(), leaning.fastest(),
                leaning.slewed(), leaning.most(), handling.grip(), on.axles().getLast().behind() - front.behind(),
                front.lock(), handling.balanced(), handling.steered(), leaning.braked(), handling.stops(),
                Math.max(sheet.most().across(), -sheet.least().across()), leaning.shown());
    }

    Sheet taking(final Bike bike) {
        final Handling its = on.handling();
        final Axle front = on.axles().getFirst().steered(bike.lock());
        final Axle back = on.axles().getLast();
        final Weight weight = sheet.weight();
        final Spot least = sheet.least();
        final Spot most = sheet.most();
        return new Sheet(new Weight(weight.mass(), bike.high(), weight.laden(), Math.max(bike.high(), weight
                .ladenHigh()), weight.lumps()), new Carried.OnWheels(List.of(front, back.placed(front.behind() +
                        bike.wheelbase(), back.track(), back.springs())), on.front(), new Handling(bike.grip(),
                                its.sensitivity(), its.bias(), bike.stops(), its.damped(), bike.balanced(),
                                        bike.steered(), its.lag()),
                        on.joined(), Optional.of(new Leaning(bike.quick(), bike.halved(), bike.damped(), bike.fastest(),
                                bike.slewed(), bike.leans(), bike.braked(), bike.shown())), on.hitches()),
                sheet.power(), sheet.blocks()).within(new Spot(-bike.reach(), least.up(), least.along()),
                        new Spot(bike.reach(), most.up(), most.along()));
    }
}
