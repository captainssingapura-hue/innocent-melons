package melons.innocent.frame.truck.spec;

/**
 * What the rod that keeps a truck's rear axle from going aside is hinged in: two ears on a plate bolted inside the left
 * rail's web, the bolt through them along the truck. In centimetres.
 *
 * @param name  what it is called
 * @param along where it is along the frame, ahead of the front axle
 * @param out   how far to the left its bolt is
 * @param up    how high that is over the ground
 * @param apart how far apart its ears are
 * @param round how much ear there is round the bolt
 * @param bolt  how far round the bolt's hole is
 */
public record RodMount(String name, double along, double out, double up, double apart, double round, double bolt) {
}
