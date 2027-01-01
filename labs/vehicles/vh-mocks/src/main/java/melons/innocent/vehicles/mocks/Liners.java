package melons.innocent.vehicles.mocks;

import java.util.List;
import java.util.Optional;

import com.example.fxsuite.vulkan.space.Vec3;

/** The shapes of the airliners there are. */
record Liners() {

    /** That of the one with one aisle. */
    Liner singleAisle() {
        final Tube tube = new Tube(List.of(new Tube.Ring(-2_020, 480, 14, 20), new Tube.Ring(-1_700, 443, 74, 82), new
                Tube.Ring(-1_300, 392, 134, 143), new Tube.Ring(-900, 345, 178, 189), new Tube.Ring(-620, 332, 188,
                        200), new Tube.Ring(1_360, 332, 188, 200), new Tube.Ring(1_470, 322, 181, 186), new
                                Tube.Ring(1_545, 311, 164, 161), new Tube.Ring(1_690, 255, 108, 75), new
                                        Tube.Ring(1_760, 247, 70, 53), new Tube.Ring(1_815, 246, 36, 26), new
                                                Tube.Ring(1_830, 248, 6, 5)));
        return new Liner(tube, new Vec3(0, 0, 0), 1, List.of(new Rib(-560, 158, 200, 60, 130), new Rib(-400, 122, 230,
                120, 186), new Rib(330, 122, 236, 120, 190), new Rib(560, 150, 200, 60, 130)), List.of(new Rib(-1_560,
                        470, 560, 26, 10), new Rib(-1_180, 520, 566, 16, 8), new Rib(-960, 528, 536, 6, 4)),
                new Liner.Cabin(-860, 1_150, 50.8, 17, List.of(-1_010.0, 1_215.0), 43, 2, 5), new Liner.Jet(250, 90),
                List.of(new Liner.Wheels("left", 40, 43), new Liner.Wheels("right", 40, 43), new Liner.Wheels("nose",
                        19, 19)), List.of(new Liner.Root(0.09, 1.47, 0.12), new Liner.Root(0.31, 0.86, 0.1)),
                // turned up, narrower and further back the higher they go
                List.of(new Liner.Tip(0, 0, 0, 1, 0), new Liner.Tip(42, 26, 42, 0.82, 0.8), new Liner.Tip(74, 236, 168,
                        0.36, 1.35)), new Vec3(0, 479, -2_024));
    }

    /** That of the one with two, which is light and long-winged. */
    Liner twoAisles() {
        final Tube tube = new Tube(List.of(new Tube.Ring(-3_330, 672, 26, 36), new Tube.Ring(-2_800, 632, 112, 128), new
                Tube.Ring(-2_150, 556, 205, 220), new Tube.Ring(-1_600, 500, 268, 275), new Tube.Ring(-1_150, 477, 288,
                        298), new Tube.Ring(2_250, 477, 288, 298), new Tube.Ring(2_510, 470, 262, 262), new
                                Tube.Ring(2_630, 455, 226, 220), new Tube.Ring(2_820, 396, 152, 128), new
                                        Tube.Ring(2_895, 380, 92, 88), new Tube.Ring(2_938, 372, 46, 46), new
                                                Tube.Ring(2_950, 371, 8, 8)));
        return new Liner(tube, new Vec3(0, 203, 1_085), 1.4,
                // wide enough for four wheels of a leg to be folded away on either side
                List.of(new Rib(-950, 205, 290, 90, 200), new Rib(-560, 166, 390, 330, 352), new Rib(240, 166, 390, 330,
                        352), new Rib(880, 166, 336, 190, 290), new Rib(1_240, 200, 290, 90, 200)),
                List.of(new Rib(-2_760, 700, 756, 34, 14), new Rib(-2_420, 715, 812, 28, 9), new Rib(-2_020, 740, 806,
                                20, 7), new Rib(-1_650, 755, 778, 8, 4)),
                new Liner.Cabin(-1_620, 2_080, 61, 23.5, List.of(-1_740.0, -640.0, 960.0, 2_130.0), 53, 2, 4), new
                        Liner.Jet(400, 145),
                List.of(new Liner.Wheels("left", 53, 65), new Liner.Wheels("right", 53, 65), new Liner.Wheels("nose",
                        38, 26)), List.of(new Liner.Root(0.09, 1.52, 0.12), new Liner.Root(0.3, 0.88, 0.1)),
                // drawn out and swept back further
                List.of(new Liner.Tip(0, 0, 0, 1, 0), new Liner.Tip(75, 9, 72, 0.7, 0), new Liner.Tip(146, 21, 178,
                        0.2, 0)), new Vec3(0, 671, -3_326));
    }

