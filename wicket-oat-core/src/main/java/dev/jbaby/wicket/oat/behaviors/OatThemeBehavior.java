package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatTheme;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;

/**
 * Sets the {@code data-theme} attribute Oat's themes are keyed on, and adds the theme's
 * stylesheet to the page. Without a theme it applies the current user's theme
 * ({@link OatTheme#current()}) - put it on the {@code <html>} tag, as {@code OatHtml} does.
 * With a theme it pins a component to that theme, whatever the user chose; the component
 * keeps the page's mode.
 */
public class OatThemeBehavior extends Behavior {

    private final OatTheme theme;

    /** Applies the current user's theme. */
    public OatThemeBehavior() {
        this(null);
    }

    /** Applies the given theme, or the current user's theme if {@code null}. */
    public OatThemeBehavior(OatTheme theme) {
        this.theme = theme;
    }

    @Override
    public void renderHead(Component component, IHeaderResponse response) {
        super.renderHead(component, response);
        AppearanceStylesheets.render(response, applied().stylesheet());
    }

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);
        tag.put("data-theme", applied().value());
    }

    private OatTheme applied() {
        return theme != null ? theme : OatTheme.current();
    }
}
