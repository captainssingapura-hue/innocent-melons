package melons.innocent.core.working;

import melons.innocent.core.interaction.Action;
import melons.innocent.core.scene.Frame;

/**
 * A place on a thing where a body rests: what it is called, the action that brings one there, and where it is, in the
 * thing's own frame. For sitting, where the hips come down on the seat, facing ahead as the sitter then faces; for
 * lying, the middle of the back on what is lain on, ahead being toward the head.
 *
 * @param name what it is called, of the thing's places: "the seat", "the left end"
 * @param by   the action that brings one there
 * @param at   where, in the thing's own frame
 */
public record Rest(String name, Action by, Frame at) {
}
