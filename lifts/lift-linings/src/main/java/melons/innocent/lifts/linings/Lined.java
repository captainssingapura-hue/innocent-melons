package melons.innocent.lifts.linings;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.spec.Doorway;
import melons.innocent.lifts.spec.Finish;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Lining;

import java.util.ArrayList;
import java.util.List;

/**
 * A lift as it is drawn, lined as it says: every part it is built of in its finish, with what is put up inside its
 * car and what is round its landings' doorways. The parts are the model's own, so what is walked into is as it was; what
 * is added lies on them.
 *
 * @param lift the lift
 * @param wall how thick the shaft's front wall is, in centimetres, through which its doorways go
 */
public record Lined(Lift lift, double wall) {

    /** How far a surround stands out from its wall, and how thick it is in the doorway. */
    private static final double PROUD = 2;
    private static final double THIN = 0.6;

    /** All of it. */
    public List<Facing> facings() {
        final List<Facing> all = new ArrayList<>();
        final Umbrella made = new PassengerLift(lift).made();
        built(made, List.of(), all);
        all.addAll(new Room(inside(made.part(PassengerLift.CAR).umbrella()), lift.lining())
                .facings(List.of(PassengerLift.CAR)));
        lift.landings().forEach(landing -> surround(landing, all));
        return all;
    }

    /** What the model is built of: a leaf goes by itself, and anything else with what it is fixed to. */
    private void built(final Umbrella whole, final List<String> with, final List<Facing> all) {
        for (final String name : whole.parts(whole.bounds())) {
            final Umbrella.Fitted part = whole.part(name);
            final List<String> down = new ArrayList<>(with);
            down.add(name);
            if (part.umbrella().form().isEmpty()) {
                built(part.umbrella(), down, all);
            } else if (name.endsWith(" leaf")) {
                all.add(new Facing(down, with.isEmpty() ? fronts().landing() : fronts().inside(),
                        part.umbrella().bounds()));
            } else {
                all.add(new Facing(with, of(name), part.stands().outward(part.umbrella().bounds())));
            }
        }
    }

    private Lining.Fronts fronts() {
        return lift.lining().fronts();
    }

    private Finish of(final String name) {
        final Lining lining = lift.lining();
        if (name.endsWith("sill")) {
            return new Finish(Finish.Of.STEEL);
        }
        return switch (name) {
            case "floor" -> lining.floor();
            case "roof" -> lining.overhead().of();
            // the car's own front, beside its doors and over them, is as its walls are up there
            case "over the doors", "front, left", "front, right" -> lining.walls().courses().getLast().of();
            default -> lining.walls().behind();
        };
    }

    /** The room in the car. */
    private Bounds inside(final Umbrella car) {
        final Bounds back = car.part("back wall").umbrella().bounds();
        return new Bounds(new Spot(car.part("left wall").umbrella().bounds().most().across(), 0, back.most().along()),
                new Spot(car.part("right wall").umbrella().bounds().least().across(),
                        car.part("roof").umbrella().bounds().least().up(),
                        car.part("over the doors").umbrella().bounds().least().along()));
    }

    /** Round the doorway of {@code landing}: on the wall beside it and over it, and within its thickness. */
    private void surround(final Landing landing, final List<Facing> all) {
        final Doorway door = lift.doorway();
        final double left = door.middle() - door.wide() / 2;
        final double right = door.middle() + door.wide() / 2;
        final double low = landing.high();
        final double top = low + door.high();
        final double back = lift.shaft().deep() / 2;
        final double face = back + wall;
        final double broad = fronts().broad();
        for (final Bounds box : List.of(
                box(left - broad, left, low, top, face, face + PROUD),
                box(right, right + broad, low, top, face, face + PROUD),
                box(left - broad, right + broad, top, top + broad, face, face + PROUD),
                box(left, left + THIN, low, top, back, face + PROUD),
                box(right - THIN, right, low, top, back, face + PROUD),
                box(left + THIN, right - THIN, top - THIN, top, back, face + PROUD))) {
            all.add(new Facing(List.of(), fronts().surround(), box));
        }
    }

    private Bounds box(final double left, final double right, final double low, final double high, final double back,
                       final double front) {
        return new Bounds(new Spot(left, low, back), new Spot(right, high, front));
    }
}
