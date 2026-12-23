package melons.innocent.houses.core;

import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.tenancies.core.Cut;
import melons.innocent.towers.core.Attached;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Side;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Units;
import melons.innocent.towers.core.Where;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A house by geometry alone, of timber and of concrete, of one storey and of two: its frame stands by itself, every
 * post on a bearing; every wall is within the opening it fills and runs into nothing of the frame; the way in is as
 * wide and as high as is said, and nothing stands in it; every window is filled by its pane; the gables close what is
 * under the roof's deck; and there are purlins under the deck all along it.
 */
class HouseTest {

    private final House house = new House();
    private final List<Asked> all = List.of(new Asked(house, Map.of()), new Asked(house, Map.of(house.frame(),
            new Framed.Concrete())), new Asked(house, Map.of(house.floors(), new Floors(2, 300))),
            new Asked(house, Map.of(house.floors(), new Floors(2, 300), house.frame(), new Framed.Concrete(),
                    house.infill(), new Infill.GreyBrick())), new Asked(house, Map.of(house.bays(), new Bays(4, 360,
                    800), house.infill(), new Infill.Adobe(), house.roof(), new Gable(35, 70, 50))));

    private boolean in(final List<Umbrella> solids, final Spot at) {
        // by its box first, as whoever goes about does
        return solids.stream().anyMatch(solid -> solid.bounds().overlaps(new Bounds(at, at)) && solid.form()
                .orElseThrow().off(at).far() < 0);
    }

    /** Everything met of one, in the house's frame. */
    private List<Umbrella> whole(final Asked one) {
        final List<Umbrella> solids = new ArrayList<>(one.own(house.solid(), Fabric.class).solids());
        for (final Attached part : one.attached()) {
            solids.addAll(seated(one, part).solids());
        }
        return solids;
    }

    private Fabric seated(final Asked one, final Attached part) {
        for (final Part kind : Part.values()) {
            if (part.kind().name().equals(kind.kind())) {
                final String[] said = kind.where(part.name()).split(" ");
                return one.fabric(kind, new Where(Side.valueOf(said[0].toUpperCase()), Integer.parseInt(said[1]),
                        Integer.parseInt(said[2]))).seated(part.seat());
            }
        }
        throw new IllegalStateException("no such part: " + part);
    }

    @Test
    void theFrameStandsByItselfEveryPostOnABearingAndNoneBesides() {
        for (final Asked one : all) {
            final Skeleton lines = one.own(house.skeleton(), Skeleton.class);
            final List<Bounds> feet = one.own(house.bears(), Bearings.class).feet();
            assertEquals(lines.across().size() * lines.along().size(), feet.size(), "a bearing to each post");
            final List<Umbrella> frame = one.own(house.solid(), Fabric.class).solids();
            for (final Bounds foot : feet) {
                assertTrue(foot.least().across() >= -lines.wide() - 1e-9 && foot.most().across() <= lines.wide()
                        + 1e-9 && foot.most().along() <= lines.deep() + 1e-9, "within the skeleton: " + foot);
                for (double up = 5; up < lines.levels().getLast(); up += 10) {
                    assertTrue(in(frame, foot.middle().plus(new Spot(0, up, 0))), "a post all the way up over "
                            + foot);
                }
            }
            assertTrue(feet.size() == (one.own(house.frame(), Framed.class).ridged() ? 3 : 2) * lines.across().size());
        }
    }

