package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Lighted;
import com.example.fxsuite.vulkan.render.Lighting;

import java.util.Optional;

/**
 * How the lights a place says light each frame of a walk: the way asked for, where brightness is true, and none
 * where it is not; the place's lights kept on the card; and, for a film whose lights are found by rays, how many
 * times each frame is made and gathered, {@code -Dbench.film.times=} (16 unless said). Each frame has a number of its
 * own, counted from the first, so the chances in it are the same each time the film is made.
 */
final class Lamplighter implements AutoCloseable {

    /** How many times a film's frame is made, where its lights are found by rays, unless a run says. */
    private static final int TIMES = 16;

    private final Lighted lighted;
    private final boolean rays;
    private final boolean film;
    private long pictures;

    /** Lights on {@code card}, for a film where {@code film}. */
    Lamplighter(final Card card, final boolean film) {
        this.lighted = new Lighted(card);
        this.rays = card.rays();
        this.film = film;
    }

    /** The way lights light the next frame, as {@code asked} asks: by rays only where the card answers them. */
    Lighting way(final Asked asked) {
        if (!asked.brightness().truly()) {
            return Lighting.GLOW;
        }
        return asked.lighting() == Lighting.RAYS && !rays ? Lighting.NEAREST : asked.lighting();
    }

    /** How many times the next frame is made: for a film by rays of a place that has lights, as many as asked. */
    int times(final Asked asked, final Place place) {
        return film && way(asked) == Lighting.RAYS && !place.lights().isEmpty()
                ? Math.max(1, Integer.getInteger("bench.film.times", TIMES)) : 1;
    }

    /**
     * {@code target} told the lights {@code place} says, where the next frame is lit by them and it says any; none,
     * else, so a place with no lights is drawn exactly as by glow alone.
     */
    void lit(final Target target, final Asked asked, final Place place) {
        target.lit(way(asked) == Lighting.GLOW || place.lights().isEmpty() ? Optional.empty()
                : Optional.of(lighted.told(place.lights())));
    }

    /** How the next frame is lit, the {@code time}th of {@code times} it is made. */
    Framed.Lamped lamped(final Asked asked, final int time, final int times) {
        return new Framed.Lamped(way(asked), time, times, pictures);
    }

    /** The next frame begun on: its number one more. */
    void next() {
        pictures++;
    }

    /** In a few words, the lights there are. */
    String said() {
        return lighted.said();
    }

    @Override
    public void close() {
        lighted.close();
    }
}
