package com.example.fxsuite.building;

import com.example.fxsuite.avatar.build.Solid;
import melons.innocent.lifts.spec.Car;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Doorway;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Well;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a building keeps to what it says of a well: its shafts empty, every opening clear through its wall with floor
 * before it to stand on, and the shafts closed everywhere else. It is geometry alone, and all that is asked of a
 * building: whatever lift is put in a well that holds to this stays within the shafts and the openings, which is for
 * the lift to show.
 *
 * @param well   the well
 * @param solids what the building is made of
 */
public record WellHeld(Well well, List<Solid> solids) {

    /** How far before an opening there is to be floor, and how high and deep room to stand, in centimetres. */
    private static final double FLOOR = 100;
    private static final double TALL = 200;
    private static final double DEEP = 64;
    /** How far off a floor's top or a wall's face it is asked whether it is there. */
    private static final double IN = 1;
    private static final double THIN = 0.2;

    /** Every way in which it does not, in words, each of one kind told once; nothing, where it keeps to all. */
    public List<String> problems() {
        final List<Deriving.Placed> lifts;
        try {
            lifts = new Deriving(well.bank()).lifts();
        } catch (final IllegalArgumentException refused) {
            return List.of(well.name() + ": " + refused.getMessage());
        }
        final Lift first = lifts.getFirst().lift();
        final double low = first.landings().getFirst().high() - Car.FLOOR;
        final double top = first.landings().getLast().high();
        final double wide = well.bank().shaft().wide() / 2 + well.wall();
        final double deep = well.bank().shaft().deep() / 2;
        final Hull round = new Hull(new double[] {-wide, low - IN, -deep - well.wall()}, new double[] {wide,
                top + TALL + Math.min(well.bank().shaft().over(), first.car().high()), deep + well.wall() + FLOOR});
        final List<Hull> near = solids.stream().map(this::here).filter(solid -> solid.near(round)).toList();
        final List<String> problems = new ArrayList<>();
        for (int at = 0; at < lifts.size(); at++) {
            shaft(lifts.get(at), "lift " + (at + 1), low, near, problems);
        }
        closed(lifts, near, problems);
        return problems.stream().map(problem -> well.name() + ": " + problem).toList();
    }

    /** {@code solid} as it lies to the well, its shafts' middle at nothing and its doors toward along. */
    private Hull here(final Solid solid) {
        final double turned = Math.toRadians(well.turned());
        final double cos = Math.cos(turned);
        final double sin = Math.sin(turned);
        return new Hull(solid.corners().stream().map(corner -> {
            final double across = corner.across() - well.across();
            final double along = corner.along() - well.along();
            return new double[] {cos * across - sin * along, corner.up(), sin * across + cos * along};
        }).toList());
    }

    /** One lift's shaft, and its openings. */
    private void shaft(final Deriving.Placed placed, final String lift, final double low, final List<Hull> near,
                       final List<String> problems) {
        final Lift is = placed.lift();
        final double half = is.shaft().wide() / 2;
        final double deep = is.shaft().deep() / 2;
        final double top = is.landings().getLast().high() + is.car().high() + Car.ROOF;
        if (met(near, new Hull(new double[] {placed.across() - half, low, -deep},
                new double[] {placed.across() + half, top, deep}))) {
            problems.add("there is something in the shaft of " + lift);
        }
        final Doorway hole = is.opening();
        final double left = placed.across() + hole.middle() - hole.wide() / 2;
        final double right = left + hole.wide();
        final double face = deep + well.wall();
        final Covered floor = new Covered(near);
        final List<String> barred = new ArrayList<>();
        final List<String> bare = new ArrayList<>();
        for (final Landing landing : is.landings()) {
            final double high = landing.high();
            if (met(near, new Hull(new double[] {left, high, deep}, new double[] {right, high + hole.high(), face}))
                    || met(near, new Hull(new double[] {left, high + IN, face},
                    new double[] {right, high + Math.min(TALL, hole.high()), face + DEEP}))) {
                barred.add(landing.name());
            }
            // what is level with the ground has the ground before it
            if (Math.abs(high) > IN && floor.gap(new Hull(new double[] {left, high - IN - THIN, deep},
                    new double[] {right, high - IN, face + FLOOR})).isPresent()) {
                bare.add(landing.name());
            }
        }
        if (!barred.isEmpty()) {
            problems.add("the openings of " + lift + " are not clear at " + String.join(", ", barred));
        }
        if (!bare.isEmpty()) {
            problems.add("there is no floor before " + lift + " at " + String.join(", ", bare));
        }
    }

    private boolean met(final List<Hull> near, final Hull box) {
        return near.stream().anyMatch(solid -> solid.meets(box));
    }

    /** The shafts' four sides, all the way that anybody can come to them, but for the openings. */
    private void closed(final List<Deriving.Placed> lifts, final List<Hull> near, final List<String> problems) {
        final Lift first = lifts.getFirst().lift();
        final double wide = well.bank().shaft().wide() / 2;
        final double deep = well.bank().shaft().deep() / 2;
        final double low = first.landings().getFirst().high();
        final double high = first.landings().getLast().high() + first.opening().high();
        final List<Hull> front = new ArrayList<>(near);
        for (final Deriving.Placed placed : lifts) {
            final double left = placed.across() + first.opening().middle() - first.opening().wide() / 2;
            first.landings().forEach(landing -> front.add(new Hull(new double[] {left, landing.high(), deep},
                    new double[] {left + first.opening().wide(), landing.high() + first.opening().high(),
                            deep + well.wall()})));
        }
        // each lift by itself: what is between two may be behind the face of the wall, and closes them all the same
        final double half = first.shaft().wide() / 2;
        lifts.forEach(placed -> open("front", new Covered(front), new double[] {placed.across() - half, low, deep + IN},
                new double[] {placed.across() + half, high, deep + IN + THIN}, problems));
        final Covered walls = new Covered(near);
        open("back", walls, new double[] {-wide, low, -deep - IN - THIN}, new double[] {wide, high, -deep - IN},
                problems);
        open("left", walls, new double[] {-wide - IN - THIN, low, -deep}, new double[] {-wide - IN, high, deep},
                problems);
        open("right", walls, new double[] {wide + IN, low, -deep}, new double[] {wide + IN + THIN, high, deep},
                problems);
    }

    private void open(final String side, final Covered walls, final double[] least, final double[] most,
                      final List<String> problems) {
        walls.gap(new Hull(least, most)).ifPresent(gap -> problems.add(String.format(
                "its shafts are open at the %s, from %.0f to %.0f cm up", side, gap.least()[1], gap.most()[1])));
    }
}
