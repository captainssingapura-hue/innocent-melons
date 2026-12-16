package melons.innocent.core.working;

import melons.innocent.core.interaction.Offer;
import melons.innocent.core.scene.Path;

import java.util.List;

/**
 * What is at somebody's hand.
 *
 * @param path    the thing, or the part of one
 * @param offered what is offered of it, the first what is done by the plain asking
 */
public record AtHand(Path path, List<Offer> offered) {

    public AtHand {
        offered = List.copyOf(offered);
    }
}
