package melons.innocent.lifts.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.mechanism.Carriage;
import melons.innocent.core.mechanism.Drive;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Posing;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Answering;
import melons.innocent.core.working.Asking;
import melons.innocent.lifts.dispatch.Collecting;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.motion.CarMotion;
import melons.innocent.lifts.motion.Going;
import melons.innocent.lifts.spec.Car;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Works;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A lift put in a scene: the one place that knows both how it is built and how it moves. As an umbrella object it is
 * its construction, in whatever pose it is in; it answers whoever is before its doors or in its car; and {@link #mover}
 * is what the core moves it by.
 */
public final class LiftInScene implements Answering {

    /** How long its doors take to open and to shut, and how long they stand open, in seconds. */
    private static final double OPENS = 1.8;
    private static final double WAITS = 4;
    private static final String CALLED = "THE LIFT";

    private final Lift lift;
    private final PassengerLift model;
    private final Umbrella made;
    private final LiftState state;

    /** {@code lift} built, its car at its lowest landing. */
    public LiftInScene(final Lift lift) {
        this.lift = lift;
        this.model = new PassengerLift(lift);
        this.made = model.made();
        this.state = mover().still();
    }

    private LiftInScene(final LiftInScene design, final Posing state) {
        this.lift = design.lift;
        this.model = design.model;
        this.made = design.made.as(state);
        this.state = state instanceof LiftState is ? is : design.state;
    }

    /** What moves it: one car that goes on the way it is going while anybody wants it there. */
    public LiftMover mover() {
        final Works works = lift.works();
        final double low = lift.landings().getFirst().high();
        final double length = Car.FLOOR + lift.car().high() + Car.ROOF;
        return new LiftMover(model, new CarMotion(new Carriage(length, works.empty(), works.counter()),
                new Drive(works.push(), works.speed(), works.gathers()), works.eases(), lift.travel() + length,
                lift.landings().stream().map(landing -> landing.high() - low).toList(), works.rated(), OPENS, WAITS),
                new Collecting());
    }

    LiftState state() {
        return state;
    }

    /** Whether {@code spot} is in its car. */
    boolean within(final Spot spot) {
        return model.within(spot, far());
    }

    /** The landing before whose doors {@code spot} is, if any. */
    OptionalInt before(final Spot spot) {
        return model.before(spot);
    }

    private double far() {
        return state.pose().of(PassengerLift.CAR);
    }

    /** Where it is, in words, by what it is {@code called}. */
    String said(final String called) {
        return switch (state.going()) {
            case Going.Standing standing -> called + " IS AT " + name(standing.at());
            case Going.Running running -> called + " IS AT " + name(passing()) + ", GOING TO "
                    + name(running.to());
            case Going.Stopped stopped -> called + " HAS STOPPED FOR SOMETHING IN ITS WAY";
        };
    }

    /** The landing its car is level with or was last, seen from below. */
    private int passing() {
        int at = 0;
        while (at + 1 < lift.landings().size()
                && lift.landings().get(at + 1).high() - lift.landings().getFirst().high() <= far() + 1) {
            at++;
        }
        return at;
    }

    private String name(final int at) {
        return lift.landings().get(at).name();
    }

    @Override
    public Optional<Asking> at(final Spot spot) {
        if (model.within(spot, far())) {
            return Optional.of(new Asking(said(CALLED), "GO TO A FLOOR", true));
        }
        return model.before(spot).isPresent() ? Optional.of(new Asking(said(CALLED), "CALL IT", false))
                : Optional.empty();
    }

    @Override
    public Answer asked(final Spot spot, final String word) {
        final OptionalInt to = model.within(spot, far()) ? lift.named(word) : model.before(spot);
        if (to.isEmpty()) {
            return new Answer(Optional.empty(), "IT STOPS AT " + String.join(" ",
                    lift.landings().stream().map(Landing::name).toList()));
        }
        return new Answer(Optional.of(state.asked(to.getAsInt())), "");
    }

    @Override
    public Bounds bounds() {
        return made.bounds();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return Optional.empty();
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    @Override
    public Umbrella as(final State other) {
        return new LiftInScene(this, (Posing) other);
    }

    @Override
    public List<String> parts(final Bounds where) {
        return made.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return made.part(name);
    }
}
