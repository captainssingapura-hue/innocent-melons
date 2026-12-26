package com.example.fxsuite.life.body.vulkan.soft;

import com.example.fxsuite.life.body.V3;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.GridPane;

import java.util.List;
import java.util.function.Consumer;

/**
 * What the soft bench's console is asked by: the region's bounds, how much of a muscle takes it in and how big its
 * elements are, on sliders; and what is shown of it, on boxes to tick. What is asked is told whenever one of them is
 * changed, a slider once it is let go. To be made on JavaFX's thread.
 */
final class RegionKnobs {

    private static final double GAP = 8;
    private static final double LONG = 240;

    private final String[] names = {"Left, cm", "Down, cm", "Back, cm", "Right, cm", "Up, cm", "Ahead, cm"};
    private final double[][] ranges = {{-30, 0}, {20, 70}, {-25, 5}, {0, 30}, {45, 80}, {-5, 20}};

    private final Consumer<SoftAsked> told;
    private final List<Slider> edges;
    private final Slider share;
    private final Slider cell;
    private final CheckBox surfaces = new CheckBox("The taken muscles' surfaces");
    private final CheckBox elements = new CheckBox("Their elements, each drawn smaller, apart; grey where fixed");
    private final CheckBox held = new CheckBox("The muscles held round it, seen through");
    private final CheckBox bones = new CheckBox("The bones");
    private final CheckBox solved = new CheckBox("As solved at rest, where it has been; else as drawn");
    private final CheckBox fascia = new CheckBox("The fascia wrapping them, seen through, where there is one");
    private final CheckBox onePiece = new CheckBox("As one piece: each cell of the region given to one tissue");

    /** Standing as {@code first} asks; each thing asked after it told to {@code told}. */
    RegionKnobs(final SoftAsked first, final Consumer<SoftAsked> told) {
        this.told = told;
        this.edges = List.of(edge(0, first.lo().x()), edge(1, first.lo().y()), edge(2, first.lo().z()),
                edge(3, first.hi().x()), edge(4, first.hi().y()), edge(5, first.hi().z()));
        this.share = slider(0, 100, 100 * first.share());
        this.cell = slider(0.25, 1, first.cell());
        ticked(surfaces, first.surfaces());
        ticked(elements, first.elements());
        ticked(held, first.held());
        ticked(bones, first.bones());
        ticked(solved, first.solved());
        ticked(fascia, first.fascia());
        ticked(onePiece, first.onePiece());
    }

    /** The sliders, each with its name. */
    Node bounds() {
        final GridPane grid = new GridPane();
        grid.setHgap(GAP);
        grid.setVgap(GAP / 2);
        for (int i = 0; i < edges.size(); i++) {
            grid.addRow(i, new Label(names[i]), edges.get(i));
        }
        grid.addRow(6, new Label("Taken in, %"), share);
        grid.addRow(7, new Label("Elements' cubes, cm"), cell);
        return grid;
    }

    Node surfaces() {
        return surfaces;
    }

    Node elements() {
        return elements;
    }

    Node held() {
        return held;
    }

    Node bones() {
        return bones;
    }

    Node solved() {
        return solved;
    }

    Node fascia() {
        return fascia;
    }

    Node onePiece() {
        return onePiece;
    }

    private Slider edge(final int which, final double at) {
        return slider(ranges[which][0], ranges[which][1], at);
    }

    private Slider slider(final double least, final double most, final double at) {
        final Slider slider = new Slider(least, most, at);
        slider.setPrefWidth(LONG);
        slider.valueChangingProperty().addListener((o, was, is) -> {
            if (!is) {
                changed();
            }
        });
        return slider;
    }

    private void ticked(final CheckBox box, final boolean first) {
        box.setSelected(first);
        box.setOnAction(e -> changed());
    }

    private void changed() {
        told.accept(new SoftAsked(new V3(at(0), at(1), at(2)), new V3(at(3), at(4), at(5)), share.getValue() / 100,
                cell.getValue(), held.isSelected(), bones.isSelected(), surfaces.isSelected(), elements.isSelected(),
                solved.isSelected(), fascia.isSelected(), onePiece.isSelected()));
    }

    private double at(final int edge) {
        return edges.get(edge).getValue();
    }
}
