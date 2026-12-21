package melons.innocent.core.driving;

import melons.innocent.core.step.Simulated;

/**
 * A thing that is driven: a motorcycle, a car, whatever a driving engine moves. It says nothing itself; what a
 * driving engine is handed, what it is told and what it explains are all typed to it, so that nothing worked out for a
 * walker or a loose body can be given for a machine, nor the other way.
 */
public interface Machine extends Simulated {
}
