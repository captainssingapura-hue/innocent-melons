package melons.innocent.frame.axles;

import melons.innocent.extended.corner.Hub;

/**
 * How big what drives a steered live axle's wheels is: the gears in its case, the shafts in its tubes, the joint each
 * bends in where its wheel is steered, and what locks a hub to its shaft. In centimetres.
 *
 * @param gears its gears
 * @param joint its joints
 * @param shaft its shafts
 * @param lock  what locks its hubs to them
 */
public record AxleDrive(Gears gears, Joint joint, Shaft shaft, Lock lock) {

    /**
     * The pinion and the crown wheel it turns. Their teeth are not drawn.
     *
     * @param crown  how far round the crown wheel is
     * @param face   how far in its teeth begin
     * @param teeth  how many it has
     * @param driven how many the pinion has
     * @param big    how far round the pinion is at its big end, under the crown wheel's rim
     * @param small  how far round at its small one
     * @param bar    how far round its shaft is
     */
    public record Gears(double crown, double face, int teeth, int driven, double big, double small, double bar) {

        /** How many times the propeller shaft goes round to the wheels' once. */
        public double ratio() {
            return (double) teeth / driven;
        }
    }

    /**
     * A joint: a cross, a fork on it from each shaft.
     *
     * @param apart how far apart a fork's ears are, inside
     * @param ear   how thick those are
     * @param tip   how far round their tips are
     * @param cap   how far round the caps the cross turns in are
     * @param wide  how wide the forks are
     * @param reach how far from the joint's middle they reach
     */
    public record Joint(double apart, double ear, double tip, double cap, double wide, double reach) {

        /** How far from the middle anything of it is, however it turns. */
        double sweep() {
            return Math.hypot(apart / 2 + ear, Math.max(tip, wide / 2));
        }
    }

    /**
     * A wheel's two shafts, the one in the axle's tube and the stub beyond the joint.
     *
     * @param round  how far round they are
     * @param inner  how far out of the gears' middle the one in the tube begins
     * @param stub   how far from the joint's middle the stub reaches
     * @param sealed how far round the hole at the tube's end is
     * @param hole   how far round the hole through the wheel's carrier is, the fork turning in it
     */
    public record Shaft(double round, double inner, double stub, double sealed, double hole) {
    }

    /**
     * What locks a hub to its stub shaft: a sleeve on the stub's splines in the hub's mouth, and its cap.
     *
     * @param bore   the hub's hole
     * @param flange how far round the cap is where it is bolted on
     * @param cap    how far round it is beyond
     * @param out    how far out of the hub's face it stands
     * @param wheel  how far round the hole in the wheel's centre it stands in is
     */
    public record Lock(Hub.Bore bore, double flange, double cap, double out, double wheel) {
    }

    /**
     * The heavy pickup's. Listed for one: its crown wheel, 9 3/4 inches across; its pinion's shaft, 1.62; its shafts, 1
     * 1/2 inches across with 35 splines; its joints, 3 inches between their forks' ears with caps 1 3/8 across; and its
     * stubs, 8 inches long by one listing, though two say 7.03. The teeth are as many as give the rear axle's 3.73. The
     * rest is chosen.
     */
    public AxleDrive() {
        this(new Gears(12.38, 8.4, 41, 11, 3.95, 2.6, 2.06), new Joint(7.62, 1.35, 2.4, 1.746, 4.6, 5.5),
                new Shaft(1.905, 1.7, 20.32, 2.5, 6.2), new Lock(new Hub.Bore(2.1, 3.7, 3.6), 5.6, 4.3, 5.4, 6.2));
    }
}
