package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatSkin;
import org.apache.wicket.Component;
import org.apache.wicket.behavior.Behavior;
import org.apache.wicket.markup.ComponentTag;
import org.apache.wicket.markup.head.IHeaderResponse;

/**
 * Sets the {@code data-skin} attribute Oat's skins are keyed on, and adds the skin's
 * stylesheet to the page. Without a skin it applies the current user's skin
 * ({@link OatSkin#current()}). A skin is for the whole page: put the behavior on the
 * {@code <html>} tag, as {@code OatHtml} does.
 */
public class OatSkinBehavior extends Behavior {

    private final OatSkin skin;

    /** Applies the current user's skin. */
    public OatSkinBehavior() {
        this(null);
    }

    /** Applies the given skin, e.g. on a page that always looks the same, or the current user's skin if {@code null}. */
    public OatSkinBehavior(OatSkin skin) {
        this.skin = skin;
    }

    @Override
    public void renderHead(Component component, IHeaderResponse response) {
        super.renderHead(component, response);
        AppearanceStylesheets.render(response, applied().stylesheet());
    }

    @Override
    public void onComponentTag(Component component, ComponentTag tag) {
        super.onComponentTag(component, tag);
        tag.put("data-skin", applied().value());
    }

    private OatSkin applied() {
        return skin != null ? skin : OatSkin.current();
    }
}
