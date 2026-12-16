package dev.jbaby.wicket.oat.components;

import org.apache.wicket.AttributeModifier;
import org.apache.wicket.markup.html.basic.Label;
import org.apache.wicket.markup.html.link.StatelessLink;
import org.apache.wicket.markup.html.list.ListItem;
import org.apache.wicket.markup.html.list.ListView;
import org.apache.wicket.markup.html.panel.Panel;
import org.apache.wicket.model.LoadableDetachableModel;

import java.io.Serializable;
import java.util.List;

/**
 * Links to choose one of a user's appearance settings: a theme, a mode or a skin. Each link
 * shows the choice's icon, or its name if it has none, and is named by it; the current
 * choice is marked {@code aria-current="true"}. The links are stateless, so a switcher can
 * sit on a stateless page, e.g. a sign-in page, without making it stateful.
 */
abstract class AppearanceSwitcher<T extends Serializable> extends Panel {

    AppearanceSwitcher(String id) {
        super(id);

        add(new ListView<>("choices", LoadableDetachableModel.of(this::choices)) {
            @Override
            protected void populateItem(ListItem<T> item) {
                T choice = item.getModelObject();
                StatelessLink<Void> link = new StatelessLink<>("link") {
                    @Override
                    public void onClick() {
                        select(choice);
                    }
                };
                String name = name(choice);
                String icon = icon(choice);
                link.add(AttributeModifier.replace("title", name));
                link.add(AttributeModifier.replace("aria-label", name));
                link.add(AttributeModifier.replace("aria-current", () -> isCurrent(choice) ? "true" : null));
                link.add(new Label("icon", icon != null ? icon : name));
                item.add(link);
            }
        });
    }

    /** The choices, in the order the links show them. */
    abstract List<T> choices();

    /** The name a choice is shown and announced by. */
    abstract String name(T choice);

    /** A short symbol for a choice, or {@code null} to show its name. */
    abstract String icon(T choice);

    abstract boolean isCurrent(T choice);

    /** Makes a choice the current user's. */
    abstract void select(T choice);
}
