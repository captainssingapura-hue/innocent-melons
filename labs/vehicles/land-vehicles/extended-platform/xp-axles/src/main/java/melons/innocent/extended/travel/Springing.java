package melons.innocent.extended.travel;

/**
 * How hard an axle's springs push back, of whichever kind it is: said for both wheels together, as an anti-roll bar or
 * an axle from wheel to wheel makes each feel what the other does.
 */
public interface Springing {

    /** How hard each wheel is pushed down and the vehicle up, in newtons. */
    record Pushed(double left, double right) {
    }

    /** With the left wheel {@code left} centimetres up from where it stands, against the vehicle, and the right one. */
    Pushed at(double left, double right);
}
