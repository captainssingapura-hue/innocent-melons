package melons.innocent.rack.spec;

import java.util.List;
import java.util.stream.Stream;

/**
 * All a rack has to know of a vehicle to be set for it: where its wheels stand, an axle at a time from the front, as
 * many as it has; and where it may be held.
 *
 * @param name  what the vehicle is called
 * @param feet  where its wheels stand
 * @param holds where it may be held; none, if it is only ever to stand free
 */
public record Stance(String name, List<Foot> feet, List<Hold> holds) {

    public Stance {
        feet = List.copyOf(feet);
        holds = List.copyOf(holds);
        if (name == null || feet.size() < 2) {
            throw new IllegalArgumentException("a vehicle on two axles at least: " + name);
        }
        for (int k = 1; k < feet.size(); k++) {
            if (feet.get(k).along() >= feet.get(k - 1).along()) {
                throw new IllegalArgumentException("its axles from the front: " + feet.get(k).name());
            }
        }
        if (feet.stream().map(Foot::name).distinct().count() < feet.size()
                || holds.stream().map(Hold::name).distinct().count() < holds.size()) {
            throw new IllegalArgumentException("each axle and each hold by a name of its own");
        }
    }

    /** Half way between the foremost of it that the rack touches and the hindmost. */
    public double middle() {
        final List<Double> along = Stream.concat(feet.stream().map(Foot::along), holds.stream().map(Hold::along))
                .sorted().toList();
        return (along.getFirst() + along.getLast()) / 2;
    }
}
