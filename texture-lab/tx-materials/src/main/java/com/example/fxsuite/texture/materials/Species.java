package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;

/**
 * What a species of tree says of its wood: the ranges every tree of it keeps within. Lengths are centimetres.
 *
 * @param ring   how wide a year's ring usually is
 * @param late   how much of a ring is its darker late wood
 * @param pore   how far apart its large pores lie, across the grain; a pore runs {@code poreLong} along it
 * @param pored  how many of the places a pore might be in the early wood have one, of one; nothing, none to see
 * @param rays   how many rays there are round the pith
 * @param rayed  how much of each ray's sheet is ray, of one; nothing, none to see
 * @param early  the colour of its early wood, which is the wood's own
 * @param dark   the colour of its late wood
 * @param pores  the colour a pore shows
 * @param ray    the colour a ray shows
 * @param sap    the colour of its sapwood
 */
public record Species(double ring, double late, double pore, double poreLong, double pored, double rays,
                      double rayed, Colour early, Colour dark, Colour pores, Colour ray, Colour sap) {
}
