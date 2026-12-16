package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.WicketOats;
import org.apache.wicket.markup.head.CssHeaderItem;
import org.apache.wicket.markup.head.IHeaderResponse;
import org.apache.wicket.request.resource.ResourceReference;

/** Renders a theme's or a skin's stylesheet after Oat's own, whose rules it overrides. */
final class AppearanceStylesheets {

    private AppearanceStylesheets() {
    }

    /**
     * Renders Oat's stylesheets first: a header item already rendered isn't rendered again,
     * so they stay before the given one wherever else they are rendered from.
     */
    static void render(IHeaderResponse response, ResourceReference stylesheet) {
        if (stylesheet == null) {
            return;
        }
        response.render(CssHeaderItem.forReference(WicketOats.OAT_CSS));
        response.render(CssHeaderItem.forReference(WicketOats.THEMES_CSS));
        response.render(CssHeaderItem.forReference(WicketOats.WICKET_OAT_CSS));
        response.render(CssHeaderItem.forReference(stylesheet));
    }
}
