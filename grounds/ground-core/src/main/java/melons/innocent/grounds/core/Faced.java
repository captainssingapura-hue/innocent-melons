package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;

/** A piece of something solid, that bulges everywhere: its flat faces, each its corners in order round it. */
public interface Faced {

    List<List<Spot>> faces();
}
