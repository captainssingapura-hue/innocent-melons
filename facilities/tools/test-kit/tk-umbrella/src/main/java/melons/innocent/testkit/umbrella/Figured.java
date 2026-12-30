package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.flight.SelfDrawn;

/**
 * One more figure the bench may be worked at as, besides its own: one that draws itself, by whatever makes it, of
 * which the bench knows only what it is called and how big the engines are to take it.
 *
 * @param name   what it is called in the list of figures
 * @param figure it, drawing itself
 * @param share  how big the engines that move it take it, of their full size
 */
public record Figured(String name, SelfDrawn figure, double share) {
}
