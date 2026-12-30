package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.film.Aimed;
import com.example.fxsuite.vulkan.bench.film.Sampling;

import java.nio.file.Path;

/**
 * How a film is made of a take.
 *
 * @param film   the file it is made in
 * @param aimed  where it is seen from, and through what
 * @param width  how many pixels wide it is
 * @param height and high
 * @param rate   how many pictures a second it has
 * @param finely whether it is drawn as finely as this program was told, whatever the take says of that, and its edges
 *               smooth; or just as the run it is of was
 * @param sampling how many times over each picture is made, and how
 * @param ffmpeg what makes it of its pictures: a path, or a name that is found
 */
public record Filmed(Path film, Aimed aimed, int width, int height, double rate, boolean finely,
                    Sampling sampling, String ffmpeg) {

    /** How many times as wide and as high as it is each picture is drawn, for its edges to be smooth. */
    int over() {
        return finely && !sampling.many() ? 2 : 1;
    }
}
