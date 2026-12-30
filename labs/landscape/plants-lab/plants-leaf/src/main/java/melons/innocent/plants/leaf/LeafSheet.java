package melons.innocent.plants.leaf;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A leaf's sheet: the figures whoever hangs it on a twig, wears it or draws it goes by, and all they go by. In
 * centimetres. A leaf's own frame: where its stalk leaves the twig at nothing; along the stalk and on to the blade's
 * tip is up; across the blade is across; and its upper side faces along.
 *
 * @param name  what it is called
 * @param kind  which kind of leaf it is, a leaf of {@link Foliage}
 * @param tall  how long its blade is, from where the stalk joins it to its tip
 * @param wide  how wide its blade is at its widest
 * @param stalk how long its stalk is
 * @param tint  its upper side's green: so much red, green and blue
 */
public record LeafSheet(String name, Node kind, double tall, double wide, double stalk, Vec3 tint) {

    /** What is wrong with it, in words: nothing, for a sheet a leaf can be made to. */
    public List<String> problems() {
        final List<String> wrong = new ArrayList<>();
        if (!new Foliage().tree().leaves().contains(kind)) {
            wrong.add(name + " is of no kind of leaf there is: " + kind);
        }
        if (tall <= 0 || wide <= 0 || stalk < 0) {
            wrong.add(name + " has a blade of no size, or a stalk of less than none");
        }
        if (wide > 3 * tall || tall > 12 * wide) {
            wrong.add(name + " is no blade: " + tall + " long and " + wide + " wide");
        }
        return wrong;
    }
}
