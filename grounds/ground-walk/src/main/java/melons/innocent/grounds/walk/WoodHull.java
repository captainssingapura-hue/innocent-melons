package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Whether the sheet of a cell stands for rays, so that a wood casts one shadow and not one of each of its trees:
 * options, all {@code -Dland.growth.stand}.
 *
 * @param sheets  {@code =true}, or {@code =woods}: a cell drawn as its sheet stands so
 * @param woods   {@code =woods}: so does the sheet of a cell still drawn tree by tree whose trees do not themselves
 * @param lower   {@code .lower=} so many metres under where it is drawn: seven for {@code woods}, so that it runs
 *                through the crowns, whose tops are in the sun and whose feet, and the ground among them, in its shadow; as
 *                it is drawn, otherwise
 */
record WoodHull(boolean sheets, boolean woods, double lower) {

    /** As a run asks. */
    WoodHull() {
        this(System.getProperty("land.growth.stand", "false"));
    }

    private WoodHull(final String asked) {
        this(asked.equals("true") || asked.equals("woods"), asked.equals("woods"), Double.parseDouble(System
                .getProperty("land.growth.stand.lower", asked.equals("woods") ? "7" : "0")));
    }

    /** Where a sheet that is drawn at {@code drawn} stands for rays. */
    Mat4 stands(final Mat4 drawn) {
        return new Mat4(new Vec3(0, -100 * lower, 0)).times(drawn);
    }
}