    @Test
    void everyWallIsWithinTheOpeningItFillsAndRunsIntoNothingOfTheFrame() {
        final Cut cut = new Cut();
        for (final Asked one : all) {
            final List<Bounds> members = one.own(house.solid(), Fabric.class).boxes().stream().map(Panel::box).toList();
            final Skeleton lines = one.own(house.skeleton(), Skeleton.class);
            int walls = 0;
            for (final Attached part : one.attached()) {
                if (part.kind().name().equals(Part.WALL.kind()) || part.kind().name().equals(Part.PANE.kind())) {
                    walls++;
                    for (final Panel piece : seated(one, part).boxes()) {
                        assertTrue(Math.abs(piece.box().least().across()) <= lines.wide() && Math.abs(piece.box()
                                .most().along()) <= lines.deep(), part.name() + " within the house");
                        for (final Bounds member : members) {
                            assertTrue(!cut.into(piece.box(), member), part.name() + ", " + piece.box()
                                    + ", runs into the frame's " + member);
                        }
                    }
                }
            }
            final int sides = 2 * (lines.across().size() - 1) + 2 * (lines.along().size() - 1);
            assertEquals(lines.storeys() * (sides + 2 * (lines.across().size() - 1)) - 1, walls, "a wall to every"
                    + " opening, and a pane to every one of the front and the back but the way in's");
        }
    }

    @Test
    void theWayInIsAsWideAndHighAsIsSaidWithNothingInIt() {
        for (final Asked one : all) {
            final List<Umbrella> solids = whole(one);
            final Skeleton lines = one.own(house.skeleton(), Skeleton.class);
            final Doorway way = one.own(house.doorway(), Doorway.class);
            assertTrue(way.wide() >= 110 && way.high() >= 210);
            final int bay = (lines.across().size() - 1) / 2;
            final double middle = (lines.across().get(bay) + lines.across().get(bay + 1)) / 2;
            for (double x = -way.wide() / 2 + 0.5; x < way.wide() / 2; x += 7) {
                for (double y = 1; y < way.high(); y += 13) {
                    for (double z = lines.deep() + 30; z > lines.deep() - 60; z -= 3) {
                        assertTrue(!in(solids, new Spot(middle + x, y, z)), "in the way: " + x + ", " + y + ", " + z);
                    }
                }
            }
            assertTrue(in(solids, new Spot(middle + way.wide() / 2 + 3, 100, lines.deep()
                    - one.own(house.frame(), Framed.class).post() / 2)), "its surround beside it");
        }
    }

    @Test
    void nobodyGetsInButByTheWayInAndNoDaylightComesInUnderTheRoof() {
        for (final Asked one : all) {
            final List<Umbrella> solids = whole(one);
            final Roofline line = one.line();
            final Skeleton lines = one.own(house.skeleton(), Skeleton.class);
            // straight in at each gable, from the ground to the ridge, something is always met
            for (final int side : new int[] {-1, 1}) {
                for (double z = -line.arris() + 1.3; z < line.arris(); z += 6.53) {
                    for (double y = 1; y < line.under(z) - 0.6; y += 7.3) {
                        assertTrue(met(solids, new Spot(side * (lines.wide() + 5), y, z), new Spot(-side, 0, 0)),
                                "a gap in the " + (side < 0 ? "left" : "right") + " end at " + z + ", " + y);
                    }
                }
                // and at the front and the back, but for the way in
                for (double x = -lines.wide() + 1.3; x < lines.wide(); x += 6.53) {
                    for (double y = 1; y < line.foot(); y += 7.3) {
                        final boolean in = met(solids, new Spot(x, y, side * (lines.deep() + 5)), new Spot(0, 0,
                                -side));
                        final Doorway way = one.own(house.doorway(), Doorway.class);
                        final double middle = lines.across().size() % 2 == 0 ? 0 : lines.across().get(
                                lines.across().size() / 2) + (lines.across().get(1) - lines.across().get(0)) / 2;
                        final boolean door = side > 0 && y < way.high() && Math.abs(x - middle) < way.wide() / 2;
                        assertTrue(in != door, "at the " + (side < 0 ? "back " : "front ") + x + ", " + y);
                    }
                }
            }
        }
    }

    /** Whether anything solid is met within 40 cm of {@code from}, going {@code way}. */
    private boolean met(final List<Umbrella> solids, final Spot from, final Spot way) {
        for (double far = 0; far < 40; far += 0.5) {
            if (in(solids, from.plus(way.times(far)))) {
                return true;
            }
        }
        return false;
    }

