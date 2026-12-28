package melons.innocent.frame.truck.spec;

/**
 * A plate bolted to the outer side of a truck's rail with a stud out of it, a damper's upper eye on the stud; said as
 * the right one. In centimetres.
 *
 * @param name  what it is called
 * @param along where its stud is along the frame, ahead of the front axle
 * @param out   how far out the middle of the eye on it is
 * @param up    how high it is over the ground
 * @param eye   how wide the eye on it is, with what is left either side
 * @param stud  how far round the stud is
 */
public record StudBracket(String name, double along, double out, double up, double eye, double stud) {
}
