package melons.innocent.ropeways.walk;

import melons.innocent.grounds.core.Relief;
import melons.innocent.ropeways.machine.Hillside;

/** A land of the grounds' as a ropeway goes over it. */
public record OnRelief(Relief relief) implements Hillside {

    @Override
    public double high(final double across, final double along) {
        return relief.high(across, along);
    }
}