    @Test
    void lookingUpFromInsideThePurlinsAreThereUnderTheDeckAboutAMetreApartAllAlongIt() {
        for (final Asked one : all) {
            final Fabric frame = one.own(house.solid(), Fabric.class);
            final List<Umbrella> solids = frame.solids();
            final Roofline line = one.line();
            int across = 0;
            boolean before = false;
            for (double z = 0; z < line.arris(); z += 0.5) {
                // clear of the lines the struts stand on
                final boolean here = in(solids, new Spot(-60, line.under(z) - 5, z)) || in(solids, new Spot(60,
                        line.under(z) - 5, z));
                across += here && !before ? 1 : 0;
                before = here;
            }
            final double apart = line.arris() / line.cosine() / across;
            assertTrue(across >= 2 && apart > 60 && apart < 130, across + " purlins from the ridge, " + apart
                    + " cm apart up the slope");
        }
    }

    @Test
    void eachRoomIsWithinThePostsAndNothingOfTheHouseReachesPastItsBoxes() {
        for (final Asked one : all) {
            final Skeleton lines = one.own(house.skeleton(), Skeleton.class);
            final List<Units.Unit> rooms = one.own(house.units(), Units.class).all();
            assertEquals(lines.storeys(), rooms.size());
            final Roofline line = one.line();
            for (final Umbrella solid : whole(one)) {
                assertTrue(solid.bounds().most().across() <= line.wide() + 1e-6 && solid.bounds().most().along()
                        <= line.eave().along() + 1e-6 && solid.bounds().most().up() <= line.ridge() + 1e-6
                        && solid.bounds().least().up() >= -30, "within the roof's outline: " + solid.bounds());
            }
        }
    }

    @Test
    void aBareFrameAndAHalfBuiltHouseComeOfWhatIsAttachedAlone() {
        final Asked bare = new Asked(house, Map.of(house.enclosed(), new Enclosed(false, false, false)));
        final Asked walled = new Asked(house, Map.of(house.enclosed(), new Enclosed(true, true, false)));
        final Asked whole = all.getFirst();
        assertEquals(List.of(), bare.attached());
        assertEquals(whole.attached().size() - 1, walled.attached().size(), "all but the covering of its roof");
        assertEquals(whole.own(house.solid(), Fabric.class), bare.own(house.solid(), Fabric.class),
                "the frame is the same whatever closes it in");
    }

    @Test
    void whatIsAttachedHoldsToTheLawsOfAnyUmbrellaObject() {
        final Asked one = all.getFirst();
        for (final Part part : List.of(Part.WALL, Part.GABLE, Part.ROOF)) {
            final Attached it = one.attached().stream().filter(at -> at.kind().name().equals(part.kind())).findFirst()
                    .orElseThrow();
            final String[] said = part.where(it.name()).split(" ");
            assertEquals(List.of(), new Laws(new EnclosureInScene(one.fabric(part, new Where(Side.valueOf(said[0]
                    .toUpperCase()), Integer.parseInt(said[1]), Integer.parseInt(said[2]))), it.seat()), 40)
                    .problems(), part.kind());
        }
    }

    @Test
    void whatCannotBeBuiltIsRefusedInWords() {
        assertThrows(IllegalArgumentException.class, () -> new Doorway(90, 215));
        assertThrows(IllegalArgumentException.class, () -> new Gable(10, 60, 40));
        final IllegalStateException shallow = assertThrows(IllegalStateException.class, () -> new Asked(house, Map.of(
                house.floors(), new Floors(2, 300), house.bays(), new Bays(3, 330, 500))).own(house.solid(),
                Fabric.class));
        assertTrue(shallow.getMessage().contains("no room for a stair"), shallow.getMessage());
    }
}
