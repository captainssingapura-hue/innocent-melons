package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The colours of the walks' own bot on a Life robot: its body and head gold, with bronze panels, and its limbs
 * titanium, with gunmetal panels; every frame titanium, every joint's ring bronze and every housing gunmetal, as
 * the bot's own metals are. Each metal in its own colour.
 */
public record Gilt() {

    /** Its body's paintwork: a gold shell and bronze panels. */
    public Paintwork body() {
        return work(new Materials.Gold(), new Materials.Bronze());
    }

    /** Its limbs' paintwork: a titanium shell and gunmetal panels. */
    public Paintwork limbs() {
        return work(new Materials.Titanium(), new Materials.Gunmetal());
    }

    /** All of it. */
    public Suit suit() {
        return new Suit(body(), limbs());
    }

    /** A robot whose shell is {@code shell} and whose panels are {@code panel}, on a titanium frame. */
    public Paintwork work(final Material shell, final Material panel) {
        final Vec3 own = new Vec3(1, 1, 1);
        return new Paintwork().with(Paint.SHELL, new Paintwork.Coat(shell, own))
                .with(Paint.PANEL, new Paintwork.Coat(panel, own))
                .with(Paint.JOINT_RING, new Paintwork.Coat(new Materials.Bronze(), own))
                .with(Paint.FRAME, new Paintwork.Coat(new Materials.Titanium(), own))
                .with(Paint.HOUSING, new Paintwork.Coat(new Materials.Gunmetal(), own));
    }
}
