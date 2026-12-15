package melons.innocent.core.subworld;

/**
 * An open, smoothly curved surface to walk on: the type a surface is declared to be where three things hold of it.
 * It is open, so nothing encloses whoever walks it, and what may bar a walker is only the things found near it. It
 * is smoothly curved, so its height goes on without a break from spot to spot and it faces some way at each, with
 * no step anywhere on it. And it is walkable, gripping and ending as any surface does. Open ground is one, a road
 * another, a kerb a narrow one; a stair or a room's floor is not. An engine that walks such a surface follows its
 * height and never looks for a step; where two such surfaces lie side by side at different heights, going from one
 * to the other is the world's to settle, not the engine's.
 */
public interface Smooth extends Walkable {
}
