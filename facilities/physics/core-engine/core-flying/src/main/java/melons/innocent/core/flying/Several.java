package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/** Several rotors with fixed blades, each turned as fast as its share of the work wants. */
final class Several implements Lifting {

    private final Craft craft;
    private final MovedBy.Speeds by;
    private final List<Turning> fans = new ArrayList<>();

    Several(final Craft craft, final MovedBy.Speeds by, final List<Spin> spins) {
        this.craft = craft;
        this.by = by;
        for (int k = 0; k < spins.size(); k++) {
            fans.add(new Turning(craft.fans().get(k), craft.disc(k), spins.get(k)));
        }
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
        return Math.pow(Math.max(0, Math.min(craft.watts(), supply.steady())) / by.hovers(), 2.0 / 3);
    }

    @Override
    public Leans leans() {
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
