package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.posture.Biped;

import java.util.List;

/**
 * Someone who walks beside a walk's figure: a walker of its own in the same world, asked the very same thing at
 * every tick. It is as big as it says and its hands keep hold of what it says.
 *
 * @param name   what it is called
 * @param sizes  how big it is
 * @param holds  what its hands keep hold of, kinds of hold in the order they were taken up
 * @param right  how far to the figure's right it is set down, in centimetres
 * @param behind how far behind the figure
 */
public record Beside(String name, Biped sizes, List<Leaf<?>> holds, double right, double behind) {
}
