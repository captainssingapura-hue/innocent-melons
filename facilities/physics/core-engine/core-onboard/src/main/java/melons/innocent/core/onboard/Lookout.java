package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;

/** What whoever flies by itself sees of the land it goes over. In metres, as the world has it. */
public interface Lookout {

    /** How high what stands highest at a spot reaches: the land, what is built on it, its trees. */
    double tops(Spot at);

    /** Whether it can be stood on: neither water nor woods. */
    boolean clear(Spot at);
}