    /** That of the largest with two engines, longer and wider still, with a door more. */
    Liner bigTwin() {
        final Tube tube = new Tube(List.of(new Tube.Ring(-3_926, 734, 26, 36), new Tube.Ring(-3_350, 690, 116, 132), new
                Tube.Ring(-2_650, 608, 212, 228), new Tube.Ring(-2_050, 548, 280, 286), new Tube.Ring(-1_550, 520, 310,
                        310), new Tube.Ring(2_760, 520, 310, 310), new Tube.Ring(3_020, 512, 281, 272), new
                                Tube.Ring(3_140, 497, 242, 229), new Tube.Ring(3_330, 438, 162, 133), new
                                        Tube.Ring(3_405, 422, 98, 91), new Tube.Ring(3_448, 414, 49, 48), new
                                                Tube.Ring(3_460, 413, 8, 8)));
        return new Liner(tube, new Vec3(0, 246, 1_595), 1.48,
                List.of(new Rib(-1_100, 236, 325, 95, 210), new Rib(-680, 196, 425, 355, 378), new Rib(300, 196, 425,
                        355, 378), new Rib(1_000, 196, 370, 205, 312), new Rib(1_400, 232, 325, 95, 210)),
                List.of(new Rib(-3_360, 760, 818, 36, 14), new Rib(-3_020, 775, 874, 30, 9), new Rib(-2_620, 800, 868,
                        22, 7), new Rib(-2_200, 815, 838, 9, 4)),
                new Liner.Cabin(-2_150, 2_590, 53.3, 19, List.of(-2_270.0, -1_150.0, 150.0, 1_400.0, 2_640.0), 53, 2,
                        4), new Liner.Jet(490, 170),
                List.of(new Liner.Wheels("left", 53, 70), new Liner.Wheels("right", 53, 70), new Liner.Wheels("nose",
                        43, 30)), List.of(new Liner.Root(0.09, 1.52, 0.12), new Liner.Root(0.3, 0.88, 0.1)),
                List.of(new Liner.Tip(0, 0, 0, 1, 0), new Liner.Tip(100, 12, 95, 0.7, 0), new Liner.Tip(195, 28, 235,
                        0.2, 0)), new Vec3(0, 733, -3_922));
    }

    /** That of the one with a hump, which its flight deck is in. */
    Liner humped() {
        final Tube hump = new Tube(List.of(new Tube.Ring(-250, 640, 120, 150), new Tube.Ring(100, 680, 215, 220), new
                Tube.Ring(500, 718, 268, 270), new Tube.Ring(800, 734, 283, 285), new Tube.Ring(1_000, 737, 285, 288),
                new Tube.Ring(2_520, 737, 285, 288), new Tube.Ring(2_801, 734, 262, 262), new Tube.Ring(2_921, 719, 226,
                        220), new Tube.Ring(3_111, 660, 152, 128), new Tube.Ring(3_230, 590, 158, 126), new Tube.Ring(
                                3_350, 520, 116, 88), new Tube.Ring(3_425, 490, 40, 30)));
        final Tube main = new Tube(List.of(new Tube.Ring(-3_950, 660, 28, 40), new Tube.Ring(-3_300, 675, 135, 150), new
                Tube.Ring(-2_600, 610, 225, 245), new Tube.Ring(-2_000, 555, 295, 308), new Tube.Ring(-1_450, 525, 325,
                        325), new Tube.Ring(2_050, 525, 325, 325), new Tube.Ring(2_450, 500, 305, 262), new Tube.Ring(
                                2_720, 468, 288, 228), new Tube.Ring(3_050, 450, 246, 202), new Tube.Ring(3_300, 442,
                                        190, 172), new Tube.Ring(3_430, 436, 120, 114), new Tube.Ring(3_475, 432, 66,
                                                64),
                new Tube.Ring(3_490, 431, 8, 8)));
        return new Liner(hump, new Vec3(0, 470, 1_376), 1.4,
                List.of(new Rib(-1_150, 226, 315, 100, 220), new Rib(-720, 186, 425, 370, 392), new Rib(420, 186, 425,
                        370, 392), new Rib(1_250, 186, 360, 215, 325), new Rib(1_700, 222, 315, 100, 220)),
                List.of(new Rib(-3_250, 790, 834, 40, 15), new Rib(-2_850, 800, 896, 34, 10), new Rib(-2_450, 820, 898,
                        24, 8), new Rib(-2_050, 845, 878, 10, 4)),
                List.of(new Liner.Cabin(300, 2_600, 50.8, 17, List.of(1_250.0), 48, 3, 5)), new Liner.Jet(390, 140),
                List.of(new Liner.Wheels("left", 48, 62), new Liner.Wheels("right", 48, 62), new Liner.Wheels(
                        "left body", 48, 62), new Liner.Wheels("right body", 48, 62), new Liner.Wheels("nose", 48, 36)),
                List.of(new Liner.Root(0.11, 1.4, 0.12), new Liner.Root(0.33, 0.92, 0.1)),
                List.of(new Liner.Tip(0, 0, 0, 1, 0), new Liner.Tip(95, 14, 118, 0.65, 0), new Liner.Tip(190, 30, 265,
                        0.18, 0)), new Vec3(0, 660, -3_946), Optional.of(new Liner.Hull(main, new Liner.Cabin(-2_150,
                                2_420, 50.8, 18, List.of(-2_270.0, -1_250.0, -150.0, 900.0, 2_250.0), 53, 2, 4))));
    }

