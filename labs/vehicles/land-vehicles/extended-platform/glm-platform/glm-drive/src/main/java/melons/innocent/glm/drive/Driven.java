package melons.innocent.glm.drive;

/** A vehicle being driven, as its instruments and its sound know it, whatever makes it go. */
public interface Driven {

    /** How fast its engine turns, in turns a minute. */
    double rpm();

    /** How fast that idles. */
    double idle();

    /** Its red line. */
    double redline();

    /** How fast it goes, in kilometres an hour. */
    double kmh();

    /** The gear as a dashboard shows it: N in neutral, else the gear it is in or going into. */
    String gear();

    /** Whether the gearbox changes by itself. */
    boolean automatic();

    /** The speed the cruise control holds, in kilometres an hour; below nought when it is not set. */
    double cruise();

    /** The throttle the cylinders get, for its sound: less or none while it changes gear or the limiter cuts. */
    double firing();

    /** How hard the engine works, for its sound. */
    double load();
}
