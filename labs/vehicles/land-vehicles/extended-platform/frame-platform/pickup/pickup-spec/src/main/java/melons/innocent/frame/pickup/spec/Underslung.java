package melons.innocent.frame.pickup.spec;

import java.util.List;

/**
 * What a pickup's frame has on its crossmembers for what is slung between its rails.
 *
 * @param tank    what holds its fuel tank, the front one first; none where its tank is hung by straps across it
 * @param hangers what straps across under its tank hang from, the front one first; none where that is held as above
 * @param exhaust what its exhaust hangs from, the front one first
 */
public record Underslung(List<TankBracket> tank, List<StrapHanger> hangers, List<RodHook> exhaust) {

    public Underslung {
        tank = List.copyOf(tank);
        hangers = List.copyOf(hangers);
        exhaust = List.copyOf(exhaust);
    }
}
