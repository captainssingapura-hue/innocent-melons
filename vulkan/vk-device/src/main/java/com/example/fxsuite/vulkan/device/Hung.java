package com.example.fxsuite.vulkan.device;

/**
 * A picture drawn beforehand, as it hangs in a window with others ({@link Window#hung}): point for point, its top
 * left corner so many pixels across the window and so many down.
 */
public record Hung(Canvas picture, int across, int down) {
}
