package melons.innocent.core.driving;

/**
 * What a drivetrain gives for a tick: itself as it then is, and how hard it pulls the machine along, less what the
 * air and the tyres' rolling take, in metres a second each second; below nought where it holds back.
 *
 * @param drive the drivetrain a tick on
 * @param pull  how hard it pulls
 */
public record Pulled(Drive drive, double pull) {

    public Pulled {
        if (drive == null || !Double.isFinite(pull)) {
            throw new IllegalArgumentException("a drivetrain pulls with something: " + pull);
        }
    }
}
