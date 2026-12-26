package melons.innocent.grounds.villages;

import melons.innocent.core.scene.Frame;

/**
 * A house of a village: what it is called, by where it stands; where that is, its floor at its frame's own level and
 * its way in ahead; which of the kinds of house it is; and the ground it takes up, by its plinth, and with the steps
 * before it.
 */
public record Home(String name, Frame stands, int kind, Oblong plinth, Oblong ground) {
}
