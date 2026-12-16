package melons.innocent.building.bench;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.vulkan.bench.Walk;
import melons.innocent.building.walk.WalkRound;

/**
 * How what is built on the bench is gone about, in a window of the card's beside the bench's own: the bench is handed
 * one and knows nothing of what moves in it.
 */
public interface Explorer {

    /** What the bench's button for it says. */
    String called();

    /** The walk about {@code structure}, which is {@code offered} as the bench has it built, not yet begun. */
    Walk about(Offered offered, Structure structure);

    /** Walked round on the test kit by the game engine as it was, its doors left out. */
    record Round(LabLooks looks) implements Explorer {

        public Round() {
            this(new LabLooks());
        }

        @Override
        public String called() {
            return "Walk round it";
        }

        @Override
        public Walk about(final Offered offered, final Structure structure) {
            return new WalkRound(offered.title(), structure, looks::surface).walk();
        }
    }
}
