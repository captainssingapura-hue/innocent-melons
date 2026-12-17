package melons.innocent.testkit.umbrella;

import java.io.IOException;
import java.util.stream.Stream;

/**
 * The bench opened: the figure goes about what is worked on, which is chosen in the walk's window, as is whether it is
 * on two legs or on four and how big. {@code -Dumbrella.figure=2} begins with the robot dog.
 * {@code -Dumbrella.subject=2} begins with the second, {@code -Dumbrella.turned=30} with it turned so many degrees, and
 * {@code -Dumbrella.shown=4} with the spaces and how far each thing reaches shown.
 */
public final class UmbrellaWalk {

    private UmbrellaWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new UmbrellaBench("The bench for umbrella objects: what the engine is told",
                Stream.concat(new Subjects().all().stream(),
                new Machines().all().stream()).toList()).opened();
    }
}
