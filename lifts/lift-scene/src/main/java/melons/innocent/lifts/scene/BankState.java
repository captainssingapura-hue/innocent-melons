package melons.innocent.lifts.scene;

import melons.innocent.core.moving.Pose;
import melons.innocent.core.moving.Posing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * All that is kept of a bank of lifts: what is kept of each.
 *
 * @param lifts each, from the left
 */
public record BankState(List<LiftState> lifts) implements Posing {

    public BankState {
        lifts = List.copyOf(lifts);
    }

    /** How far each part of each has slid, by the lift's name and its own: "lift 2/car/left leaf". */
    @Override
    public Pose pose() {
        final Map<String, Double> far = new TreeMap<>();
        for (int at = 0; at < lifts.size(); at++) {
            final String lift = new Numbered(at).called() + "/";
            lifts.get(at).pose().far().forEach((part, by) -> far.put(lift + part, by));
        }
        return new Pose(far);
    }

    /** The same but for the lift numbered {@code at}. */
    BankState with(final int at, final LiftState other) {
        final List<LiftState> all = new ArrayList<>(lifts);
        all.set(at, other);
        return new BankState(all);
    }
}
