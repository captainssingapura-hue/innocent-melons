package melons.innocent.core.vehicles;

import melons.innocent.core.driving.four.Car;
import melons.innocent.core.driving.four.Wheels;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A sheet read as the car's engine reads a car, which has two axles: the front one, and all the others taken for one
 * halfway between the first of them and the last.
 *
 * @param sheet the sheet
 * @param on    its wheels
 */
record AsCar(Sheet sheet, Carried.OnWheels on) {

    /**
     * Whether what is {@code on} those is what that engine drives: steered at the front, standing by itself,
     * sprung.
     */
    static boolean fits(final Carried.OnWheels on) {
        return on.axles().size() > 1 && on.leaning().isEmpty() && on.axles().getFirst().lock() > 0 && on.axles()
                .stream().allMatch(axle -> axle.track() > 0 && axle.springs().rate() > 0);
    }

    private Axle first() {
        return on.axles().getFirst();
    }

    private List<Axle> others() {
        return on.axles().subList(1, on.axles().size());
    }

    /** How far behind the front axle the middle of the others is. */
    private double wheelbase() {
        return (others().getFirst().behind() + others().getLast().behind()) / 2 - first().behind();
    }

    Car car() {
        final Handling handling = on.handling();
        final Spot least = sheet.least();
        final Spot most = sheet.most();
        return new Car(sheet.weight().mass(), sheet.weight().high(), wheelbase(), others().getLast().track(),
                on.front(), driven(), handling.grip(), handling.sensitivity(), handling.bias(), handling.stops(),
                first().springs().rate(), others().stream().mapToDouble(axle -> axle.springs().rate()).sum(),
                first().springs().bar(), others().stream().mapToDouble(axle -> axle.springs().bar()).sum(),
                handling.damped(), most.along() - least.along(), first().lock(), handling.balanced(),
                handling.steered(), handling.lag(), Math.max(most.across(), -least.across()));
    }

    private Wheels driven() {
        final boolean back = others().stream().anyMatch(Axle::driven);
        return first().driven() ? back ? Wheels.ALL : Wheels.FRONT : Wheels.REAR;
    }

    Sheet taking(final Car car) {
        final Weight weight = sheet.weight();
        final Handling handling = new Handling(car.grip(), car.sensitivity(), car.bias(), car.stops(), car.damped(),
                car.balanced(), car.steered(), car.lag());
        final Spot least = sheet.least();
        final Spot most = sheet.most();
        final double longer = car.length() / (most.along() - least.along());
        return new Sheet(new Weight(car.mass(), car.high(), Math.max(car.mass(), weight.laden()), Math.max(car.high(),
                weight.ladenHigh()), weight.lumps()), new Carried.OnWheels(axles(car), car.front(), handling,
                        on.joined(),
                on.leaning(), on.hitches()), sheet.power(), sheet.blocks()).within(new Spot(-car.reach(), least.up(),
                        least.along() * longer), new Spot(car.reach(), most.up(), most.along() * longer));
    }

    /** Its axles as far apart as the car's, its back ones as wide as that is and its front one in proportion. */
    private List<Axle> axles(final Car car) {
        final double wide = car.track() / others().getLast().track() * first().track();
        final double middle = first().behind() + wheelbase();
        final double at = first().behind() + car.wheelbase();
        final List<Axle> all = new ArrayList<>(List.of(first().placed(first().behind(), wide, first().springs()
                .stiff(car.springFront(), car.barFront())).steered(car.lock()).turned(car.driven() != Wheels.REAR)));
        others().forEach(axle -> all.add(axle.placed(at + (axle.behind() - middle), car.track(), axle.springs().stiff(
                car.springRear() / others().size(), car.barRear() / others().size())).turned(car.driven()
                != Wheels.FRONT)));
        return all;
    }
}
