package com.example.fxsuite.vulkan.onfoot;

import melons.innocent.core.rest.Rigid;

import java.util.List;

/**
 * What a walk is tried with: who walks, and what lies about loose. The walk's own figure is of one kind; others
 * walk with it, each set down so far to its right and so far behind it; and loose things are set down round where
 * it starts, some in the air to come down. All of it is said from where the figure starts and the way it faces,
 * so the same trial can be made in any place.
 *
 * @param name   what the trial is called
 * @param lead   the kind of the walk's own figure
 * @param beside who walks with it
 * @param strewn what lies about loose
 */
public record Trial(String name, Kind lead, List<Figure> beside, List<Scattered> strewn) {

    /**
     * One who walks with the walk's figure.
     *
     * @param kind   what kind of figure it is
     * @param right  how far to the figure's right it is set down, in centimetres
     * @param behind how far behind the figure
     */
    public record Figure(Kind kind, double right, double behind) {
    }

    /**
     * A loose thing, set down from where the figure starts.
     *
     * @param rigid what it is
     * @param right how far to the figure's right its middle is, in centimetres
     * @param up    how far up from the figure's feet
     * @param ahead how far ahead of the figure
     */
    public record Scattered(Rigid rigid, double right, double up, double ahead) {
    }
}
