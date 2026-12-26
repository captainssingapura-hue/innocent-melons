package melons.innocent.core.working;

import java.util.List;

/**
 * What a body can rest on says where: its places to sit and to lie. Whoever does the action is set at one of them and
 * held there until they get up; the thing itself is not changed by it.
 */
public interface Rests {

    /** Its places, in its own frame. */
    List<Rest> rests();
}
