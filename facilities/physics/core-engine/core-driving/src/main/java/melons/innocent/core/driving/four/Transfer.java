package melons.innocent.core.driving.four;

/**
 * How a car's weight is shared among its four wheels, worked out from the forces on it, never said: what presses it
 * on the road shared between its axles as it stands; then moved toward the back as its tyres push it along, and
 * toward the front as they hold it back, by that force times its middle's height over its wheelbase; and moved to the
 * outer wheels as they pull it across, by that force times its middle's height over its track, shared between the axles
 * as each resists the body's rolling. An axle can give up no more than its inner wheel carries; what it cannot, the
 * other takes. The four always add up to what presses it on the road.
 *
 * @param car the car
 */
record Transfer(Car car) {

    /**
     * What each wheel carries, the road pressing it with {@code pressed}, its tyres pushing it along with
     * {@code ahead} and across to the right with {@code across}, all in newtons.
     */
    Loads of(final double pressed, final double ahead, final double across) {
        final double whole = Math.max(0, pressed);
        final double front = Math.clamp(whole * car.front() - ahead * car.high() / car.wheelbase(), 0, whole);
        final double rear = whole - front;
        // pulled to the right, the car's weight goes to its left wheels
        final double moved = across * car.high() / car.track();
        double atFront = moved * car.rollFront() / car.roll();
        double atRear = moved - atFront;
        if (Math.abs(atFront) > front / 2) {
            final double kept = Math.copySign(front / 2, atFront);
            atRear += atFront - kept;
            atFront = kept;
        }
        if (Math.abs(atRear) > rear / 2) {
            final double kept = Math.copySign(rear / 2, atRear);
            atFront = Math.clamp(atFront + atRear - kept, -front / 2, front / 2);
            atRear = kept;
        }
        return new Loads(Math.max(0, front / 2 + atFront), Math.max(0, front / 2 - atFront),
                Math.max(0, rear / 2 + atRear), Math.max(0, rear / 2 - atRear));
    }
}
