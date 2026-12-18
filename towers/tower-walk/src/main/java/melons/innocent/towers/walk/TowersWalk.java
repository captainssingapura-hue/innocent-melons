package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.Walk;
import com.example.fxsuite.vulkan.flight.Flying;

import java.io.IOException;

/** A flight round the matrix of towers: the same tower being built, in each envelope, and abandoned. */
public final class TowersWalk {

    private TowersWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Stand stand = new Stand();
        new Walk("Towers: one skeleton being built, in each envelope, and abandoned",
                (card, laid) -> new TowersPlace(card, laid, stand),
                new Flying((x, z) -> 0, "0,-90,0,30", stand.look())).run();
    }
}
