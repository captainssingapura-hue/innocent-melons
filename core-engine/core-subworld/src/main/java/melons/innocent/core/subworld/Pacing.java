package melons.innocent.core.subworld;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * A walking engine, as one is bound to a kind of sub-world paired with walking: given a walker on its feet, how it
 * is asked to go, the surface it is on and whether there is room, where it is a tick later, or that it has left
 * its surface. It keeps nothing between ticks and asks nothing but what it is handed.
 */
public interface Pacing {

    /**
     * What a walker is asked at a tick, over the ground: how fast it is to go across and along, in centimetres a
     * second, the way it faces already reckoned in.
     *
     * @param wanted how it is to go, across and along
     */
    record Asked(Spot wanted) {
    }

    /**
     * How big the walker is, and how high a step it takes.
     *
     * @param wide  how wide and deep it is, in centimetres
     * @param tall  how tall
     * @param steps how high a rise it steps up or down without leaving its surface
     */
    record Figure(double wide, double tall, double steps) {

        /** The box it takes up with its feet at {@code feet}, from a step over them, so a low rise does not bar. */
        public Bounds box(final Spot feet) {
            return new Bounds(feet.plus(new Spot(-wide / 2, steps, -wide / 2)),
                    feet.plus(new Spot(wide / 2, tall, wide / 2)));
        }

        /** All it could reach into in a tick in which its feet go no further than {@code reach}, any way. */
        public Bounds perimeter(final Spot feet, final double reach) {
            return new Bounds(feet.plus(new Spot(-wide / 2 - reach, -reach, -wide / 2 - reach)),
                    feet.plus(new Spot(wide / 2 + reach, tall + reach, wide / 2 + reach)));
        }
    }

    /** The walker {@code seconds} later: still on {@code on}, or having left it. */
    Paced paced(Trod now, Asked asked, Figure figure, Walkable on, Room room, double seconds);
}
