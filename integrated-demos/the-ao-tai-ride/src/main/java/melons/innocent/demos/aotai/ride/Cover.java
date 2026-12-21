package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.vulkan.lineup.Looks;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.rider.Suit;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * How the rider is covered, set while it rides by lists in the walk's window, each read at every frame so nothing is
 * made again: a whole look the Life unit offers ({@link Looks}); then, over it, the shell's finish and colour and the
 * panels' finish and colour, each "as the look has it" unless chosen; and whether the rider is on board at all. Each
 * list begins as the run is told: {@code -Dride.look=} a look's name ("racing red";
 * "gold and titanium", the walks' bot's own, unless said), {@code -Dride.shell=} and
 * {@code -Dride.panels=} a finish ("metallic paint", "titanium"), {@code -Dride.shell.colour=} and
 * {@code -Dride.panels.colour=} a colour's name or {@code #rrggbb}, {@code -Dride.bare=true} the motorcycle ridden
 * with nobody drawn on it.
 */
final class Cover {

    /** What each list says first, for nothing chosen over the look. */
    private static final String AS_LOOK = "as the look has it";
    /** The first look: the colours of the walks' own bot. */
    private static final String BOT = "Gold and titanium";

    private final List<Material> finishes = new Paintwork().offered();
    private final List<Named> colours;
    private final Dial look;
    private final Dial shell;
    private final Dial shellColour;
    private final Dial panels;
    private final Dial panelColour;
    private final Dial aboard;

    /** A colour by name, as much red, green and blue as it has. */
    private record Named(String name, Vec3 colour) {
    }

    /** The lists, each at what the run was told. */
    Cover() {
        this.colours = colours();
        this.look = new Dial("The rider's cover", looks(), index(looks(), System.getProperty("ride.look", "")));
        this.shell = finish("The shell's finish", System.getProperty("ride.shell", ""));
        this.shellColour = colour("The shell's colour", System.getProperty("ride.shell.colour", ""));
        this.panels = finish("The panels' finish", System.getProperty("ride.panels", ""));
        this.panelColour = colour("The panels' colour", System.getProperty("ride.panels.colour", ""));
        this.aboard = new Dial("The rider", List.of("on board", "none: the motorcycle ridden bare"),
                Boolean.getBoolean("ride.bare") ? 1 : 0);
    }

    /** The lists, for the walk's window. */
    List<Dial> dials() {
        return List.of(aboard, look, shell, shellColour, panels, panelColour);
    }

    /** Whether the rider is drawn on board. */
    boolean aboard() {
        return aboard.step() == 0;
    }

    /** The rider's paintwork as the lists now stand: its body's, where its limbs differ. */
    Paintwork work() {
        return chosen(look.step() == 0 ? gilt(new Materials.Gold(), new Materials.Bronze())
                : Looks.values()[look.step() - 1].work());
    }

    /** What the rider wears as the lists now stand: its limbs titanium under a gold body, as the walks' bot is. */
    Suit suit() {
        return look.step() == 0 ? new Suit(work(), chosen(gilt(new Materials.Titanium(), new Materials.Gunmetal())))
                : new Suit(work());
    }

    /** The looks offered: the walks' bot's own colours first, then each the Life unit offers. */
    private List<String> looks() {
        final List<String> steps = new ArrayList<>(List.of(BOT));
        Arrays.stream(Looks.values()).forEach(l -> steps.add(l.toString()));
        return steps;
    }

    /** A robot whose shell is {@code shell} and whose panels are {@code panel}, on a titanium frame. */
    private Paintwork gilt(final Material shell, final Material panel) {
        final Vec3 own = new Vec3(1, 1, 1);
        return new Paintwork().with(Paint.SHELL, new Paintwork.Coat(shell, own))
                .with(Paint.PANEL, new Paintwork.Coat(panel, own))
                .with(Paint.JOINT_RING, new Paintwork.Coat(new Materials.Bronze(), own))
                .with(Paint.FRAME, new Paintwork.Coat(new Materials.Titanium(), own))
                .with(Paint.HOUSING, new Paintwork.Coat(new Materials.Gunmetal(), own));
    }

    /** {@code work} with whatever the shell's and the panels' lists say laid over it. */
    private Paintwork chosen(final Paintwork work) {
        return over(over(work, Paint.SHELL, shell, shellColour), Paint.PANEL, panels, panelColour);
    }

    /** {@code work} with {@code paint}'s pieces finished and coloured as {@code finish} and {@code colour} say. */
    private Paintwork over(final Paintwork work, final Paint paint, final Dial finish, final Dial colour) {
        final Paintwork.Coat was = work.of(paint);
        final Material material = finish.step() == 0 ? was.material() : finishes.get(finish.step() - 1);
        final Vec3 rgb = colour.step() == 0 ? was.colour() : colours.get(colour.step() - 1).colour();
        return finish.step() == 0 && colour.step() == 0 ? work : work.with(paint, new Paintwork.Coat(material, rgb));
    }

    /** A list of finishes, at the one called {@code told}, else as the look has it. */
    private Dial finish(final String name, final String told) {
        final List<String> steps = new ArrayList<>(List.of(AS_LOOK));
        finishes.forEach(m -> steps.add(m.name().replace('-', ' ')));
        return new Dial(name, steps, index(steps, told));
    }

    /** A list of colours, at the one called {@code told}, else as the look has it. */
    private Dial colour(final String name, final String told) {
        final List<String> steps = new ArrayList<>(List.of(AS_LOOK));
        colours.forEach(c -> steps.add(c.name()));
        return new Dial(name, steps, index(steps, told));
    }

    /** Where {@code told} is among {@code steps}, case aside; the first, where it is not. */
    private int index(final List<String> steps, final String told) {
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).equalsIgnoreCase(told.strip())) {
                return i;
            }
        }
        return 0;
    }

    /** The colours offered, and any told as {@code #rrggbb} for the shell or the panels, at the end. */
    private List<Named> colours() {
        final List<Named> named = new ArrayList<>(List.of(rgb("white", 0xf2f2ee), rgb("ivory", 0xe9e4da),
                rgb("silver grey", 0xa9adb3), rgb("graphite", 0x3a3f46), rgb("black", 0x141414),
                rgb("racing red", 0xb3121c), rgb("orange", 0xff6a13), rgb("sunflower", 0xf2c12e),
                rgb("lime", 0x9ccc2e), rgb("melon green", 0x1f6b33), rgb("teal", 0x2f8f9d), rgb("sky blue", 0x5aa9e6),
                rgb("midnight blue", 0x1b2a4a), rgb("violet", 0x6a3d9a), rgb("pink", 0xf4a6c8)));
        for (final String told : List.of(System.getProperty("ride.shell.colour", ""),
                System.getProperty("ride.panels.colour", ""))) {
            if (told.matches("#[0-9a-fA-F]{6}")) {
                named.add(rgb(told.toLowerCase(Locale.ROOT), Integer.parseInt(told.substring(1), 16)));
            }
        }
        return List.copyOf(named);
    }

    private Named rgb(final String name, final int rgb) {
        return new Named(name, new Vec3((rgb >> 16 & 0xff) / 255.0, (rgb >> 8 & 0xff) / 255.0, (rgb & 0xff) / 255.0));
    }
}
