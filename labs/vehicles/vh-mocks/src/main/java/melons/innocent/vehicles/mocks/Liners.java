package melons.innocent.vehicles.mocks;

import java.util.List;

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
}
