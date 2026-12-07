package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.model.IModel;
import org.apache.wicket.model.Model;

import java.io.Serializable;

/**
 * A behavior that applies Oat's Tooltip styling by setting the 'title' attribute.
 * Oat UI automatically styles elements with a 'title' attribute.
 * <p>
 * When the tooltip first shows, on hover or focus, Oat moves the title to an ARIA
 * attribute. On an element with text, such as {@code <button>Save</button>}, the text
 * stays its accessible name and the tooltip becomes its description
 * ({@code aria-description}). Only on an element without any text, such as a button
 * showing just an {@link dev.jbaby.wicket.oat.components.OatIcon}, does the tooltip
 * become its name ({@code aria-label}). Text hidden from screen readers counts as text
 * here: a button showing an icon font's ligature or a "×" in {@code aria-hidden} needs an
 * {@code aria-label} of its own.
 */
public class TooltipBehavior extends Behavior {

    public enum Placement implements Serializable {
        TOP(null),
        BOTTOM("bottom"),
        LEFT("left"),
        RIGHT("right");

        private final String value;
        Placement(String value) { this.value = value; }
        public String getValue() { return value; }
    }

    private final IModel<String> labelModel;
    private Placement placement = Placement.TOP;

    public TooltipBehavior(String label) {
        this(Model.of(label));
    }

    public TooltipBehavior(IModel<String> labelModel) {
        this.labelModel = labelModel;
    }

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);

        String label = labelModel.getObject();
        if (label != null) {
            tag.put("title", label);
        }
        if (placement != null && placement.getValue() != null) {
            tag.put("data-tooltip-placement", placement.getValue());
        }
    }

    public TooltipBehavior setPlacement(Placement placement) {
        this.placement = placement;
        return this;
    }

    @Override
    public void detach(Component component) {
        super.detach(component);
        labelModel.detach();
    }
}