    /** That of the one with two decks from end to end, its flight deck between them. */
    Liner twoDecked() {
        final Tube tube = new Tube(List.of(new Tube.Ring(-3_640, 790, 30, 44), new Tube.Ring(-3_000, 752, 150, 180), new
                Tube.Ring(-2_350, 690, 255, 290), new Tube.Ring(-1_800, 648, 325, 370), new Tube.Ring(-1_350, 630, 357,
                        420), new Tube.Ring(2_150, 630, 357, 420), new Tube.Ring(2_600, 602, 342, 385), new
                                Tube.Ring(2_861, 570, 318, 335), new Tube.Ring(2_981, 545, 290, 290), new
                                        Tube.Ring(3_165, 490, 215, 200), new Tube.Ring(3_265, 465, 150, 135), new
                                                Tube.Ring(3_325, 452, 78, 72), new Tube.Ring(3_350, 450, 10, 10)));
        return new Liner(tube, new Vec3(0, 355, 1_436), 1.5,
                List.of(new Rib(-1_350, 226, 420, 100, 230), new Rib(-850, 172, 520, 400, 425), new Rib(700, 172, 520,
                        400, 425), new Rib(1_350, 180, 420, 230, 345), new Rib(1_800, 222, 355, 100, 230)),
                List.of(new Rib(-3_050, 880, 945, 42, 15), new Rib(-2_700, 900, 1_010, 36, 10), new Rib(-2_250, 940,
                        1_035, 26, 8), new Rib(-1_800, 985, 1_022, 10, 4)),
                List.of(new Liner.Cabin(-2_250, 2_480, 53.3, 19, 0.07, List.of(-2_330.0, -1_250.0, -50.0, 1_250.0,
                        2_420.0), 53, 3.5, 4.73), new Liner.Cabin(-2_150, 2_300, 53.3, 17, 0.6, List.of(-1_900.0, 300.0,
                                2_050.0), 53, 1.3, 2.93)), new Liner.Jet(440, 155),
                List.of(new Liner.Wheels("left", 50, 66), new Liner.Wheels("right", 50, 66), new Liner.Wheels(
                        "left body", 48, 66), new Liner.Wheels("right body", 48, 66), new Liner.Wheels("nose", 45, 40)),
                List.of(new Liner.Root(0.09, 1.25, 0.12), new Liner.Root(0.32, 0.93, 0.1)),
                List.of(new Liner.Tip(0, 0, 0, 1, 0), new Liner.Tip(60, 9, 55, 0.8, 0), new Liner.Tip(90, 14, 115, 0.5,
                        0)), new Vec3(0, 790, -3_636), Optional.empty());
    }
}
