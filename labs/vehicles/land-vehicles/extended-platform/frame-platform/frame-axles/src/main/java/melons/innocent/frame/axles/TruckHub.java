package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's front hub, iron, turning on its spindle on two bearings: its flange with the studs the wheel is bolted on
 * by, the pilot the wheel is centred on, a shoulder the brake's disc is bolted to and a cap that keeps its oil in. And
 * the spindle in it. In centimetres, all of it from the wheel's middle.
 *
 * @param face   how far out its flange's face is, which the wheel is bolted to
 * @param flange how far round that is
 * @param studs  how many studs it has
 * @param circle how far across the circle they stand on is
 * @param pilot  how far round what the wheel is centred on is
 * @param seat   how far out the disc is bolted to it
 * @param hat    how far round the hole in the disc's hat is
 * @param deep   how far in it begins
 * @param wheel  how thick what is bolted on its studs is
 */
public record TruckHub(double face, double flange, int studs, double circle, double pilot, double seat, double hat,
                double deep, double wheel) {

    private static final int ROUND = 48;
    private static final double GAP = 0.05;
    private static final double STUD = 1.1;
    private static final double NUT = 1.65;
    /** How far round its bore is, at its bearings and between; and its spindle, at its inner one and its outer. */
    private static final double BORE = 5.2;
    private static final double CORED = 7.2;
    private static final double INNER = 4.6;
    private static final double OUTER = 3.2;

    /** It, on a wheel whose middle is {@code at}. */
    public Mesh mesh(final Vec3 at, final Shapes shapes) {
        final double end = face + 2.1;
        final List<Mesh> made = new ArrayList<>(List.of(
                turned(at, new Spot(-deep, BORE), new Spot(1, BORE), new Spot(1.6, CORED), new Spot(9, CORED),
                        new Spot(9.6, BORE), new Spot(end, BORE), new Spot(end, pilot), new Spot(face, pilot),
                        new Spot(face, flange), new Spot(face - 1.8, flange), new Spot(face - 3, hat + 0.3),
                        new Spot(seat + 2.2, hat + 0.3), new Spot(seat + 2.2, hat + 4), new Spot(seat, hat + 4),
                        new Spot(seat, hat - 0.1), new Spot(-deep, hat - 0.1)),
                turned(at, new Spot(-3, INNER + GAP), new Spot(0.5, INNER + GAP), new Spot(0.5, BORE + 0.1),
                        new Spot(-3, BORE + 0.1)),
                turned(at, new Spot(10, OUTER + GAP), new Spot(13, OUTER + GAP), new Spot(13, BORE + 0.1),
                        new Spot(10, BORE + 0.1)),
                turned(at, new Spot(end - 0.1, 6.2), new Spot(end + 4.6, 6.2), new Spot(end + 4.6, 0),
                        new Spot(end + 5.6, 0), new Spot(end + 5.6, 6.8), new Spot(end + 5, 7.6),
                        new Spot(end - 0.1, 7.6))));
        made.addAll(studded(at, shapes));
        return shapes.joined(made);
    }

    /** Its studs, and the nuts on what is bolted on them. */
    public List<Mesh> studded(final Vec3 at, final Shapes shapes) {
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < studs; k++) {
            final double turn = 2 * Math.PI * k / studs;
            final Vec3 stud = at.plus(new Vec3(0, Math.cos(turn), Math.sin(turn)).times(circle / 2));
            made.add(shapes.drum(out(stud, face - 1), out(stud, face + wheel + 3.6), STUD));
            made.add(new Shapes(6).drum(out(stud, face + wheel + GAP), out(stud, face + wheel + 2.3), NUT));
        }
        return made;
    }

    /** The spindle it turns on, from {@code in} inboard of a wheel whose middle is {@code at}, one closed form. */
    public Mesh spindle(final Vec3 at, final double in) {
        return turned(at, new Spot(-in, 0), new Spot(18, 0), new Spot(18, 2.5), new Spot(14.5, 2.5),
                new Spot(14.5, OUTER), new Spot(9.5, OUTER), new Spot(1.5, INNER), new Spot(-deep - 0.6, INNER),
                new Spot(-deep - 1.2, 7), new Spot(-in, 7));
    }

    private Mesh turned(final Vec3 at, final Spot... section) {
        return new Turned(List.of(section), at, ROUND).mesh();
    }

    private Vec3 out(final Vec3 at, final double far) {
        return at.plus(new Vec3(far, 0, 0));
    }
}
