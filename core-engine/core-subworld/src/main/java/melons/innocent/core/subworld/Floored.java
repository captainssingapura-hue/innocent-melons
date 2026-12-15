package melons.innocent.core.subworld;

/**
 * A floor of something built: the type a surface is declared to be where it is level, made of the slabs laid for
 * it, and belongs to a building, with walls, columns and openings close about it and, but for a roof, a ceiling
 * over it. A storey's floor is one, and so are the floor of an open ground storey and a roof. Whoever walks it has
 * something of the building within reach at nearly every step, so room is asked finely all the time; it ends at
 * its slabs' edges, at a stairwell or at the building's side.
 */
public interface Floored extends Walkable {
}
