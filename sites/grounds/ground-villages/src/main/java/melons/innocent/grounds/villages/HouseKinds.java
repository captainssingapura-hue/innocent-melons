package melons.innocent.grounds.villages;

import melons.innocent.core.attributes.Attribute;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.scene.Clad;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.index.Bounds;
import melons.innocent.grounds.core.Housed;
import melons.innocent.houses.core.Bays;
import melons.innocent.houses.core.Clay;
import melons.innocent.houses.core.Enclosed;
import melons.innocent.houses.core.Floors;
import melons.innocent.houses.core.Framed;
import melons.innocent.houses.core.House;
import melons.innocent.houses.core.Infill;
import melons.innocent.houses.walk.Roofs;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * The handful of kinds a village's houses are of: each a village house with a few of its leaves said, worked out once,
 * with the plinth it stands on. A house of a village is one of these where it stands, and nothing of it is worked out
 * again.
 */
public final class HouseKinds {

    /** What of a hundred houses are not whole: a bare frame, and one walled and not roofed. */
    private static final int BARE = 2;
    private static final int UNROOFED = 5;

    private final House house = new House();
    private final List<Matrix.Stood> all = new ArrayList<>();
    private final Stand stand;
    private final List<Umbrella> things;
    private final Map<String, Roofs.Roof> roofs = new HashMap<>();

    public HouseKinds() {
        final Infill brick = new Infill.GreyBrick();
        final Infill white = new Infill.Rendered(0.90, 0.89, 0.85);
        final Infill ochre = new Infill.Rendered(0.78, 0.64, 0.42);
        final Clay red = new Clay(0.50, 0.29, 0.22);
        final Clay dark = new Clay(0.27, 0.28, 0.30);
        final Framed concrete = new Framed.Concrete();
        final Floors two = new Floors(2, 300);
        final Bays small = new Bays(2, 330, 560);
        // of one storey, three bays
        kind("a timber house, rendered", Map.of());
        kind("a timber house of adobe", Map.of(house.infill(), new Infill.Adobe(), house.clay(), dark));
        kind("a concrete house of grey brick, red tiles", Map.of(house.frame(), concrete, house.infill(), brick, house
                .clay(), red));
        // of two storeys
        kind("a concrete house of two storeys, grey brick", Map.of(house.frame(), concrete, house.floors(), two, house
                .infill(), brick));
        kind("a concrete house of two storeys, white", Map.of(house.frame(), concrete, house.floors(), two, house
                .infill(), white, house.clay(), red));
        kind("a timber house of two storeys, ochre", Map.of(house.floors(), two, house.infill(), ochre));
        // of two bays
        kind("a small timber house, boarded", Map.of(house.bays(), small, house.infill(), new Infill.Boards()));
        kind("a small timber house of adobe", Map.of(house.bays(), small, house.infill(), new Infill.Adobe(), house
                .clay(), dark));
        // long
        kind("a timber house of five bays", Map.of(house.bays(), new Bays(5, 330, 750), house.infill(), white));
        // not whole
        kind("a frame of concrete, being built", Map.of(house.frame(), concrete, house.floors(), two, house.enclosed(),
                new Enclosed(false, false, false)));
        kind("a timber house, walled and not roofed", Map.of(house.infill(), brick, house.enclosed(), new Enclosed(true,
                true, false)));
        stand = new Stand(house, new Matrix(new Tower(), all));
        stand.fits(stand.moves());
        things = all.stream().map(this::made).toList();
        new Roofs(stand, house).all().forEach(roof -> roofs.put(roof.house(), roof));
    }

    private void kind(final String said, final Map<Attribute, ValueObject> given) {
        all.add(new Matrix.Stood(house.existence("kind " + (all.size() + 1), new HashMap<>(given)), "kinds", said, 0,
                0));
    }

    /** Which of them a stand-in of a sort is taken as, by a number from nothing to a hundred and one of its own. */
    int of(final Housed standIn, final int share, final int any) {
        if (share < BARE) {
            return 9;
        }
        if (share < UNROOFED) {
            return 10;
        }
        return switch (standIn.house()) {
            case COTTAGE -> any % 3;
            case TWO_STOREYS -> 3 + any % 3;
            case HUT -> 6 + any % 2;
            case LONG_HOUSE -> 8;
        };
    }

    public int count() {
        return all.size();
    }

    /** How high one of them is from the ground it stands on to its top, in centimetres. */
    public double high(final int kind) {
        final Bounds all = things.get(kind).bounds();
        return all.most().up() - all.least().up();
    }

    public String said(final int kind) {
        return all.get(kind).said();
    }

    public Plinth plinth(final int kind) {
        final Skeleton lines = stand.skeleton(all.get(kind));
        return new Plinth(lines.wide(), lines.deep());
    }

    /** One of them as the scene has it, its plinth with it: the same for every house of the kind. */
    Umbrella thing(final int kind) {
        return things.get(kind);
    }

    private Umbrella made(final Matrix.Stood one) {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        parts.put("house", new Umbrella.Fitted(new Frame(), stand.umbrella(one)));
        final Skeleton lines = stand.skeleton(one);
        final Plinth plinth = new Plinth(lines.wide(), lines.deep());
        final List<Bounds> blocks = plinth.blocks();
        for (int block = 0; block < blocks.size(); block++) {
            parts.put(block == 0 ? "plinth" : "step " + block, new Umbrella.Fitted(new Frame(), new Clad(new Plain(
                    blocks.get(block)), spot -> Optional.of(plinth.cover().material()))));
        }
        return new Made(parts);
    }

    /** How one of them is roofed; nothing, where its roof is not covered. */
    Optional<Roofs.Roof> roof(final int kind) {
        return Optional.ofNullable(roofs.get(stand.name(all.get(kind))));
    }

    Stand stand() {
        return stand;
    }

    Matrix.Stood stood(final int kind) {
        return all.get(kind);
    }
}
