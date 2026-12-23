package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.grounds.works.Opened;

/**
 * One way of showing a piece of land: as it truly is, or as something simpler that is to be taken for it from far off.
 * All it comes to is a place on the card, drawn for whatever eye is said; whoever sets two beside each other knows
 * nothing else of either.
 */
public interface Technique {

    /** What it is called where a run is told of it: one word. */
    String name();

    /** What it is called where it is chosen. */
    String said();

    /** {@code piece} on {@code card} shown so, its looks laid out as {@code laid} says; closed by whoever asked. */
    Place place(Opened piece, Card card, Laid laid);
}
