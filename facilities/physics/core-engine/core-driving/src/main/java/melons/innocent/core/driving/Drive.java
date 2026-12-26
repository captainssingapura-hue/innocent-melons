package melons.innocent.core.driving;

/**
 * A drivetrain, as a value: what turns the throttle into pull at the wheels. Handed how fast the machine goes and what
 * it is told, for so long, it gives the pull and the drivetrain as it then is, its gear and its revs; it keeps
 * nothing else and changes nothing, so a driving engine holds it in its state and steps it as it steps the rest. In
 * metres and seconds.
 */
public interface Drive {

    /** What it pulls with, going {@code speed} metres a second, told {@code told}, for {@code seconds}. */
    Pulled pulled(double speed, Told told, double seconds);

    /** How fast its engine turns, in turns a minute; nought where it says none. */
    double rpm();

    /** The gear as a display shows it. */
    String gear();
}
