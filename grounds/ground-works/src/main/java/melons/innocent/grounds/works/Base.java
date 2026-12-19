package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.flight.Below;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Called;
import melons.innocent.towers.core.Generic;

import java.util.List;
import java.util.function.UnaryOperator;

/**
 * A map as a base to build on: a land as it lies, and whatever has been composed on it. Its title and what is said
 * of its land; the land's natural shape, before anything is cut into it; the kinds the buildings composed on it are
 * existences of, and those buildings, each where it is asked to stand and on what groundwork; how its peaks come
 * by their names and how high over the sea its heights begin; what is to be said besides of what lies below a
 * flight, its place on the Earth where it has one; and where a walk of it begins, across and along in metres, which
 * way round, and how high. To build on a map, add to what is composed: the land is cut for it and the scene made.
 */
public record Base(String title, String said, Relief natural, List<Generic> kinds, List<Sited.Asked> composed,
                   Called called, UnaryOperator<Below> over, String start) {
}
