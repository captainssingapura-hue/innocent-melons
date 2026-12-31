package com.example.fxsuite.vulkan.device;

/**
 * What of a frame was drawn before something drawn in it, for a look that reads what is behind it: the colours, read
 * as {@code blended} reads, and the depths as numbers, one for the nearest there is down to nothing, read as
 * {@code nearest} reads. A frame that keeps no such picture hands over the card's own, with nothing on it.
 */
record Past(Kept<Of.View> colours, Kept<Of.View> depths, Kept<Of.Sampler> blended, Kept<Of.Sampler> nearest) {
}
