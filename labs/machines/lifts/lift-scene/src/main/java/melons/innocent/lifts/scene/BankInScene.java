package melons.innocent.lifts.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.moving.Posing;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.working.Answering;
import melons.innocent.core.working.Asking;
import melons.innocent.lifts.dispatch.Nearest;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.motion.Going;
import melons.innocent.lifts.spec.Deriving;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.IntStream;

/**
 * A bank of lifts in a scene, side by side: whoever calls calls all of them, and one comes; and whoever is in a car
 * sends that one. Each lift is as it is by itself ({@link LiftInScene}), and here is only which of them is meant.
 */
public final class BankInScene implements Answering {

    private final List<Deriving.Placed> placed;
    private final List<LiftInScene> lifts;
    private final Umbrella made;
    private final BankState state;

    /** {@code placed} built, every car at its lowest landing. */
    public BankInScene(final List<Deriving.Placed> placed) {
        this.placed = List.copyOf(placed);
        this.lifts = this.placed.stream().map(one -> new LiftInScene(one.lift())).toList();
        final Map<String, Fitted> parts = new HashMap<>();
        for (int at = 0; at < lifts.size(); at++) {
            parts.put(new Numbered(at).called(), new Fitted(new Frame(new Spot(this.placed.get(at).across(), 0, 0)),
                    new PassengerLift(this.placed.get(at).lift()).made()));
        }
        this.made = new Jointed(parts, Map.of());
        this.state = mover().still();
    }

    private BankInScene(final BankInScene design, final Posing state) {
        this.placed = design.placed;
        this.made = design.made.as(state);
        this.state = state instanceof BankState is ? is : design.state;
        this.lifts = IntStream.range(0, placed.size()).mapToObj(at -> (LiftInScene) design.lifts.get(at)
                .as(this.state.lifts().get(at))).toList();
    }

    /** What moves it. */
    public BankMover mover() {
        return new BankMover(lifts.stream().map(LiftInScene::mover).toList());
    }

    /** {@code spot} in the frame of the lift numbered {@code at}. */
    private Spot in(final int at, final Spot spot) {
        return spot.minus(new Spot(placed.get(at).across(), 0, 0));
    }

    /** The lift whose car {@code spot} is in, if any. */
    private OptionalInt within(final Spot spot) {
        return IntStream.range(0, lifts.size()).filter(at -> lifts.get(at).within(in(at, spot))).findFirst();
    }

    /** The landing before whose doors {@code spot} is, whichever lift's, if any. */
    private OptionalInt before(final Spot spot) {
        return IntStream.range(0, lifts.size()).mapToObj(at -> lifts.get(at).before(in(at, spot)))
                .filter(OptionalInt::isPresent).findFirst().orElse(OptionalInt.empty());
    }

    /** The one that comes to {@code landing}. */
    private int comes(final int landing) {
        return new Nearest().of(state.lifts().stream().map(lift -> new Nearest.Car(switch (lift.going()) {
            case Going.Standing standing -> standing.at();
            case Going.Running running -> running.to();
            case Going.Stopped stopped -> stopped.to();
        }, lift.requests())).toList(), landing);
    }

    private String said(final int at) {
        return lifts.get(at).said(lifts.size() == 1 ? "THE LIFT" : new Numbered(at).called()
                .toUpperCase(Locale.ROOT));
    }

    @Override
    public Optional<Asking> at(final Spot spot) {
        final OptionalInt in = within(spot);
        if (in.isPresent()) {
            return Optional.of(new Asking(said(in.getAsInt()), "GO TO A FLOOR", true));
        }
        final OptionalInt landing = before(spot);
        return landing.isPresent() ? Optional.of(new Asking(said(comes(landing.getAsInt())), "CALL IT", false))
                : Optional.empty();
    }

    @Override
    public Answer asked(final Spot spot, final String word) {
        final OptionalInt in = within(spot);
        if (in.isPresent()) {
            final Answer answer = lifts.get(in.getAsInt()).asked(in(in.getAsInt(), spot), word);
            return new Answer(answer.state().map(next -> state.with(in.getAsInt(), (LiftState) next)), answer.said());
        }
        final OptionalInt landing = before(spot);
        if (landing.isEmpty()) {
            return new Answer(Optional.empty(), "");
        }
        final int comes = comes(landing.getAsInt());
        return new Answer(Optional.of(state.with(comes, state.lifts().get(comes).asked(landing.getAsInt()))), "");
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
        return new BankInScene(this, (Posing) other);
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
