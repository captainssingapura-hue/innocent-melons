package melons.innocent.lifts.scene;

import melons.innocent.core.moving.Felt;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.moving.Posing;
import melons.innocent.lifts.dispatch.Dispatch;
import melons.innocent.lifts.dispatch.Requests;
import melons.innocent.lifts.models.PassengerLift;
import melons.innocent.lifts.motion.CarMotion;
import melons.innocent.lifts.motion.Going;
import melons.innocent.lifts.motion.Wanted;

import java.util.Optional;
import java.util.OptionalInt;

/**
 * A lift's motion as the core has it moved: the dispatch asked where the car is to go, its engine asked how it goes
 * there, and its construction asked what pose that is. Each does its own; here they are only told one another's
 * answers.
 *
 * @param model    how it is built
 * @param motion   what moves its car
 * @param dispatch who says where it goes next
 */
public record LiftMover(PassengerLift model, CarMotion motion, Dispatch dispatch) implements Mover {

    /** One that has never been asked anything is as it was built, and nothing is kept of it. */
    @Override
    public boolean idle(final Optional<Posing> before) {
        return before.isEmpty();
    }

    @Override
    public Posing ticked(final Optional<Posing> before, final Felt felt, final double seconds) {
        final LiftState now = before.map(LiftState.class::cast).orElseGet(this::still);
        final Optional<Dispatch.Next> next = now.going() instanceof Going.Standing standing
                ? dispatch.next(now.requests(), standing.at(), now.way()) : Optional.empty();
        final boolean opens = now.going() instanceof Going.Standing standing
                && now.requests().landings().contains(standing.at());
        final Going going = motion.stepped(now.going(), new Wanted(
                next.map(is -> OptionalInt.of(is.to())).orElse(OptionalInt.empty()), opens,
                felt.load(PassengerLift.CAR), felt.barred().contains(PassengerLift.CAR),
                felt.barred().stream().anyMatch(model::leaf)), seconds);
        final Requests left = going instanceof Going.Standing standing ? now.requests().without(standing.at())
                : now.requests();
        final int way = going instanceof Going.Running ? next.map(Dispatch.Next::way).orElse(now.way()) : now.way();
        return state(going, left, way, seconds);
    }

    /** As it is built: at its lowest landing, shut, wanted nowhere. */
    LiftState still() {
        return state(new Going.Standing(0), new Requests(), 0, 1);
    }

    private LiftState state(final Going going, final Requests requests, final int way, final double seconds) {
        final double open = going instanceof Going.Standing standing ? standing.open() : 0;
        final OptionalInt at = going instanceof Going.Standing standing ? OptionalInt.of(standing.at())
                : OptionalInt.empty();
        return new LiftState(model.posed(motion.far(going, seconds), open, at), going, requests, way);
    }
}
