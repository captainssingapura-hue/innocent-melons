package com.example.fxsuite.vulkan.device;

import java.util.Locale;

/**
 * What of its list of pictures a card has in use ({@link Card#printed}): how many pictures, of how many there are
 * places for; how many megabytes of its memory they stand in, and how many are held for them, in how many pieces; and
 * how large a picture may be, in points each way, and in layers.
 */
public record Printed(int pictures, int places, double used, double held, int fields, int largest, int layers) {

    /** In a few words. */
    public String said() {
        return String.format(Locale.ROOT, "%d pictures of the %d there are places for, in %.0f MB of %.0f held for"
                + " them", pictures, places, used, held);
    }
}
