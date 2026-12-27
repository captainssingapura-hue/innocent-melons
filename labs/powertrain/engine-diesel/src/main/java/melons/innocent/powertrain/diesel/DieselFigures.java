package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.powertrain.parts.BearingShells;
import melons.innocent.powertrain.parts.CrankshaftFigures;
import melons.innocent.powertrain.parts.CylinderLiner;
import melons.innocent.powertrain.parts.GudgeonPin;
import melons.innocent.powertrain.parts.MainBearingCap;
import melons.innocent.powertrain.parts.OnCrank;
import melons.innocent.powertrain.parts.PistonFigures;
import melons.innocent.powertrain.parts.RodFigures;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * What a truck's diesel is made to, one bank of cylinders standing over its crank, in centimetres: its cylinders, its
 * crank, and each of its other parts' own figures. It is drawn as it stands in a truck: across to the right, up from
 * the crank's axis, and ahead from its block's rear face, its first cylinder at the front.
 *
 * @param name      what it is called
 * @param cylinders its cylinders
 * @param crank     its crank
 * @param bearings  what its crank turns in
 * @param rod       its connecting rods
 * @param piston    its pistons
 * @param pin       its pistons' pins
 * @param liner     what they run in, each standing on a step low on its outside, water round all of it above that
 * @param casting   how its block is cast
 */
public record DieselFigures(String name, Cylinders cylinders, Crank crank, Bearings bearings, RodFigures rod,
                            PistonFigures piston, GudgeonPin pin, CylinderLiner liner, Casting casting) {

    /**
     * Its cylinders.
     *
     * @param bore        how far across each is
     * @param stroke      how far a piston goes
     * @param spacing     how far apart they are
     * @param rod         how long a rod is, from the middle of one end to the middle of the other
     * @param compression how many times smaller the air in one is pressed
     * @param gap         how far a piston at its top stays from the head
     * @param order       their numbers in the order they fire, the first at the front
     * @param throwsAt    how far round each one's crankpin is past straight up at rest, the way the crank turns
     */
    public record Cylinders(double bore, double stroke, double spacing, double rod, double compression, double gap,
                            List<Integer> order, List<Double> throwsAt) {
        public Cylinders {
            order = List.copyOf(order);
            throwsAt = List.copyOf(throwsAt);
            if (order.size() != throwsAt.size() || compression <= 1 || spacing <= bore) {
                throw new IllegalArgumentException("a crankpin and a turn to fire for each cylinder, each apart");
            }
        }

        /** How many there are. */
        public int count() {
            return order.size();
        }

        /** What one sweeps, in cubic centimetres. */
        public double swept() {
            return Math.PI * bore * bore / 4 * stroke;
        }

        /** What a piston's crown has to hold, so its air is pressed as small as it should be, less what is over it. */
        public double bowl() {
            return swept() / (compression - 1) - gap * Math.PI * bore * bore / 4;
        }
    }

    /**
     * What its crank turns in: shells round each journal, in its block and a cap, and in its rods' big ends.
     *
     * @param main the shells round a main journal
     * @param rod  the shells round a crankpin
     * @param cap  a main bearing's cap
     */
    public record Bearings(BearingShells main, BearingShells rod, MainBearingCap cap) {
    }

    /**
     * Its crank.
     *
     * @param main    how far round a main journal is
     * @param pin     how far round a crankpin is
     * @param along   how long either is, between its webs
     * @param cheeks  how its webs go round them
     * @param balance what balances it
     * @param nose    its nose ahead of its block, the longer way from its first bearing to where its bolts' holes begin
     * @param ahead   the end of its nose, holed for what is bolted on it: from the block's front face on
     * @param behind  how far round the length behind its last bearing is
     * @param flange  what its flywheel is bolted to, from the block's rear face on
     * @param round   how many flat sides it is round in
     * @param made    what it is made of
     */
    public record Crank(double main, double pin, double along, CrankshaftFigures.Cheeks cheeks, Balance balance,
                        double nose, OnCrank.Bolted ahead, double behind, OnCrank.Bolted flange, int round, Made made) {
    }

    /**
     * What balances its crank: a weight on some of its webs.
     *
     * @param weights each web's that has one, from nought at the front, two to a cylinder
     */
    public record Balance(Map<Integer, CrankshaftFigures.Weight> weights) {
        public Balance {
            weights = new TreeMap<>(weights);
        }

        /** The weight on web {@code web}, if it has one. */
        public Optional<CrankshaftFigures.Weight> on(final int web) {
            return Optional.ofNullable(weights.get(web));
        }

        /** How far from the crank's middle they reach. */
        public double reach() {
            return weights.values().stream().mapToDouble(CrankshaftFigures.Weight::reach).max().orElse(0);
        }
    }

    /** How high its block's top is over its crank: as high as a piston comes. */
    public double deck() {
        return cylinders.stroke() / 2 + cylinders.rod() + piston.pin();
    }

    /** How high its head's face is: as far over its block as its gasket is thick, which its pistons stay under. */
    public double face() {
        return deck() + cylinders.gap();
    }

    /** How long its block is. */
    public double length() {
        return cylinders.count() * cylinders.spacing() + 2 * casting.end();
    }

    /** What it sweeps, in litres. */
    public double litres() {
        return cylinders.count() * cylinders.swept() / 1000;
    }

    /** How far ahead of its block's rear face cylinder {@code k} is, from nought at the front. */
    public double along(final int k) {
        return casting.end() + cylinders.spacing() * (cylinders.count() - k - 0.5);
    }

    /** How far ahead main bearing {@code j} is, from nought at the front, one more than there are cylinders. */
    public double main(final int j) {
        return casting.end() + cylinders.spacing() * (cylinders.count() - j);
    }
}
