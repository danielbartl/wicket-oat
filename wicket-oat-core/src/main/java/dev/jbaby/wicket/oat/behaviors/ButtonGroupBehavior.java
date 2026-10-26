package dev.jbaby.wicket.oat.behaviors;

import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;

/**
 * Behavior that applies Oat's Button Group styling: class="buttons", on a {@code <menu>}
 * with an {@code <li>} around each button. The menu stays a list, as its items need one.
 */
public class ButtonGroupBehavior extends Behavior {

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);

        tag.append("class", "buttons", " ");
    }
}
