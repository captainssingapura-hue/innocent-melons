package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.SplittableRandom;

/**
 * So many towers, no two alike, the same every time: each of some footprint, height, core, envelope, top and corners,
 * so far built and with so much of its glass gone, by chance from one seed. In rows of twenty, 75 m apart. For
 * finding out what many towers cost; each says only its settings, and nothing was written for any of them.
 */
public record Varied(Tower tower, int count) {

    private static final long SEED = 1964;
    private static final int ROW = 20;
    private static final double APART = 7_500;

    public List<Matrix.Stood> stood() {
        final SplittableRandom chance = new SplittableRandom(SEED);
        final List<Envelope> envelopes = List.of(new Envelope.CurtainWall(), new Envelope.Banded(),
                new Envelope.Punched(), new Envelope.Finned());
        final List<Matrix.Stood> stood = new ArrayList<>();
        for (int at = 0; at < count; at++) {
            final int across = 3 + chance.nextInt(6);
            final int along = 3 + chance.nextInt(6);
            final double bay = 400 + 50 * chance.nextInt(5);
            final Map<Attribute, ValueObject> given = new HashMap<>();
            given.put(tower.footprint(), new Footprint(across, along, bay));
            given.put(tower.storeys(), new Storeys(4 + chance.nextInt(40), 400 + 50 * chance.nextInt(4),
                    300 + 30 * chance.nextInt(5)));
            given.put(tower.core(), new CoreSize(Math.min(1_000, (across - 2) * bay), Math.min(1_000,
                    (along - 2) * bay)));
            given.put(tower.envelope(), envelopes.get(chance.nextInt(envelopes.size())));
            given.put(tower.built(), built(chance));
            given.put(tower.top(), chance.nextInt(2) == 0 ? new Top.Coping() : new Top.Cornice());
            given.put(tower.corners(), chance.nextInt(2) == 0 ? new Corners.Plain() : new Corners.Stones());
            given.put(tower.status(), new Status.Scattered(new Status.All(new Intact()),
                    chance.nextInt(2) * chance.nextDouble(0.4), at, new Unglazed()));
            stood.add(new Matrix.Stood(tower.existence("varied " + (at + 1), given), "varied", "one of " + count,
                    (at % ROW - ROW / 2) * APART, (at / ROW) * APART));
        }
        return stood;
    }

    /** Whole, half the time; else its core so far on, and its frame and its envelope each as far or less. */
    private Built built(final SplittableRandom chance) {
        if (chance.nextInt(2) == 0) {
            return new Built(1);
        }
        final double core = chance.nextDouble(0.3, 1);
        final double frame = chance.nextInt(3) == 0 ? core * chance.nextDouble() : core;
        return new Built(core, frame, chance.nextInt(3) == 0 ? frame * chance.nextDouble() : frame);
    }
}
