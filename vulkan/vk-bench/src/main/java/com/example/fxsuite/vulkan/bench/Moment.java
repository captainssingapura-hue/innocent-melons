package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.worked.Daylight;

import java.util.List;

/**
 * What a picture takes of the sky while its run is held still, the run's steps moving the sky's clock: the light and
 * the sky's colour, and the sun and the moon where they are seen.
 *
 * @param time the light and the sky
 * @param orbs the sun and the moon
 */
record Moment(Daylight time, List<Orb> orbs) {

    Moment {
        orbs = List.copyOf(orbs);
    }
}
