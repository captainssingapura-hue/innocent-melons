package com.example.fxsuite.vulkan.device;

/**
 * What the card was asked to draw between two askings of it ({@link Card#counted()}): on pictures of colours and of
 * depths alike, a copy counted as often as it is drawn. What is only gathered for rays is no draw, and a look that
 * covers a whole picture, as those do that bring a wide one to the screen, is not counted.
 *
 * @param triangles how many triangles, each copy's own
 * @param draws     in how many draws
 */
public record Counted(double triangles, int draws) {
}
