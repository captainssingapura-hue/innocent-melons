package melons.innocent.grounds.pieces.levels;

import melons.innocent.grounds.core.Ground;

/**
 * What covers a part of a level, and where the light has the way it faces from.
 *
 * @param ground what covers it
 * @param finest whether it is lit as the finest shape faces, read from the one picture of that there is of the whole
 *               land, however plainly it lies itself; else as its own points say
 */
record Skin(Ground ground, boolean finest) {
}
