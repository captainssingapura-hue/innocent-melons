package melons.innocent.glm.rider;

/**
 * How easily a seated figure holds itself, joint by joint, in degrees: where its solver begins it and what it draws
 * each joint back toward ({@link Seated}). Its hips forward and apart, its knees bent, its arms forward and out from
 * its sides, its elbows bent. Astride a motorcycle unless said; a car's seat or a chair would say its own.
 *
 * @param hip    how far forward its hips are held
 * @param spread how far apart
 * @param knee   how far its knees are bent
 * @param arm    how far forward its arms are held
 * @param armOut how far out from its sides
 * @param elbow  how far its elbows are bent
 */
public record Ease(double hip, double spread, double knee, double arm, double armOut, double elbow) {

    /** Astride: the hips well forward and a little apart, the knees bent square, the arms ahead and a little out. */
    public Ease() {
        this(70, 15, 90, 40, 15, 30);
    }
}
