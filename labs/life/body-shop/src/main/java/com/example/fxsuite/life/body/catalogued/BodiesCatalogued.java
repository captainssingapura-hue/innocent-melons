package com.example.fxsuite.life.body.catalogued;

import com.example.fxsuite.baked.Recipe;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Figures;
import com.example.fxsuite.life.body.bone.Skeleton;
import com.example.fxsuite.life.body.robot.RobotRecipes;
import com.example.fxsuite.taxonomy.Design;

import java.util.List;

/**
 * The bodies the shop makes, for the catalogue: its robots, each by the recipe that makes it as finely as asked, piece
 * by piece; and the human body under them, bone by bone.
 */
public record BodiesCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(robot("framed robot", new Figures.FramedRobot(), "A robot its frame bare: its bones of metal,"
                + " its joints in housings, its spine, its chest's cage and its head machined."),
                robot("shelled robot", new Figures.ShelledRobot(), "A robot its frame covered: a shell of plates over"
                        + " it, one to each part, parted at the joints so that it bends."),
                new Entry("human body", new Named<>(new Figures.TwoLegged(), "Human body"), "A man of 1.88 m, his"
                        + " bones, his muscles and his skin over them.").giving(Gives.PARTS, Skeleton.class,
                                () -> Skeleton.INSTANCE));
    }

    private Entry robot(final String name, final Design<?> design, final String said) {
        return new Entry(name, design, said).giving(Gives.PARTS, Recipe.class, () -> new RobotRecipes().of(design))
                .giving(Gives.LEVELS, Recipe.class, () -> new RobotRecipes().of(design));
    }
}
