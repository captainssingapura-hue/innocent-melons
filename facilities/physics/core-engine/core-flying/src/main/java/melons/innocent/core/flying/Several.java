package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.air.Air;
import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/** Several rotors with fixed blades, each turned as fast as its share of the work wants. */
final class Several implements Lifting {

    private final Craft craft;
    private final MovedBy.Speeds by;
    private final double thick;
    private final double dearer;
    private final List<Turning> fans = new ArrayList<>();

    Several(final Craft craft, final MovedBy.Speeds by, final List<Spin> spins, final double thick) {
        this.craft = craft;
        this.by = by;
        this.thick = thick;
        // the thinner the air, the more of it is blown down, and the more that takes
        this.dearer = Math.sqrt(Air.USUAL / thick);
        for (int k = 0; k < spins.size(); k++) {
            fans.add(new Turning(craft.fans().get(k), craft.disc(k, thick), spins.get(k)));
        }
    }

    @Override
    public double thick() {
        return thick;
    }

    @Override
    public Spot balanced(final Body body) {
        return new Spot(0, 1, 0);
    }

    @Override
    public Spot aside(final Body body) {
        return new Spot(0, 0, 0);
    }

    /** What they lift standing in the air with the power there is for good: going along they need less for it. */
    @Override
    public double most(final Body body, final Supply supply) {
        return Math.pow(Math.max(0, Math.min(craft.watts(), supply.steady())) / by.hovers() / dearer, 2.0 / 3);
    }

    @Override
    public Leans leans(final Supply supply) {
        return new Leans(1, 1);
    }

    @Override
    public double begun(final Body body, final Computer.Wants wants, final boolean stands, final double seconds) {
        double takes = 0;
        for (int k = 0; k < fans.size(); k++) {
            fans.get(k).begun(body, stands ? 0 : by.shares().get(k).of(wants.lifts(), wants.turns()));
            takes += fans.get(k).takes();
        }
        return takes;
    }

    @Override
    public void turned(final Body body, final double share, final double seconds) {
        fans.forEach(fan -> fan.turned(body, share, seconds));
    }

    @Override
    public List<Spin> spins() {
        return fans.stream().map(Turning::spin).toList();
    }
}
