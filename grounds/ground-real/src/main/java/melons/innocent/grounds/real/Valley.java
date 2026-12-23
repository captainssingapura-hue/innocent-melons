package melons.innocent.grounds.real;

/**
 * The farmed valley north of the Ao-Tai ridge, 8 km by 4 km round 34.055 N, 107.56 E: a river along its floor, villages
 * beside it, fields, and woods up its sides. What the maps of it are all cut from.
 */
public record Valley() {

    /** The whole of it. */
    public Place place() {
        return new Place("A valley north of the Ao-Tai ridge", 34.055, 107.56, 8_000, 4_000, new Covering(9_999, 3_500,
                3_300));
    }

    /**
     * Its largest village and the ground about it, 2 km by 1 km, the village a little south and west of the middle: the
     * river the map calls 桃川河 north of it, fields all round, and a wooded hill behind.
     */
    public Cut village() {
        return new Cut(place(), "A village of the Qinling and its fields", -750, 250, 2_000, 1_000);
    }
}
