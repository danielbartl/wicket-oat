package dev.jbaby.wicket.oat.behaviors;

import dev.jbaby.wicket.oat.OatSettings;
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
     * so they stay before the given one wherever else they are rendered from. Not when the
     * application adds Oat's resources itself (OatSettings.setAddResources(false)): then it
     * renders them, before this one.
     */
    static void render(IHeaderResponse response, ResourceReference stylesheet) {
        if (stylesheet == null) {
            return;
        }
        if (OatSettings.get().isAddResources()) {
            response.render(CssHeaderItem.forReference(WicketOats.OAT_CSS));
            response.render(CssHeaderItem.forReference(WicketOats.THEMES_CSS));
            response.render(CssHeaderItem.forReference(WicketOats.WICKET_OAT_CSS));
        }
        response.render(CssHeaderItem.forReference(stylesheet));
    }
}
