package melons.innocent.glm.rider;

/**
 * A figure kept on the motorcycle as it is asked to ride: sat afresh only where which figure it is, how tall it
 * stands, how far under its feet its footwear rests or how far the bars are turned has changed; otherwise only leaned
 * with it, since leaning the motorcycle carries its rider along and asks nothing new of how it sits.
 */
public final class Mounted {

    private final BikeRidden bike;
    private final Seated seated;
    private Asked asked;
    private Sitting sitting;
    private Ride ride;

    /** What was last asked of it. */
    private record Asked(int figure, double tall, double steer, double lean, double under) {
    }

    /** A figure kept on {@code bike}, seated as {@code seated} seats it. */
    public Mounted(final BikeRidden bike, final Seated seated) {
        this.bike = bike;
        this.seated = seated;
    }

    /**
     * The motorcycle ridden by figure {@code figure}, {@code tall} cm tall, in footwear {@code under} cm deep under
     * its feet, the bars turned {@code steer} and the whole leaned {@code lean}, degrees.
     */
    public Ride ride(final int figure, final double tall, final double steer, final double lean, final double under) {
        final Asked now = new Asked(figure, tall, steer, lean, under);
        if (asked == null || asked.tall() != tall || asked.steer() != steer || asked.figure() != figure
                || asked.under() != under) {
            final Places places = bike.places(steer);
            final Seating seating = new Seating(places.seat(), tall);
            sitting = seated.sat(seating, places, under);
            ride = new Ride(bike, steer, lean, figure, sitting, seating);
        } else if (!now.equals(asked)) {
            ride = new Ride(bike.leaned(lean), bike.each(steer), figure, ride.rig(), ride.placed());
        }
        asked = now;
        return ride;
    }

    /** How it last sat; nothing before it is first asked to ride. */
    public Sitting sitting() {
        return sitting;
    }
}
