package melons.innocent.frame.driveline;

import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.FrameSize;

import java.util.Arrays;
import java.util.List;

/**
 * What a pickup of one size is offered with: the first of each as it comes.
 *
 * @param size the size
 */
public record Offered(FrameSize size) {

    /** Its engines. */
    public List<PickupEngine> engines() {
        return Arrays.stream(PickupEngine.values()).filter(e -> e.size() == size).toList();
    }

    /** What its rear stands on: the light one's on any; the heavy one's on leaf springs, the only ones made for it. */
    public List<SprungOn> springs() {
        return switch (size) {
            case LIGHT -> List.of(SprungOn.values());
            case HEAVY -> List.of(SprungOn.LEAVES);
        };
    }
}
